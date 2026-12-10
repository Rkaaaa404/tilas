package id.tilas.demo

import androidx.room.withTransaction
import java.util.UUID
import kotlin.random.Random

/** Demo-only local outcomes (ADR-0001). Every action names the landmark it belongs to. */
class GameRepository(private val db: TilasDatabase, val content: DemoContent, private val rollDice: () -> Int = { Random.nextInt(1, 7) }) {
    init { check(BuildConfig.DEMO) { "Local outcomes are only allowed in the Demo build" } }
    private val dao = db.game()
    val encounters = dao.observeEncounters()
    val captured = dao.observeCaptured()
    val views = dao.observeViews()

    suspend fun encounter(placeId: String) = requireNotNull(dao.encounter(placeId)) { "Belum ada surat untuk $placeId" }

    suspend fun arrive(placeId: String, status: ArrivalStatus) = db.withTransaction {
        check(status.unlocked) { "Dua posisi valid diperlukan" }
        if (dao.encounter(placeId) == null) dao.insert(Encounter(UUID.randomUUID().toString(), placeId = placeId, chapterId = content.landmark(placeId).chapterId))
        val e = encounter(placeId)
        if (e.phase == Phase.MAP.name) dao.update(e.copy(phase = Phase.ARRIVED.name))
    }

    suspend fun openLetter(placeId: String) = db.withTransaction {
        val e = encounter(placeId)
        if (e.phase == Phase.ENVELOPE.name) return@withTransaction
        GameRules.requirePhase(e.phase, Phase.ARRIVED)
        dao.update(e.copy(phase = Phase.ENVELOPE.name))
    }

    suspend fun choose(placeId: String, path: String) = db.withTransaction {
        val e = encounter(placeId)
        content.chapter(e.chapterId).prompt(path)
        check(e.phase in listOf(Phase.ENVELOPE.name, Phase.OBSERVE.name))
        dao.update(e.copy(path = path, phase = Phase.OBSERVE.name))
    }

    suspend fun useSketch(placeId: String, at: PositionFix? = null) = db.withTransaction {
        val e = encounter(placeId)
        if (e.phase == Phase.STAMP.name) return@withTransaction
        GameRules.requirePhase(e.phase, Phase.OBSERVE)
        content.chapter(e.chapterId).prompt(requireNotNull(e.path))
        dao.update(e.copy(evidenceKind = "sketch", phase = Phase.STAMP.name).at(at))
    }

    /** Camera evidence: only a clear photo (PhotoVerdict.usable) is accepted. It never changes the dice. */
    suspend fun usePhoto(
        placeId: String,
        verdict: PhotoVerdict,
        photoPath: String,
        at: PositionFix? = null,
        view: NewView? = null,
    ) = db.withTransaction {
        val e = encounter(placeId)
        if (e.phase == Phase.STAMP.name) return@withTransaction
        GameRules.requirePhase(e.phase, Phase.OBSERVE)
        require(verdict.usable) { "Foto ditolak tidak bisa dipakai" }
        content.chapter(e.chapterId).prompt(requireNotNull(e.path))
        dao.update(e.copy(evidenceKind = "photo", photoPath = photoPath, phase = Phase.STAMP.name).at(at))
        if (view != null) dao.insert(surveyView(placeId, view, at))
    }

    /** Records an extra Sudut Pandang viewpoint photo for an already-captured landmark. */
    suspend fun addView(placeId: String, view: NewView, at: PositionFix? = null): SurveyView = db.withTransaction {
        val enc = dao.encounter(placeId)
        check(enc != null && dao.card(enc.id) != null) { "Landmark belum tertangkap" }
        surveyView(placeId, view, at).also { dao.insert(it) }
    }

    suspend fun roll(placeId: String): Int = db.withTransaction {
        val e = encounter(placeId)
        GameRules.requirePhase(e.phase, Phase.STAMP)
        e.roll ?: rollDice().also { roll ->
            GameRules.variant(roll)
            dao.update(e.copy(roll = roll, rollOrigin = "local"))
        }
    }

    suspend fun resolve(placeId: String): Postcard = db.withTransaction {
        val e = encounter(placeId)
        dao.card(e.id)?.let { return@withTransaction it }
        GameRules.requirePhase(e.phase, Phase.STAMP)
        check(e.evidenceKind in listOf("sketch", "photo") && e.rollOrigin == "local")
        val path = requireNotNull(e.path)
        val card = Postcard(e.id, e.id, e.mode, e.chapterId, path, GameRules.variant(requireNotNull(e.roll)), requireNotNull(e.evidenceKind),
            if (e.evidenceKind == "photo") "Saya memotret jejak ${path.replaceFirstChar { it.uppercase() }} di lokasi ini." else content.chapter(e.chapterId).prompt(path).observation,
            System.currentTimeMillis())
        dao.insert(card)
        dao.update(e.copy(phase = Phase.CARD.name, resolvedAt = card.createdAt))
        card
    }

    /** The card image is rendered after resolve and attached; the card itself never depends on it. */
    suspend fun attachImage(cardId: String, imagePath: String) = dao.setImage(cardId, imagePath)

    /** Reset progres: every Demo view, card and encounter is removed; the caller deletes the files. */
    suspend fun reset() = db.withTransaction { dao.clearViews(); dao.clearCards(); dao.clearEncounters() }

    private fun surveyView(placeId: String, view: NewView, fix: PositionFix?): SurveyView {
        require(view.sector in 0 until ViewSector.COUNT) { "Sektor sudut pandang tidak valid: ${view.sector}" }
        return SurveyView(
            id = UUID.randomUUID().toString(),
            placeId = placeId,
            sector = view.sector,
            photoPath = view.photoPath,
            lat = fix?.point?.lat,
            lon = fix?.point?.lon,
            accuracyM = fix?.accuracyM,
            azimuthDeg = view.pose?.azimuthDeg,
            pitchDeg = view.pose?.pitchDeg,
            rollDeg = view.pose?.rollDeg,
            headingAccuracy = view.pose?.accuracy,
            headingSource = view.pose?.source ?: "none",
            focalLengthMm = view.lens?.focalLengthMm,
            sensorWidthMm = view.lens?.sensorWidthMm,
            sensorHeightMm = view.lens?.sensorHeightMm,
            imageW = view.imageW,
            imageH = view.imageH,
            takenAt = System.currentTimeMillis(),
        )
    }

    private fun Encounter.at(fix: PositionFix?) = if (fix == null) this
        else copy(evidenceLat = fix.point.lat, evidenceLon = fix.point.lon, evidenceAccuracyM = fix.accuracyM)

    /** Stores the cleaned note ([CardNote.clean]); a blank note removes it. */
    suspend fun saveNote(cardId: String, raw: String) = dao.setNote(cardId, CardNote.clean(raw))

    /** Marks every landmark card in [regionId] as fog-cleared (Tiup Halimun). */
    suspend fun clearFog(regionId: String) = db.withTransaction {
        val ids = content.catalog.landmarks.filter { it.kecamatanId == regionId }.map { it.id }
        if (ids.isNotEmpty()) dao.clearFog(ids)
    }
}
