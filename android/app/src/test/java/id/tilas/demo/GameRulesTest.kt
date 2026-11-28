package id.tilas.demo

import org.junit.Assert.*
import org.junit.Test

class GameRulesTest {
    @Test fun allSixFacesMapToExpectedStamps() {
        assertEquals(listOf("Terbalik + panah", "Terbalik + panah", "Rapi", "Rapi", "Sayap", "Sayap"), (1..6).map(GameRules::variant))
    }
    @Test(expected = IllegalStateException::class) fun invalidRollRejected() { GameRules.variant(0) }
    @Test(expected = IllegalStateException::class) fun wrongPhaseRejected() { GameRules.requirePhase("MAP", Phase.STAMP) }
}
