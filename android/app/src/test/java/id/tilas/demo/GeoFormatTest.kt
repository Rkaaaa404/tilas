package id.tilas.demo

import org.junit.Assert.assertEquals
import org.junit.Test

class GeoFormatTest {
    @Test fun surabayaIsSouthAndEast() {
        assertEquals("7.24580° LS · 112.73780° BT", GeoPoint(-7.2458, 112.7378).latLonText())
    }

    @Test fun northAndWestUseLuAndBb() {
        assertEquals("51.50735° LU · 0.12776° BB", GeoPoint(51.5073509, -0.1277583).latLonText())
    }

    @Test fun roundsToFiveDecimalsWithADotEvenInIndonesianLocale() {
        val saved = java.util.Locale.getDefault()
        try {
            java.util.Locale.setDefault(java.util.Locale.forLanguageTag("id-ID"))
            assertEquals("7.25754° LS · 112.75210° BT", GeoPoint(-7.257536, 112.752104).latLonText())
        } finally { java.util.Locale.setDefault(saved) }
    }

    @Test fun equatorAndPrimeMeridianCountAsNorthAndEast() {
        assertEquals("0.00000° LU · 0.00000° BT", GeoPoint(0.0, 0.0).latLonText())
    }
}
