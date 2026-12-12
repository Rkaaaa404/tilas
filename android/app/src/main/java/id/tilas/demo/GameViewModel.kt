package id.tilas.demo

import id.tilas.demo.card.StampFace
import id.tilas.demo.net.AskApi
import id.tilas.demo.card.stampDate
import id.tilas.demo.ui.LandmarkSprites
import id.tilas.demo.ui.albumNumber
import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ViewResult(val placeId: String, val sector: Int, val newSide: Boolean, val count: Int, val full: Boolean, val finishedDaily: Int = 0)

data class TeraState(val date: String, val slot: Int, val result: TeraUlangResult? = null)

data class GameState(
    val loaded: Boolean = false,
    val encounters: Map<String, Encounter> = emptyMap(),
    val captured: List<CapturedCard> = emptyList(),
    val progress: List<RegionProgress> = emptyList(),
    val views: List<SurveyView> = emptyList(),
    val daily: List<DailyLetter> = emptyList(),
    val today: LocalDate = LocalDate.now(),
    val koleksiSets: List<KoleksiSet> = emptyList(),
) {
    // Stored once per state: these are read many times per frame.
    val capturedIds: Set<String> = captured.mapTo(HashSet()) { it.placeId }
    private val byPlace = captured.associateBy { it.placeId }
    private val sectorsByPlace: Map<String, Set<Int>> = views.groupBy({ it.placeId }, { it.sector }).mapValues { it.value.toSet() }
    val fullCircleIds: Set<String> = sectorsByPlace.filterValues { it.size == ViewSector.COUNT }.keys
    val sidesTotal: Int = sectorsByPlace.values.sumOf { it.size }
    val todayLetters: List<DailyLetter> = daily.filter { it.date == today.toString() }.sortedBy { it.slot }
    private val completedDailyDates: Set<LocalDate> = daily.filter { it.completedAt != null }.mapTo(HashSet()) { LocalDate.parse(it.date) }
    val streak: Int = RantaiPos.length(completedDailyDates, today)
    val bestStreak: Int = RantaiPos.best(completedDailyDates)
    val koleksiDone: List<KoleksiSet> = Koleksi.done(koleksiSets, capturedIds)
    val xp: Int = Xp.total(
        captures = captured.size,
        sides = sidesTotal,
        dailyDone = daily.count { it.completedAt != null },
        fullCircles = fullCircleIds.size,
        setsDone = koleksiDone.size,
        bestStreak = bestStreak,
    )
    val rankProgress: RankProgress = RankProgress.of(xp)
    val teraWaiting: Boolean = daily.any { it.completedAt != null && it.rerollRoll == null }
    fun cardFor(placeId: String) = byPlace[placeId]
    fun sectorsFor(placeId: String): Set<Int> = sectorsByPlace[placeId].orEmpty()
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val db = TilasDatabase.open(application)
    /** Content parsing and validation run off the main thread; the UI shows the loading desk until [GameState.loaded]. */
    private val setup = viewModelScope.async(Dispatchers.Default) {
        DemoContent.load(application).let { it to GameRepository(db, it) }
    }
    @Volatile private var loadedContent: DemoContent? = null
    /** Safe to read once [state] reports loaded. */
    val content: DemoContent get() = checkNotNull(loadedContent) { "Konten belum dimuat" }
    private suspend fun repo() = setup.await().second

    private val todayFlow = flow {
        while (true) {
            emit(LocalDate.now())
            delay(60_000L)
        }
    }.distinctUntilChanged()

    init {
        viewModelScope.launch {
            val (_, repo) = setup.await()
            todayFlow.collect {
                try { repo.ensureDaily() }
                catch (e: CancellationException) { throw e }
                catch (e: Exception) { Log.w("TilasDaily", "ensureDaily failed", e) }
            }
        }
    }

    val state = flow {
        val (content, repo) = setup.await()
        loadedContent = content
        val koleksiSets = Koleksi.sets(content.catalog.landmarks) { id -> content.chapters[id]?.title ?: id }
        emitAll(combine(repo.encounters, repo.captured, repo.views, repo.daily, todayFlow) { e, c, v, d, today ->
            GameState(true, e.associateBy { it.placeId }, c,
                Progress.of(content.regions, content.catalog, c.associate { it.placeId to it.card.stampVariant },
                    c.filter { it.card.fogCleared }.mapTo(HashSet()) { it.placeId }), v, d, today, koleksiSets)
        })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GameState())

    private val _rankUp = MutableStateFlow<Rank?>(null)
    val rankUp = _rankUp.asStateFlow()
    fun clearRankUp() { _rankUp.value = null }

    init {
        viewModelScope.launch {
            var last: Rank? = null
            state.filter { it.loaded }.map { it.rankProgress.rank }.distinctUntilChanged().collect { r ->
                val prev = last
                if (prev != null && r.ordinal > prev.ordinal) _rankUp.value = r
                last = r
            }
        }
    }

    /** Secret debug tools (Teleport, shake readout), toggled by a triple tap on the map. Demo builds only (ADR-0005). */
    private val prefs = application.getSharedPreferences("tilas-demo", android.content.Context.MODE_PRIVATE)
    private val _debugTools = MutableStateFlow(prefs.getBoolean(DEBUG_TOOLS_KEY, BuildConfig.DEBUG_TOOLS_DEFAULT))
    val debugTools = _debugTools.asStateFlow()
    fun toggleDebugTools() {
        val on = !_debugTools.value
        _debugTools.value = on
        prefs.edit().putBoolean(DEBUG_TOOLS_KEY, on).apply()
    }

    private val _selected = MutableStateFlow<String?>(null)
    val selected = _selected.asStateFlow()
    private val _arrival = MutableStateFlow(ArrivalStatus("Aktifkan lokasi atau gunakan Teleport (debug)"))
    val arrival = _arrival.asStateFlow()
    private val _position = MutableStateFlow<PositionFix?>(null)
    val position = _position.asStateFlow()
    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    private val _viewResult = MutableStateFlow<ViewResult?>(null)
    val viewResult = _viewResult.asStateFlow()
    fun clearViewResult() { _viewResult.value = null }
    private val _tera = MutableStateFlow<TeraState?>(null)
    val tera = _tera.asStateFlow()

    fun openTera(date: String, slot: Int) {
        val row = state.value.daily.firstOrNull { it.date == date && it.slot == slot }
        val stored = if (row?.rerollRoll != null && row.rerollFrom != null) {
            TeraUlangResult(row.rerollRoll, row.rerollFrom, TeraUlang.upgrade(row.rerollFrom, row.rerollRoll) ?: row.rerollFrom)
        } else null
        _tera.value = TeraState(date, slot, stored)
        if (row?.rerollRoll != null) {
            action {
                val res = repo().teraUlang(date, slot)
                if (_tera.value?.date == date && _tera.value?.slot == slot) {
                    _tera.value = TeraState(date, slot, res)
                }
            }
        }
    }

    fun rollTera() = action {
        val t = _tera.value ?: return@action
        _tera.value = t.copy(result = repo().teraUlang(t.date, t.slot))
    }

    fun closeTera() { _tera.value = null }

    /** Real GPS never accepts mock providers; the debug teleport uses its own gate that does. */
    private var gate: ArrivalGate? = null
    private var demoClock = 0L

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

    fun select(placeId: String?) {
        if (placeId == _selected.value) return
        _selected.value = placeId
        gate = placeId?.let { content.landmark(it).let { l -> ArrivalGate(l.point, l.radiusM) } }
        val fix = _position.value
        _arrival.value = if (placeId != null && fix != null)
            ArrivalStatus("Menunggu bacaan baru", fix.point.distanceTo(content.landmark(placeId).point), fix.accuracyM)
        else ArrivalStatus("Aktifkan lokasi atau gunakan Teleport (debug)")
    }

    fun onFix(fix: PositionFix) {
        _position.value = fix
        val id = _selected.value ?: return
        val g = gate ?: return
        val result = g.update(fix, SystemClock.elapsedRealtime())
        _arrival.value = result
        if (result.unlocked && state.value.encounters[id]?.phase.let { it == null || it == Phase.MAP.name }) action { repo().arrive(id, result) }
    }

    /** Debug Demo only: two fresh mock readings at the landmark centre. Not a live arrival. */
    fun teleport() = action {
        val id = requireNotNull(_selected.value)
        val l = content.landmark(id)
        val g = ArrivalGate(l.point, l.radiusM, allowMock = true)
        var result = ArrivalStatus()
        repeat(2) {
            demoClock += 1000
            result = g.update(PositionFix(l.point, 5.0, demoClock, mock = true), demoClock)
        }
        _arrival.value = result.copy(message = "Teleport · kedatangan disimulasikan")
        repo().arrive(id, result)
    }

    /**
     * Evidence gate (ADR-0006): the photo or sketch needs a fresh fix at the landmark. Re-checked every few seconds so a
     * fix that goes stale locks the buttons again. The secret debug mode skips it, like Teleport skips the walk.
     */
    private val clock = flow { while (true) { emit(Unit); delay(5000) } }
    val evidence = combine(_position, _selected, _debugTools, clock) { fix, id, debug, _ -> evidenceFor(id, fix, debug) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EvidenceStatus(false, "Menunggu lokasi…"))
    private fun evidenceFor(id: String?, fix: PositionFix?, debug: Boolean): EvidenceStatus {
        if (id == null) return EvidenceStatus(false, "Belum ada landmark terpilih")
        if (debug) return EvidenceStatus(true, "Mode debug · lokasi foto tidak diperiksa")
        val l = content.landmark(id)
        return EvidenceGate.check(fix, l.point, l.radiusM, SystemClock.elapsedRealtime())
    }
    /** Runs [block] with the current fix only when the gate allows it; otherwise shows why. */
    private fun atPlace(block: suspend (PositionFix?) -> Unit) {
        val fix = _position.value
        val gate = evidenceFor(_selected.value, fix, _debugTools.value)
        if (!gate.allowed) { _error.value = gate.message; return }
        action { block(fix) }
    }

    fun openLetter() = action { repo().openLetter(requireNotNull(_selected.value)) }
    fun choose(path: String) = action { repo().choose(requireNotNull(_selected.value), path) }
    fun sketch() = atPlace { fix -> repo().useSketch(requireNotNull(_selected.value), fix) }
    fun roll() = action { repo().roll(requireNotNull(_selected.value)) }
    fun usePhoto(verdict: PhotoVerdict, file: File, view: NewView? = null) = atPlace { fix -> repo().usePhoto(requireNotNull(_selected.value), verdict, file.path, fix, view) }
    fun addView(view: NewView, fix: PositionFix?) = action {
        val id = requireNotNull(_selected.value)
        val before = state.value.sectorsFor(id)
        val saved = repo().addView(id, view, fix)
        val count = (before + view.sector).size
        _viewResult.value = ViewResult(
            placeId = id,
            sector = view.sector,
            newSide = view.sector !in before,
            count = count,
            full = count == ViewSector.COUNT && before.size < ViewSector.COUNT,
            finishedDaily = saved.finishedDaily,
        )
    }
    fun resolve() = action {
        val id = requireNotNull(_selected.value)
        val repo = repo()
        val card = repo.resolve(id)
        if (card.imagePath != null) return@action
        // The card is already saved; a failed render only falls back to the on-screen sketch art.
        try {
            val l = content.landmark(id)
            val stamp = StampFace(LandmarkSprites.of(getApplication(), l), albumNumber(content, l), stampDate(card.createdAt))
            val path = withContext(Dispatchers.IO) { EvidenceFiles.renderCardImage(getApplication(), repo.encounter(id), card, l, stamp) }
            repo.attachImage(card.id, path)
        } catch (e: CancellationException) { throw e } catch (e: Exception) { Log.w("TilasCard", "card image not rendered", e) }
    }
    fun saveNote(cardId: String, raw: String) { viewModelScope.launch { repo().saveNote(cardId, raw) } }
    /** Not gated by busy: a finished blow must never be dropped. */
    fun clearFog(regionId: String) {
        viewModelScope.launch {
            try { repo().clearFog(regionId) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { _error.value = "Belum tersimpan. Coba lagi. (${e.javaClass.simpleName})" }
        }
    }
    /** Reset progres (Pengaturan): every card and letter is removed, the fog returns, and the guide shows again. */
    fun resetProgress() = action {
        repo().reset()
        withContext(Dispatchers.IO) { EvidenceFiles.clearAll(getApplication()) }
        _selected.value = null
        _viewResult.value = null
        _rankUp.value = null
        _tera.value = null
        AppSettings.setGuideSeen(false)
    }
    fun clearError() { _error.value = null }

    /** Tanya Penjaga (ADR-0007). Null API = no Worker URL in this build, so the button is hidden. */
    private val askApi = BuildConfig.ASK_URL.takeIf { it.isNotBlank() }?.let { AskApi(it) }
    val askEnabled: Boolean get() = askApi != null
    private val _asks = MutableStateFlow<Map<String, AskState>>(emptyMap())
    val asks = _asks.asStateFlow()
    /** An installation UUID for the Worker's rate limit; not tied to the player or the device hardware. */
    private val deviceId: String by lazy {
        prefs.getString(DEVICE_ID_KEY, null) ?: java.util.UUID.randomUUID().toString().also { prefs.edit().putString(DEVICE_ID_KEY, it).apply() }
    }

    fun ask(placeId: String, raw: String) {
        val api = askApi ?: return
        val question = raw.trim()
        val now = _asks.value[placeId] ?: AskState()
        if (AskRules.problem(question) != null || now.pending != null || now.remaining == 0) return
        _asks.update { it + (placeId to now.copy(pending = question)) }
        viewModelScope.launch {
            val l = content.landmark(placeId)
            val turn = try {
                api.ask(deviceId, placeId, question, now.turns).let { AskTurn(question, it.answer, it.sources, it.suggestionHtml) }
            } catch (e: CancellationException) { throw e } catch (e: Exception) {
                Log.w("TilasAsk", "ask failed, local line shown", e)
                AskTurn(question, AskRules.fallback(l.keeperId != null, l.blurb), local = true)
            }
            _asks.update { m -> m + (placeId to (m[placeId] ?: AskState()).let { it.copy(turns = it.turns + turn, pending = null) }) }
        }
    }
    override fun onCleared() { db.close() }
    private companion object { const val DEBUG_TOOLS_KEY = "debugTools"; const val DEVICE_ID_KEY = "askDeviceId" }
}
