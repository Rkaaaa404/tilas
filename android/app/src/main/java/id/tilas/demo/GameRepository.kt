package id.tilas.demo

import androidx.room.withTransaction
import java.util.UUID
import kotlin.random.Random

/** Demo-only local outcomes (ADR-0001). Every action names the landmark it belongs to. */
class GameRepository(private val db: TilasDatabase, val content: DemoContent, private val rollDice: () -> Int = { Random.nextInt(1, 7) }) {
    init { check(BuildConfig.DEBUG) { "Local outcomes are only allowed in the debug Demo" } }
    private val dao = db.game()
    val encounters = dao.observeEncounters()
    val captured = dao.observeCaptured()

    private suspend fun encounter(placeId: String) = requireNotNull(dao.encounter(placeId)) { "Belum ada surat untuk $placeId" }

    suspend fun start(placeId: String) = db.withTransaction {
        val l = content.landmark(placeId)
        if (dao.encounter(placeId) == null) dao.insert(Encounter(UUID.randomUUID().toString(), placeId = l.id, chapterId = l.chapterId))
    }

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

    suspend fun useSketch(placeId: String) = db.withTransaction {
        val e = encounter(placeId)
        if (e.phase == Phase.STAMP.name) return@withTransaction
        GameRules.requirePhase(e.phase, Phase.OBSERVE)
        content.chapter(e.chapterId).prompt(requireNotNull(e.path))
        dao.update(e.copy(evidenceKind = "sketch", phase = Phase.STAMP.name))
    }

    suspend fun roll(placeId: String): Int = db.withTransaction {
        val e = encounter(placeId)
        GameRules.requirePhase(e.phase, Phase.STAMP)
        e.roll ?: rollDice().also {
            GameRules.variant(it)
            dao.update(e.copy(roll = it, rollOrigin = "local"))
        }
    }

    suspend fun resolve(placeId: String): Postcard = db.withTransaction {
        val e = encounter(placeId)
        dao.card(e.id)?.let { return@withTransaction it }
        GameRules.requirePhase(e.phase, Phase.STAMP)
        check(e.evidenceKind == "sketch" && e.rollOrigin == "local")
        val path = requireNotNull(e.path)
        val card = Postcard(e.id, e.id, e.mode, e.chapterId, path, GameRules.variant(requireNotNull(e.roll)), "sketch",
            content.chapter(e.chapterId).prompt(path).observation, System.currentTimeMillis())
        dao.insert(card)
        dao.update(e.copy(phase = Phase.CARD.name, resolvedAt = card.createdAt))
        card
    }
}
