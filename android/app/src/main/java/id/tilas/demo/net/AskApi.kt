package id.tilas.demo.net

import id.tilas.demo.AskSource
import id.tilas.demo.AskTurn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Dns
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.dnsoverhttps.DnsOverHttps
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.InetAddress
import java.util.concurrent.TimeUnit

data class AskReply(val answer: String, val sources: List<AskSource>, val suggestionHtml: String)

/**
 * Tanya Penjaga client (ADR-0007): POST /ask on the Worker that holds the Gemini key. The app holds only the
 * Worker URL, never a key. Any failure throws; the caller shows the local line instead.
 */
class AskApi(private val baseUrl: String, private val client: OkHttpClient = defaultClient) {
    suspend fun ask(deviceId: String, placeId: String, question: String, history: List<AskTurn>): AskReply = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("placeId", placeId)
            .put("question", question)
            .put("history", JSONArray(history.filter { !it.local }.takeLast(2).map { JSONObject().put("q", it.question).put("a", it.answer) }))
        val request = Request.Builder().url("${baseUrl.trimEnd('/')}/ask").header("X-Device-Id", deviceId)
            .post(body.toString().toRequestBody("application/json".toMediaType())).build()
        client.newCall(request).execute().use { response ->
            val text = response.body?.string().orEmpty()
            if (!response.isSuccessful) throw IOException("ask ${response.code}: ${text.take(80)}")
            parse(text)
        }
    }

    companion object {
        /**
         * Some Indonesian carriers (XL on the test phone) answer *.workers.dev with their block page over plain DNS,
         * so the Worker's address is looked up over DNS-over-HTTPS first, then the system resolver as a fallback.
         */
        private val defaultClient: OkHttpClient = OkHttpClient.Builder().callTimeout(12, TimeUnit.SECONDS).let { b ->
            val doh = DnsOverHttps.Builder().client(b.build()).url("https://cloudflare-dns.com/dns-query".toHttpUrl())
                .bootstrapDnsHosts(listOf("1.1.1.1", "1.0.0.1", "2606:4700:4700::1111").map(InetAddress::getByName)).build()
            b.dns(object : Dns {
                override fun lookup(hostname: String): List<InetAddress> =
                    runCatching { doh.lookup(hostname) }.getOrNull()?.takeIf { it.isNotEmpty() } ?: Dns.SYSTEM.lookup(hostname)
            }).build()
        }

        fun parse(json: String): AskReply {
            val o = JSONObject(json)
            val arr = o.optJSONArray("sources") ?: JSONArray()
            val sources = List(arr.length()) { arr.getJSONObject(it) }
                .map { AskSource(it.optString("title"), it.optString("uri")) }
                .filter { it.uri.startsWith("https://") && it.title.isNotBlank() }
            return AskReply(o.getString("answer"), sources, o.optString("searchSuggestionHtml"))
        }
    }
}
