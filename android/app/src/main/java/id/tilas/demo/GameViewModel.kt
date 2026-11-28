package id.tilas.demo

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONObject

data class GameState(val loaded: Boolean = false, val encounter: Encounter? = null, val cards: List<Postcard> = emptyList())

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val db = TilasDatabase.open(application)
    val content = DemoContent.load(application)
    private val repo = GameRepository(db, content)
    private val geoFixture = JSONObject(application.assets.open("fixtures/geofence-demo.json").bufferedReader().use { it.readText() }).also { require(it.getString("mode") == "demo") }
    private val center = geoFixture.getJSONObject("center").let { GeoPoint(it.getDouble("lat"), it.getDouble("lon")) }
    private val gate = ArrivalGate(center, geoFixture.getDouble("radiusM"), allowMock = true)
    private var demoClock = 0L
    private val _arrival = MutableStateFlow(ArrivalStatus("Demo: simulasikan dua bacaan di dalam radius"))
    val arrival = _arrival.asStateFlow()
    val state = combine(repo.encounter, repo.cards) { e, c -> GameState(true, e, c) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GameState())
    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    private fun action(block: suspend () -> Unit) {
        if (_busy.value) return
        _busy.value = true
        _error.value = null
        viewModelScope.launch {
            try { block() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { _error.value = "Belum tersimpan. Coba lagi. (${e.javaClass.simpleName})" }
            finally { _busy.value = false }
        }
    }
    fun start() = action { repo.start() }
    fun open() = action { repo.openLetter() }
    fun simulatePosition(kind: String) = action {
        require(kind in listOf("outside", "inside", "poor"))
        val sample = geoFixture.getJSONObject(kind)
        demoClock += 1000
        val result = gate.update(PositionFix(GeoPoint(sample.getDouble("lat"), sample.getDouble("lon")), sample.getDouble("accuracyM"), demoClock, mock = true), demoClock)
        _arrival.value = result
        if (result.unlocked) repo.arrive(result)
    }
    fun choose(path: String) = action { repo.choose(path) }
    fun sketch() = action { repo.useSketch() }
    fun roll() = action { repo.roll() }
    fun resolve() = action { repo.resolve() }
    override fun onCleared() { db.close() }
}
