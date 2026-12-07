package id.tilas.demo.net

/** X-Device-Id is an installation UUID supplied separately from JSON bodies. */
interface EncounterApi {
    suspend fun start(deviceId: String, request: StartRequest): StartResponse
    suspend fun observe(deviceId: String, request: ObserveRequest): ObserveResponse
    suspend fun roll(deviceId: String, request: EncounterRequest): RollResponse
    suspend fun resolve(deviceId: String, request: ResolveRequest, cardImage: ByteArray? = null): ResolveResponse
    suspend fun archive(deviceId: String, placeId: String, limit: Int = 20): ArchiveResponse
}
data class EncounterRequest(val encounterId: String)
data class StartRequest(val encounterId: String, val placeId: String)
data class StartResponse(val encounterId: String, val chapterId: String, val narration: String)
/** [evidenceKind] is "photo" (passed the on-device clarity check) or "sketch". */
data class ObserveRequest(val encounterId: String, val path: String, val evidenceKind: String)
data class ObserveResponse(val encounterId: String, val pass: Boolean, val comment: String)
data class RollResponse(val encounterId: String, val roll: Int, val rollOrigin: String)
data class ResolveRequest(val encounterId: String, val shareToArchive: Boolean)
data class CardDto(val id: String, val chapterId: String, val path: String, val stampVariant: String, val rarityTier: String, val evidenceKind: String, val archiveUrl: String? = null)
data class ResolveResponse(val encounterId: String, val card: CardDto)
data class ArchiveCardDto(val id: String, val senderAlias: String, val path: String, val stampVariant: String, val rarityTier: String, val comment: String, val watermarkedImageUrl: String, val createdAt: Long)
data class ArchiveResponse(val placeId: String, val cards: List<ArchiveCardDto>)
class ApiException(val status: Int, val code: String, override val message: String) : Exception(message)
