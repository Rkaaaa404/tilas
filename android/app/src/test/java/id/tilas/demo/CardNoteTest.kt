package id.tilas.demo

import org.junit.Assert.*
import org.junit.Test

class CardNoteTest {
    @Test fun noteIsTidiedToOneLine() = assertEquals("Ramai sore ini, ada lomba layang-layang", CardNote.clean("  Ramai sore ini,\n\n ada   lomba layang-layang  "))
    @Test fun blankClearsTheNote() { assertNull(CardNote.clean("   \n ")); assertNull(CardNote.clean("")) }
    @Test fun longNoteIsCappedSoItFitsTheCard() = assertEquals(CardNote.MAX, CardNote.clean("a".repeat(500))!!.length)
}
