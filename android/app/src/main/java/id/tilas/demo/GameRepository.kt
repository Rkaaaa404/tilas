package id.tilas.demo

import androidx.room.withTransaction
import java.util.UUID
import kotlin.random.Random

class GameRepository(private val db: TilasDatabase, val content: DemoContent, private val rollDice: () -> Int = { Random.nextInt(1, 7) }) {
    init { check(BuildConfig.DEBUG) { "Local outcomes are only allowed in the debug Demo" } }
    private val dao = db.game()
    val encounter = dao.observeEncounter()
    val cards = dao.observeCards()

    suspend fun start() = db.withTransaction {
        if (dao.encounter() == null) dao.insert(Encounter(UUID.randomUUID().toString(), placeId = content.placeId, chapterId = content.chapterId))
    }

    suspend fun openLetter() = db.withTransaction {
        val e = requireNotNull(dao.encounter())
        if (e.phase == Phase.ENVELOPE.name) return@withTransaction
        GameRules.requirePhase(e.phase, Phase.ARRIVED)
        dao.update(e.copy(phase = Phase.ENVELOPE.name))
    }

    suspend fun arrive(status: ArrivalStatus) = db.withTransaction {
        check(status.unlocked) { "Dua posisi valid diperlukan" }
        val e = requireNotNull(dao.encounter())
        if (e.phase == Phase.MAP.name) dao.update(e.copy(phase = Phase.ARRIVED.name))
    }

    suspend fun choose(path: String) = db.withTransaction {
        content.prompt(path)
        val e = requireNotNull(dao.encounter())
        check(e.phase in listOf(Phase.ENVELOPE.name, Phase.OBSERVE.name))
        dao.update(e.copy(path = path, phase = Phase.OBSERVE.name))
    }

    suspend fun useSketch() = db.withTransaction {
        val e = requireNotNull(dao.encounter())
        if (e.phase == Phase.STAMP.name) return@withTransaction
        GameRules.requirePhase(e.phase, Phase.OBSERVE)
        content.prompt(requireNotNull(e.path))
        dao.update(e.copy(evidenceKind = "sketch", phase = Phase.STAMP.name))
    }

    suspend fun roll(): Int = db.withTransaction {
        val e = requireNotNull(dao.encounter())
        GameRules.requirePhase(e.phase, Phase.STAMP)
        e.roll ?: rollDice().also {
            GameRules.variant(it)
            dao.update(e.copy(roll = it, rollOrigin = "local"))
        }
    }

    suspend fun resolve(): Postcard = db.withTransaction {
        val e = requireNotNull(dao.encounter())
        dao.card(e.id)?.let { return@withTransaction it }
        GameRules.requirePhase(e.phase, Phase.STAMP)
        check(e.evidenceKind == "sketch" && e.rollOrigin == "local")
        val path = requireNotNull(e.path)
        val card = Postcard(e.id, e.id, e.mode, e.chapterId, path, GameRules.variant(requireNotNull(e.roll)), "sketch", content.prompt(path).observation, System.currentTimeMillis())
        dao.insert(card)
        dao.update(e.copy(phase = Phase.CARD.name, resolvedAt = card.createdAt))
        card
    }
}
