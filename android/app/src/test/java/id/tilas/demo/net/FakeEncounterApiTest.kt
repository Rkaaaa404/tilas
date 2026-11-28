package id.tilas.demo.net

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class FakeEncounterApiTest {
    @Test fun retryIsStableAndDeviceIsIsolated() = runBlocking {
        val api = FakeEncounterApi(); val device = UUID.randomUUID().toString(); val id = UUID.randomUUID().toString()
        val start = StartRequest(id, "demo-tugu-pahlawan")
        assertEquals(api.start(device, start), api.start(device, start))
        try { api.roll(device, EncounterRequest(id)); fail() } catch (e: ApiException) { assertEquals(409, e.status) }
        assertEquals(1, api.observe(device, ObserveRequest(id, "aksara", "sharp", "aksara")).diceBonus)
        val roll = api.roll(device, EncounterRequest(id))
        assertEquals(roll, api.roll(device, EncounterRequest(id)))
        val request = ResolveRequest(id, false)
        val card = api.resolve(device, request)
        assertEquals("Sayap", card.card.stampVariant)
        assertEquals(card, api.resolve(device, request))
        try { api.resolve(UUID.randomUUID().toString(), request); fail() } catch (e: ApiException) { assertEquals(404, e.status) }
        try { api.resolve(device, request, ByteArray(51201)); fail() } catch (e: ApiException) { assertEquals(413, e.status) }
        api.failNext = FakeEncounterApi.Failure.TIMEOUT
        try { api.roll(device, EncounterRequest(id)); fail() } catch (_: java.net.SocketTimeoutException) { }
        assertEquals(roll, api.roll(device, EncounterRequest(id)))
    }
}
