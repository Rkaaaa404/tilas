package id.tilas.demo

import org.junit.Assert.*
import org.junit.Test

class GameRulesTest {
    @Test fun allSixFacesMapToExpectedStamps() {
        assertEquals(listOf("Terbalik + panah", "Terbalik + panah", "Rapi", "Rapi", "Sayap", "Sayap"), (1..6).map(GameRules::variant))
    }
    @Test fun tierFollowsVariant() {
        assertEquals(listOf("Perunggu", "Perak", "Emas"), GameRules.VARIANTS.map(GameRules::tier))
    }
    @Test fun photoBonusIsCappedAtSix() {
        assertEquals(listOf(2, 3, 4, 5, 6, 6), (1..6).map { GameRules.finalRoll(it, 1) })
        assertEquals(4, GameRules.finalRoll(4, 0))
    }
    @Test(expected = IllegalArgumentException::class) fun bonusAboveOneRejected() { GameRules.finalRoll(3, 2) }
    @Test(expected = IllegalArgumentException::class) fun invalidRollRejected() { GameRules.variant(0) }
    @Test(expected = IllegalArgumentException::class) fun unknownVariantRejected() { GameRules.tier("Miring") }
    @Test(expected = IllegalStateException::class) fun wrongPhaseRejected() { GameRules.requirePhase("MAP", Phase.STAMP) }
}
