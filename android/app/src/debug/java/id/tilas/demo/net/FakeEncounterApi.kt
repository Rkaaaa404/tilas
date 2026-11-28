package id.tilas.demo.net

import id.tilas.demo.GameRules
import java.util.UUID
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Integration fake only. Debug source set: never a live backend or durable storage. */
class FakeEncounterApi : EncounterApi {
    enum class Failure { OFFLINE, TIMEOUT }
    var failNext: Failure? = null
    private val lock = Mutex()
    private data class State(val device: String, val request: StartRequest, val start: StartResponse,
        var observation: ObserveRequest? = null, var roll: RollResponse? = null, var resolved: ResolveResponse? = null)
    private val states = mutableMapOf<String, State>()
    private val chapters = mapOf("demo-tugu-pahlawan" to "suara-tertinggal", "demo-taman-sejarah" to "dua-bayang")
    private fun fail(status: Int, code: String): Nothing = throw ApiException(status, code, code)
    private fun validate(device: String, id: String) {
        val failure = failNext; failNext = null
        if (failure == Failure.OFFLINE) throw java.io.IOException("Demo offline")
        if (failure == Failure.TIMEOUT) throw java.net.SocketTimeoutException("Demo timeout")
        try { require(UUID.fromString(device).toString() == device.lowercase()); require(UUID.fromString(id).toString() == id.lowercase()) }
        catch (_: IllegalArgumentException) { fail(422, "invalid_request") }
    }
    private fun get(device: String, id: String): State {
        validate(device, id)
        return states[id]?.takeIf { it.device == device } ?: fail(404, "encounter_not_found")
    }
    override suspend fun start(deviceId: String, request: StartRequest) = lock.withLock {
        validate(deviceId, request.encounterId)
        val chapter = chapters[request.placeId] ?: fail(404, "place_not_published")
        states[request.encounterId]?.let {
            if (it.device != deviceId) fail(404, "encounter_not_found")
            if (it.request != request) fail(409, "identity_conflict")
            return@withLock it.start
        }
        val response = StartResponse(request.encounterId, chapter, "Demo: satu surat menunggu untuk diantar.")
        states[request.encounterId] = State(deviceId, request, response)
        response
    }
    override suspend fun observe(deviceId: String, request: ObserveRequest) = lock.withLock {
        val state = get(deviceId, request.encounterId)
        val paths = if (state.start.chapterId == "suara-tertinggal") setOf("aksara", "pilar") else setOf("arus", "tepian")
        if (request.path !in paths || request.qualityTier !in setOf("sketch", "standard", "sharp") || request.detectedSignal !in setOf("aksara", "pilar", "arus", "tepian", "none")) fail(422, "invalid_request")
        if (state.roll != null && state.observation != request) fail(409, "already_rolled")
        state.observation = request
        ObserveResponse(request.encounterId, true, bonus(request), "Pengamatan Demo tersimpan.")
    }
    private fun bonus(o: ObserveRequest) = if (o.qualityTier == "sharp" && o.detectedSignal == o.path) 1 else 0
    override suspend fun roll(deviceId: String, request: EncounterRequest) = lock.withLock {
        val state = get(deviceId, request.encounterId)
        val observation = state.observation ?: fail(409, "observation_required")
        state.roll ?: RollResponse(request.encounterId, 4, bonus(observation), 4 + bonus(observation), "server").also { state.roll = it }
    }
    override suspend fun resolve(deviceId: String, request: ResolveRequest, cardImage: ByteArray?) = lock.withLock {
        val state = get(deviceId, request.encounterId)
        if ((cardImage?.size ?: 0) > 51200) fail(413, "image_too_large")
        val roll = state.roll ?: fail(409, "roll_required")
        if (request.shareToArchive) fail(409, "archive_unavailable")
        state.resolved ?: ResolveResponse(request.encounterId, CardDto(UUID.randomUUID().toString(), state.start.chapterId,
            state.observation!!.path, GameRules.variant(roll.roll), if (roll.roll <= 2) "Perunggu" else if (roll.roll <= 4) "Perak" else "Emas",
            if (state.observation!!.qualityTier == "sketch") "sketch" else "photo")).also { state.resolved = it }
    }
    override suspend fun archive(deviceId: String, placeId: String, limit: Int): ArchiveResponse = lock.withLock {
        validate(deviceId, deviceId)
        if (placeId !in chapters) fail(404, "place_not_published")
        if (limit !in 1..20) fail(422, "invalid_request")
        fail(409, "archive_unavailable")
    }
}
