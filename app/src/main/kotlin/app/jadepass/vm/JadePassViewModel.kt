package app.jadepass.vm

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.jadepass.data.AudioPlayer
import app.jadepass.data.BackupManager
import app.jadepass.data.ChatHistoryItem
import app.jadepass.data.ContentRegistry
import app.jadepass.data.DictFilter
import app.jadepass.data.DictSearchEntry
import app.jadepass.data.DictionaryMeta
import app.jadepass.data.DictionaryRepository
import app.jadepass.data.DictionarySearchQuery
import app.jadepass.data.DisplaySettings
import app.jadepass.data.FsrsCardEntity
import app.jadepass.data.LessonProgressEntity
import app.jadepass.data.PassportStamp
import app.jadepass.data.PlaybackEndedEvent
import app.jadepass.data.PrefsStore
import app.jadepass.data.ReviewCardItem
import app.jadepass.data.ReviewLogEntity
import app.jadepass.data.SavedWordEntity
import app.jadepass.data.SeedContent
import app.jadepass.data.ShareCardExporter
import app.jadepass.data.StudyTrack
import app.jadepass.data.UserDatabase
import app.jadepass.data.countCrossBridgeStableCards
import app.jadepass.data.recordActiveStudyDay
import app.jadepass.data.WordEntry
import app.jadepass.widget.WordOfTheDayWidget
import kotlinx.coroutines.flow.SharedFlow
import java.time.LocalDate
import app.jadepass.social.CompanionType
import app.jadepass.social.CosmeticSlot
import app.jadepass.social.MasteryIncentives
import app.jadepass.srs.CardPhase
import app.jadepass.srs.FsrsCardState
import app.jadepass.srs.FsrsPreview
import app.jadepass.srs.FsrsRating
import app.jadepass.srs.FsrsScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONException

data class UndoGradeSnapshot(
    val cardIndex: Int,
    val cardKey: String,
    val entityKey: String,
    val trackId: String,
    val logId: Long,
    val rating: FsrsRating,
    val prevEntity: FsrsCardEntity?
)

data class JadePassUiState(
    val prefsLoaded: Boolean = false,
    val primaryTrack: StudyTrack = StudyTrack.CANTO,
    val peekLens: StudyTrack = StudyTrack.CANTO, // Lesson/reader-local ONLY (never mutates Review deck!)
    val display: DisplaySettings = DisplaySettings(),
    val hasOnboarded: Boolean = false,
    val onboardOrdered: Boolean = false,
    val onboardBridged: Boolean = false,
    // Multi-episode live chat state
    val activeEpisodeId: String = "ep_02",
    val completedEpisodeIds: Set<String> = emptySet(),
    val chatTurn: Int = 1,
    val chatTyping: Boolean = false,
    val chatWrongHint: String? = null,
    val chatHistory: List<ChatHistoryItem> = emptyList(),
    // Bookmarks, dictionary lookup & sheets
    val savedWordUids: Set<String> = emptySet(),
    val selectedWordUid: String? = null,
    val selectedWordEntry: WordEntry? = null,
    val showAaSheet: Boolean = false,
    val showPassSheet: Boolean = false,
    // Wave 2 Offline Dictionary (strictly isolated read-only dictionary.db)
    val dictMeta: DictionaryMeta = DictionaryMeta(),
    val searchQuery: String = "",
    val searchFilter: DictFilter = DictFilter.ALL,
    val searchResults: List<DictSearchEntry> = emptyList(),
    // Wave 4 & Wave 5a (Tone Duel + persisted Jade Companion local-first incentives)
    val toneDuelPasses: Int = 0,
    val stableCardsCount: Int = 0,
    /** Review cards whose Cantonese `_yue` AND Mandarin `_cmn` FSRS sides are both stable. */
    val crossBridgeCardsCount: Int = 0,
    val selectedCompanion: CompanionType = CompanionType.TRAM_CAT,
    val equippedAccessoryId: String = "acc_tea",
    val equippedSkinId: String = "skin_jade",
    val hideRankings: Boolean = false,
    // Multi-line & persistent UX state
    val activeLineId: String = "line_hk",
    val hasUsedDictLongPress: Boolean = false,
    val hasUsedSlowLongPress: Boolean = false,
    val newCardQuotaDate: String = "",
    val newCardsStudiedToday: Int = 0,
    val extraNewCardsGranted: Int = 0,
    /** Persisted ISO local dates (last 7 days) with study activity; drives the weekly rhythm bonus. */
    val activeStudyDates: Set<String> = emptySet(),
    /** Persisted count of Quiet / Ear-Only Mode sessions started (off → on transitions). */
    val quietModeSessions: Int = 0,
    val newCardsWaitingToday: Int = 0,
    val reviewLineFilter: String? = null,
    // FSRS-6 due-aware review session
    val dueCardKeys: List<String> = emptyList(),
    val sessionCardKeys: List<String> = emptyList(),
    val unlockedReviewCount: Int = SeedContent.reviewCards.size,
    val practiceAhead: Boolean = false,
    val reviewIndex: Int = 0,
    val reviewFlipped: Boolean = false,
    val reviewBridgePeek: Boolean = false,
    val reviewDone: Boolean = false,
    val reviewCounts: Map<FsrsRating, Int> = emptyMap(),
    val currentPreview: FsrsPreview? = null,
    val lastUndo: UndoGradeSnapshot? = null,
    // Share card
    val shareIndex: Int = 0,
    val shareDarkOverride: Boolean? = null,
    // Audio & toast
    val playingId: String? = null,
    /** Unique bundled audio files present (286). */
    val totalFileCount: Int = 0,
    /** Distinct manifest clip IDs (312); a single file may serve several clip IDs. */
    val totalClipIdCount: Int = 0,
    val toastMessage: String? = null
) {
    val ep2Completed: Boolean
        get() = "ep_02" in completedEpisodeIds

    val soundLabCompleted: Boolean
        get() = "l0_sound_lab" in completedEpisodeIds

    fun sessionCards(): List<ReviewCardItem> =
        sessionCardKeys.mapNotNull { ContentRegistry.allReviewCardsByKey[it] }

    fun stamps(): List<PassportStamp> =
        ContentRegistry.groupedStamps(completedEpisodeIds).flatMap { it.second }
}

class JadePassViewModel(app: Application) : AndroidViewModel(app) {
    private val prefsStore = PrefsStore(app)
    private val userDb = UserDatabase.getInstance(app)
    private val dao = userDb.userDataDao()
    private val dictionaryRepo = DictionaryRepository(app)
    private val scheduler = FsrsScheduler()
    val audioPlayer = AudioPlayer(app)
    val playbackEndedEvents: SharedFlow<PlaybackEndedEvent> = audioPlayer.endedEvents

    private val DAILY_NEW_CARD_BASE_CAP = 8
    private var cachedCardEntities: Map<String, FsrsCardEntity> = emptyMap()
    private var cardsLoaded = false
    private var initialSessionBuilt = false
    private var isGrading = false
    private var lastAutoPlayedTurnKey: String? = null

    private var searchJob: Job? = null
    private var chatTypingJob: Job? = null
    private var autoPlayJob: Job? = null
    private var wordLookupJob: Job? = null
    private var previewJob: Job? = null

    private val _uiState = MutableStateFlow(
        JadePassUiState(
            totalFileCount = audioPlayer.clipCount,
            totalClipIdCount = audioPlayer.clipIdCount
        )
    )
    val uiState: StateFlow<JadePassUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val meta = dictionaryRepo.getMeta()
            val initialEntries = dictionaryRepo.search("", DictFilter.ALL, limit = 50)
            _uiState.update { it.copy(dictMeta = meta, searchResults = initialEntries) }
        }
        viewModelScope.launch {
            prefsStore.prefsFlow.collect { stored ->
                val wasLoaded = _uiState.value.prefsLoaded
                val trackChanged = wasLoaded && stored.primaryTrack != _uiState.value.primaryTrack
                val themeChanged = wasLoaded && stored.display.themeMode != _uiState.value.display.themeMode
                val companion = runCatching { CompanionType.valueOf(stored.companionName) }.getOrDefault(CompanionType.TRAM_CAT)
                _uiState.update {
                    it.copy(
                        prefsLoaded = true,
                        primaryTrack = stored.primaryTrack,
                        peekLens = if (!wasLoaded) stored.primaryTrack else it.peekLens,
                        display = stored.display,
                        hasOnboarded = stored.hasOnboarded,
                        selectedCompanion = companion,
                        equippedAccessoryId = stored.equippedAccessoryId,
                        equippedSkinId = stored.equippedSkinId,
                        hideRankings = stored.hideRankings,
                        activeLineId = stored.activeLineId,
                        hasUsedDictLongPress = stored.hasUsedDictLongPress,
                        hasUsedSlowLongPress = stored.hasUsedSlowLongPress,
                        newCardQuotaDate = stored.newCardQuotaDate,
                        newCardsStudiedToday = stored.newCardsStudiedToday,
                        extraNewCardsGranted = stored.extraNewCardsGranted,
                        activeStudyDates = stored.activeStudyDates,
                        quietModeSessions = stored.quietModeSessions
                    )
                }
                if (themeChanged) {
                    val application = getApplication<Application>()
                    viewModelScope.launch(Dispatchers.IO) {
                        WordOfTheDayWidget.refreshAll(application)
                    }
                }
                if (cardsLoaded && (!initialSessionBuilt || trackChanged)) {
                    initialSessionBuilt = true
                    recomputeDueQueue(resetSession = true)
                    refreshCurrentReviewPreview()
                }
            }
        }
        viewModelScope.launch {
            dao.observeSavedWords().collect { list ->
                _uiState.update { it.copy(savedWordUids = list.map { w -> w.entryUid }.toSet()) }
                if (_uiState.value.searchFilter == DictFilter.SAVED) {
                    runDictionarySearch(_uiState.value.searchQuery, DictFilter.SAVED, debounceMs = 0L)
                }
            }
        }
        viewModelScope.launch {
            dao.observeLessonProgress().collect { list ->
                val doneIds = list.map { p -> p.episodeId }.toSet()
                val duelPasses = doneIds.count { it.startsWith("tone_duel_") }
                _uiState.update {
                    it.copy(
                        completedEpisodeIds = doneIds,
                        toneDuelPasses = duelPasses
                    )
                }
                if (cardsLoaded) {
                    recomputeDueQueue(resetSession = false)
                }
            }
        }
        viewModelScope.launch {
            dao.observeAllCards().collect { list ->
                cachedCardEntities = list.associateBy { it.cardKey }
                val stableKeys = list
                    .filter { it.reps >= 1 && it.phase == CardPhase.REVIEW.name }
                    .map { it.cardKey }
                    .toSet()
                _uiState.update {
                    it.copy(
                        stableCardsCount = stableKeys.size,
                        crossBridgeCardsCount = countCrossBridgeStableCards(stableKeys)
                    )
                }
                val firstLoad = !cardsLoaded
                cardsLoaded = true
                val shouldReset = firstLoad && _uiState.value.prefsLoaded && !initialSessionBuilt
                if (shouldReset) initialSessionBuilt = true
                recomputeDueQueue(resetSession = shouldReset)
                refreshCurrentReviewPreview()
            }
        }
        viewModelScope.launch {
            audioPlayer.playingId.collect { id ->
                _uiState.update { it.copy(playingId = id) }
            }
        }
        viewModelScope.launch {
            audioPlayer.clipCounts.collect { counts ->
                _uiState.update {
                    it.copy(
                        totalFileCount = counts.files,
                        totalClipIdCount = counts.ids
                    )
                }
            }
        }
        viewModelScope.launch {
            audioPlayer.lastNotice.collect { notice ->
                if (notice != null) {
                    showToast(notice)
                    audioPlayer.clearNotice()
                }
            }
        }
    }

    private fun trackId(track: StudyTrack): String = if (track == StudyTrack.MANDO) "cmn" else "yue"

    private fun todayIso(): String = LocalDate.now().toString()

    /** Records today as an active study day (persisted in PrefsStore, pruned to the last 7 days). */
    private suspend fun markActiveStudyToday() {
        val today = todayIso()
        val current = _uiState.value.activeStudyDates
        val next = recordActiveStudyDay(current, today)
        if (next != current) {
            prefsStore.setActiveStudyDates(next)
            _uiState.update { it.copy(activeStudyDates = next) }
        }
    }

    private fun remainingNewBudget(state: JadePassUiState): Int {
        val today = todayIso()
        val used = if (state.newCardQuotaDate == today) state.newCardsStudiedToday else 0
        val extra = if (state.newCardQuotaDate == today) state.extraNewCardsGranted else 0
        return (DAILY_NEW_CARD_BASE_CAP + extra - used).coerceAtLeast(0)
    }

    private fun computeDueKeys(track: StudyTrack, nowUtcMillis: Long, lineFilter: String? = null): Triple<List<String>, Int, Int> {
        val state = _uiState.value
        val tid = trackId(track)
        val studiedAnyTrack = cachedCardEntities.keys.map { it.substringBeforeLast("_") }.toSet()
        val unlocked = ContentRegistry.unlockedReviewCards(
            completedEpisodeIds = state.completedEpisodeIds,
            hasOnboarded = state.hasOnboarded,
            alreadyStudiedKeys = studiedAnyTrack
        ).filter { lineFilter == null || it.lineId == lineFilter }

        val dueReviews = mutableListOf<String>()
        val dueNew = mutableListOf<String>()
        unlocked.forEach { card ->
            val entity = cachedCardEntities["${card.cardKey}_$tid"]
            if (entity == null) {
                dueNew.add(card.cardKey)
            } else if (entity.dueUtcMillis <= nowUtcMillis) {
                dueReviews.add(card.cardKey)
            }
        }
        val cap = remainingNewBudget(state)
        val includedNew = dueNew.take(cap)
        val waiting = (dueNew.size - includedNew.size).coerceAtLeast(0)
        return Triple(dueReviews + includedNew, waiting, unlocked.size)
    }

    private fun recomputeDueQueue(resetSession: Boolean) {
        val state = _uiState.value
        val now = System.currentTimeMillis()
        val (dueKeys, waiting, unlockedCount) = computeDueKeys(state.primaryTrack, now, state.reviewLineFilter)
        _uiState.update { current ->
            if (resetSession) {
                current.copy(
                    dueCardKeys = dueKeys,
                    sessionCardKeys = dueKeys,
                    newCardsWaitingToday = waiting,
                    unlockedReviewCount = unlockedCount,
                    practiceAhead = false,
                    reviewIndex = 0,
                    reviewFlipped = false,
                    reviewBridgePeek = false,
                    reviewDone = false,
                    reviewCounts = emptyMap(),
                    lastUndo = null
                )
            } else {
                current.copy(
                    dueCardKeys = dueKeys,
                    newCardsWaitingToday = waiting,
                    unlockedReviewCount = unlockedCount
                )
            }
        }
    }

    fun selectCityLine(lineId: String) {
        val line = ContentRegistry.lineById(lineId)
        viewModelScope.launch { prefsStore.setActiveLineId(line.lineId) }
        _uiState.update { it.copy(activeLineId = line.lineId, peekLens = line.defaultLens) }
    }

    fun setReviewLineFilter(lineId: String?) {
        _uiState.update { it.copy(reviewLineFilter = lineId) }
        recomputeDueQueue(resetSession = true)
        refreshCurrentReviewPreview()
    }

    fun grantExtraNewCards(count: Int = 5) {
        val today = todayIso()
        val state = _uiState.value
        val used = if (state.newCardQuotaDate == today) state.newCardsStudiedToday else 0
        val extra = (if (state.newCardQuotaDate == today) state.extraNewCardsGranted else 0) + count
        viewModelScope.launch { prefsStore.setNewCardQuota(today, used, extra) }
        _uiState.update {
            it.copy(
                newCardQuotaDate = today,
                newCardsStudiedToday = used,
                extraNewCardsGranted = extra
            )
        }
        recomputeDueQueue(resetSession = true)
        refreshCurrentReviewPreview()
    }

    fun markDictLongPressUsed() {
        if (_uiState.value.hasUsedDictLongPress) return
        viewModelScope.launch { prefsStore.markDictLongPressUsed() }
        _uiState.update { it.copy(hasUsedDictLongPress = true) }
    }

    fun markSlowLongPressUsed() {
        if (_uiState.value.hasUsedSlowLongPress) return
        viewModelScope.launch { prefsStore.markSlowLongPressUsed() }
        _uiState.update { it.copy(hasUsedSlowLongPress = true) }
    }

    fun selectPrimaryTrack(track: StudyTrack) {
        val current = _uiState.value
        if (current.hasOnboarded && track == current.primaryTrack) return
        chatTypingJob?.cancel()
        autoPlayJob?.cancel()
        viewModelScope.launch { prefsStore.setPrimaryTrack(track) }
        val (dueKeys, waiting, unlockedCount) = computeDueKeys(track, System.currentTimeMillis(), current.reviewLineFilter)
        _uiState.update {
            it.copy(
                primaryTrack = track,
                peekLens = track,
                onboardOrdered = false,
                onboardBridged = false,
                chatTurn = 1,
                chatTyping = false,
                chatWrongHint = null,
                chatHistory = emptyList(),
                dueCardKeys = dueKeys,
                sessionCardKeys = dueKeys,
                newCardsWaitingToday = waiting,
                unlockedReviewCount = unlockedCount,
                practiceAhead = false,
                reviewIndex = 0,
                reviewFlipped = false,
                reviewBridgePeek = false,
                reviewDone = false,
                reviewCounts = emptyMap(),
                lastUndo = null
            )
        }
        refreshCurrentReviewPreview()
    }

    fun markOnboardOrdered() {
        _uiState.update { it.copy(onboardOrdered = true) }
        val isMando = _uiState.value.primaryTrack == StudyTrack.MANDO
        playSpeech(
            id = "tea",
            text = if (isMando) "一杯冰柠檬茶，谢谢" else "凍檸茶，唔該",
            langTag = if (isMando) "zh-CN" else "zh-HK"
        )
    }

    fun toggleOnboardBridge() {
        _uiState.update { it.copy(onboardBridged = !it.onboardBridged) }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            prefsStore.setHasOnboarded(true)
            dao.markEpisodeDone(LessonProgressEntity("ep_01", System.currentTimeMillis()))
        }
        _uiState.update {
            it.copy(
                hasOnboarded = true,
                completedEpisodeIds = it.completedEpisodeIds + "ep_01"
            )
        }
    }

    fun openEpisode(episodeId: String) {
        chatTypingJob?.cancel()
        autoPlayJob?.cancel()
        lastAutoPlayedTurnKey = null
        audioPlayer.stop()
        val episode = ContentRegistry.allEpisodesById[episodeId] ?: SeedContent.episodes.first()
        val line = ContentRegistry.lineById(episode.lineId)
        _uiState.update {
            it.copy(
                activeLineId = line.lineId,
                activeEpisodeId = episode.episodeId,
                peekLens = if (line.lineId == "line_hk") it.primaryTrack else line.defaultLens,
                chatTurn = 1,
                chatTyping = false,
                chatWrongHint = null,
                chatHistory = emptyList()
            )
        }
    }

    /** Guarded 400ms auto-play for incoming Lesson Chat turns (never replays on rotation!). */
    fun maybeAutoPlayIncomingTurn(turnKey: String, id: String, text: String, langTag: String, clipId: String? = null, speakerId: String? = null) {
        val state = _uiState.value
        if (!state.display.autoPlayAudio || state.display.quietMode) return
        if (lastAutoPlayedTurnKey == turnKey) return
        lastAutoPlayedTurnKey = turnKey
        autoPlayJob?.cancel()
        autoPlayJob = viewModelScope.launch {
            delay(400)
            audioPlayer.play(
                id = id,
                text = text,
                langTag = langTag,
                slow = state.display.slowAudio,
                clipId = clipId,
                speakerId = speakerId
            )
        }
    }

    /**
     * Non-destructive lens switch (Canto | Mando | Bridge):
     * Preserves in-progress chat history & turn state!
     */
    fun setPeekLens(lens: StudyTrack) {
        if (lens == _uiState.value.peekLens) return
        audioPlayer.stop()
        _uiState.update { it.copy(peekLens = lens) }
    }

    fun resetChat() {
        chatTypingJob?.cancel()
        audioPlayer.stop()
        _uiState.update {
            it.copy(
                chatTurn = 1,
                chatTyping = false,
                chatWrongHint = null,
                chatHistory = emptyList()
            )
        }
    }

    fun chooseChatReply(optionId: String) {
        val state = _uiState.value
        if (state.chatTyping || state.chatTurn >= 3) return
        val episode = ContentRegistry.allEpisodesById[state.activeEpisodeId] ?: SeedContent.episodes.first()
        val isMandoLens = state.peekLens == StudyTrack.MANDO
        val data = if (isMandoLens) episode.mando else episode.canto
        val options = if (state.chatTurn == 1) data.turn1Options else data.turn2Options
        val opt = options.firstOrNull { it.id == optionId } ?: return

        if (!opt.isCorrect) {
            _uiState.update { it.copy(chatWrongHint = opt.feedbackOrHint) }
            return
        }

        val outgoing = ChatHistoryItem(
            isOutgoing = true,
            text = opt.resolveText(state.display.script),
            reading = opt.reading,
            ttsText = opt.ttsText,
            langTag = data.langTag,
            note = opt.feedbackOrHint,
            english = opt.english
        )

        if (state.chatTurn == 1) {
            _uiState.update {
                it.copy(
                    chatWrongHint = null,
                    chatTyping = true,
                    chatHistory = it.chatHistory + outgoing
                )
            }
            chatTypingJob?.cancel()
            chatTypingJob = viewModelScope.launch {
                delay(520)
                _uiState.update {
                    it.copy(
                        chatTyping = false,
                        chatTurn = 2,
                        chatHistory = it.chatHistory + ChatHistoryItem(isOutgoing = false)
                    )
                }
            }
        } else {
            val doneId = episode.episodeId
            _uiState.update {
                it.copy(
                    chatWrongHint = null,
                    chatTurn = 3,
                    chatHistory = it.chatHistory + outgoing,
                    completedEpisodeIds = it.completedEpisodeIds + doneId
                )
            }
            viewModelScope.launch {
                dao.markEpisodeDone(LessonProgressEntity(doneId, System.currentTimeMillis()))
                markActiveStudyToday()
            }
        }
    }

    fun markSoundLabDone() {
        if ("l0_sound_lab" in _uiState.value.completedEpisodeIds) return
        viewModelScope.launch {
            dao.markEpisodeDone(LessonProgressEntity("l0_sound_lab", System.currentTimeMillis()))
            markActiveStudyToday()
        }
        _uiState.update {
            it.copy(completedEpisodeIds = it.completedEpisodeIds + "l0_sound_lab")
        }
        showToast("Sound Lab complete")
    }

    fun recordToneDuelPass(targetId: String) {
        val key = "tone_duel_$targetId"
        if (key in _uiState.value.completedEpisodeIds) return
        viewModelScope.launch {
            dao.markEpisodeDone(LessonProgressEntity(key, System.currentTimeMillis()))
            markActiveStudyToday()
        }
        _uiState.update {
            val nextIds = it.completedEpisodeIds + key
            it.copy(
                completedEpisodeIds = nextIds,
                toneDuelPasses = nextIds.count { id -> id.startsWith("tone_duel_") }
            )
        }
    }

    fun selectCompanion(companion: CompanionType) {
        viewModelScope.launch { prefsStore.setCompanion(companion.name) }
        _uiState.update { it.copy(selectedCompanion = companion) }
    }

    fun toggleCosmetic(itemId: String) {
        val item = MasteryIncentives.cosmetics.firstOrNull { it.itemId == itemId } ?: return
        viewModelScope.launch {
            if (item.slot == CosmeticSlot.ACCESSORY) prefsStore.setAccessoryId(itemId)
            else prefsStore.setSkinId(itemId)
        }
        _uiState.update {
            if (item.slot == CosmeticSlot.ACCESSORY) it.copy(equippedAccessoryId = itemId)
            else it.copy(equippedSkinId = itemId)
        }
    }

    fun toggleHideRankings() {
        val next = !_uiState.value.hideRankings
        viewModelScope.launch { prefsStore.setHideRankings(next) }
        _uiState.update { it.copy(hideRankings = next) }
    }

    fun openWordSheet(entryUid: String) {
        wordLookupJob?.cancel()
        val seed = SeedContent.words[entryUid]
        if (seed != null) {
            _uiState.update { it.copy(selectedWordUid = entryUid, selectedWordEntry = seed) }
        } else {
            wordLookupJob = viewModelScope.launch {
                val entry = dictionaryRepo.lookupByUid(entryUid)?.toWordEntry() ?: return@launch
                _uiState.update { it.copy(selectedWordUid = entryUid, selectedWordEntry = entry) }
            }
        }
    }

    fun openDictEntry(entry: DictSearchEntry) {
        wordLookupJob?.cancel()
        _uiState.update {
            it.copy(
                selectedWordUid = entry.entryUid,
                selectedWordEntry = entry.toWordEntry()
            )
        }
    }

    fun closeWordSheet() {
        wordLookupJob?.cancel()
        _uiState.update { it.copy(selectedWordUid = null, selectedWordEntry = null) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        runDictionarySearch(query, _uiState.value.searchFilter, debounceMs = 80L)
    }

    fun updateSearchFilter(filter: DictFilter) {
        _uiState.update { it.copy(searchFilter = filter) }
        runDictionarySearch(_uiState.value.searchQuery, filter, debounceMs = 0L)
    }

    private fun runDictionarySearch(query: String, filter: DictFilter, debounceMs: Long) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)
            val hits = if (filter == DictFilter.SAVED) {
                savedDictionaryEntries(query)
            } else {
                dictionaryRepo.search(query, filter, limit = 50)
            }
            _uiState.update { it.copy(searchResults = hits) }
        }
    }

    /**
     * Saved-words results are resolved by exact saved entry UID/key (dictionary row or seed
     * entry), then filtered with the same normalized search plan as the full dictionary so
     * tone numbers, tone marks and multi-word queries behave consistently.
     */
    private suspend fun savedDictionaryEntries(query: String): List<DictSearchEntry> {
        val savedIds = _uiState.value.savedWordUids
        if (savedIds.isEmpty()) return emptyList()
        val entries = savedIds.mapNotNull { uid ->
            dictionaryRepo.lookupByUid(uid) ?: SeedContent.words[uid]?.let { w ->
                DictSearchEntry(
                    entryUid = w.entryUid, tradHk = w.hk, tradTw = w.tw, simpCn = w.sc,
                    jyutping = w.jyutping, pinyinMark = w.pinyin, english = w.english,
                    pos = w.pos, regionTag = "Saved", registerTag = "",
                    mandarinEquivHk = w.mandarinEquivHk, mandarinEquivSc = w.mandarinEquivSc,
                    bridgeShift = w.bridgeShift, editorialNote = w.note
                )
            }
        }
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return entries
        val plan = DictionarySearchQuery.plan(trimmed)
        return entries.filter { matchesSavedEntry(it, plan) }
    }

    private fun matchesSavedEntry(entry: DictSearchEntry, plan: DictionarySearchQuery.Plan): Boolean =
        when (plan) {
            is DictionarySearchQuery.Plan.Hanzi ->
                entry.tradHk.contains(plan.hanzi) ||
                    entry.tradTw.contains(plan.hanzi) ||
                    entry.simpCn.contains(plan.hanzi)
            is DictionarySearchQuery.Plan.Romanization -> {
                val readings = listOf(
                    DictionarySearchQuery.plainReading(entry.jyutping),
                    DictionarySearchQuery.plainReading(entry.pinyinMark)
                ).filter { it.isNotEmpty() }
                readings.any { reading ->
                    reading == plan.phrase ||
                        reading.replace(" ", "") == plan.compact ||
                        " $reading ".contains(" ${plan.phrase} ")
                }
            }
            is DictionarySearchQuery.Plan.English -> {
                val tokens = entry.english.lowercase()
                    .split(Regex("[^a-z0-9]+"))
                    .filter { it.isNotEmpty() }
                plan.words.all { word -> tokens.any { it.startsWith(word) } }
            }
            DictionarySearchQuery.Plan.None -> false
        }

    fun toggleSaveWord(entryUid: String) {
        val alreadySaved = entryUid in _uiState.value.savedWordUids
        viewModelScope.launch {
            if (alreadySaved) {
                dao.removeSavedWord(entryUid)
                showToast("Removed from saved")
            } else {
                dao.saveWord(SavedWordEntity(entryUid, System.currentTimeMillis()))
                showToast("Saved to deck")
            }
        }
    }

    fun setAaSheetOpen(open: Boolean) {
        _uiState.update { it.copy(showAaSheet = open) }
    }

    fun setPassSheetOpen(open: Boolean) {
        _uiState.update { it.copy(showPassSheet = open) }
    }

    fun updateDisplay(transform: (DisplaySettings) -> DisplaySettings) {
        viewModelScope.launch { prefsStore.updateDisplay(transform) }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            val freshPrefs = prefsStore.prefsFlow.first()
            val result = BackupManager.exportToUri(getApplication(), uri, dao, freshPrefs)
            result.onSuccess { count -> showToast("Exported $count items to JSON") }
                .onFailure { showToast("Couldn't export backup. Check storage space or choose another location.") }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            val result = BackupManager.importFromUri(getApplication(), uri, userDb, prefsStore)
            result.onSuccess { count ->
                cachedCardEntities = dao.getAllCards().associateBy { it.cardKey }
                recomputeDueQueue(resetSession = true)
                refreshCurrentReviewPreview()
                showToast("Imported $count items from backup")
            }.onFailure { error ->
                showToast(friendlyImportFailureMessage(error))
            }
        }
    }

    /**
     * Maps backup import failures to friendly copy by exception type only.
     * Never inspects or interpolates raw exception messages/paths.
     */
    private fun friendlyImportFailureMessage(error: Throwable): String = when (error) {
        is IllegalArgumentException, is JSONException ->
            "That file doesn't look like a valid JadePass backup."
        else ->
            "Couldn't import backup. Please check the file and try again."
    }

    fun flipReviewCard() {
        _uiState.update { it.copy(reviewFlipped = true) }
    }

    fun toggleReviewBridgePeek() {
        _uiState.update { it.copy(reviewBridgePeek = !it.reviewBridgePeek) }
    }

    fun prepareReviewTab() {
        val state = _uiState.value
        if (state.reviewDone || state.sessionCardKeys.isEmpty()) {
            val (dueKeys, waiting, unlockedCount) = computeDueKeys(state.primaryTrack, System.currentTimeMillis(), state.reviewLineFilter)
            if (dueKeys.isNotEmpty()) {
                _uiState.update {
                    it.copy(
                        dueCardKeys = dueKeys,
                        sessionCardKeys = dueKeys,
                        newCardsWaitingToday = waiting,
                        unlockedReviewCount = unlockedCount,
                        practiceAhead = false,
                        reviewIndex = 0,
                        reviewDone = false,
                        reviewFlipped = false,
                        reviewBridgePeek = false,
                        reviewCounts = emptyMap(),
                        lastUndo = null
                    )
                }
                refreshCurrentReviewPreview()
            }
        }
    }

    fun startPracticeAhead() {
        val state = _uiState.value
        val studiedAnyTrack = cachedCardEntities.keys.map { it.substringBeforeLast("_") }.toSet()
        val unlockedKeys = ContentRegistry.unlockedReviewCards(
            completedEpisodeIds = state.completedEpisodeIds,
            hasOnboarded = state.hasOnboarded,
            alreadyStudiedKeys = studiedAnyTrack
        ).filter { state.reviewLineFilter == null || it.lineId == state.reviewLineFilter }.map { it.cardKey }
        _uiState.update {
            it.copy(
                sessionCardKeys = unlockedKeys,
                unlockedReviewCount = unlockedKeys.size,
                practiceAhead = true,
                reviewIndex = 0,
                reviewDone = false,
                reviewFlipped = false,
                reviewBridgePeek = false,
                reviewCounts = emptyMap(),
                lastUndo = null
            )
        }
        refreshCurrentReviewPreview()
    }

    fun gradeReviewCard(rating: FsrsRating) {
        if (isGrading) return
        audioPlayer.stop()
        val state = _uiState.value
        val cards = state.sessionCards()
        if (state.reviewIndex !in cards.indices) return
        val card = cards[state.reviewIndex]
        val gradedIndex = state.reviewIndex
        val now = System.currentTimeMillis()
        val tid = trackId(state.primaryTrack)
        val key = "${card.cardKey}_$tid"

        isGrading = true
        viewModelScope.launch {
            try {
                val prevEntity = dao.getCard(key)
                val wasNew = prevEntity == null
                val prevModel = prevEntity?.toModel() ?: FsrsCardState()
                val result = scheduler.schedule(prevModel, rating, now)
                dao.upsertCard(result.nextState.toEntity(key, card.entryUid, tid))
                if (wasNew) {
                    val fresh = _uiState.value
                    val today = todayIso()
                    val used = (if (fresh.newCardQuotaDate == today) fresh.newCardsStudiedToday else 0) + 1
                    val extra = if (fresh.newCardQuotaDate == today) fresh.extraNewCardsGranted else 0
                    prefsStore.setNewCardQuota(today, used, extra)
                    _uiState.update { it.copy(newCardQuotaDate = today, newCardsStudiedToday = used, extraNewCardsGranted = extra) }
                }
                val logId = dao.insertReviewLog(
                    ReviewLogEntity(
                        cardKey = key,
                        reviewedAtUtcMillis = now,
                        rating = rating.value,
                        elapsedMillis = prevModel.lastReviewUtcMillis?.let { (now - it).coerceAtLeast(0L) } ?: 0L,
                        schedulerVersion = FsrsScheduler.SCHEDULER_VERSION
                    )
                )
                markActiveStudyToday()

                _uiState.update { current ->
                    val nextCounts = current.reviewCounts.toMutableMap().apply {
                        put(rating, (get(rating) ?: 0) + 1)
                    }
                    val nextIndex = gradedIndex + 1
                    val isDone = nextIndex >= cards.size
                    current.copy(
                        reviewIndex = if (isDone) gradedIndex else nextIndex,
                        reviewDone = isDone,
                        reviewFlipped = false,
                        reviewBridgePeek = false,
                        reviewCounts = nextCounts,
                        lastUndo = UndoGradeSnapshot(gradedIndex, card.cardKey, key, tid, logId, rating, prevEntity),
                        toastMessage = "Graded ${rating.name.lowercase().replaceFirstChar { c -> c.uppercase() }} (${result.intervalLabel})"
                    )
                }
                refreshCurrentReviewPreview()
            } finally {
                isGrading = false
            }
        }
    }

    fun undoLastGrade() {
        if (isGrading) return
        val snap = _uiState.value.lastUndo ?: return
        if (trackId(_uiState.value.primaryTrack) != snap.trackId) {
            showToast("Switch back to original track to undo")
            return
        }

        isGrading = true
        viewModelScope.launch {
            try {
                if (snap.prevEntity != null) {
                    dao.upsertCard(snap.prevEntity)
                    cachedCardEntities = cachedCardEntities + (snap.entityKey to snap.prevEntity)
                } else {
                    dao.deleteCard(snap.entityKey)
                    cachedCardEntities = cachedCardEntities - snap.entityKey
                }
                dao.deleteReviewLogById(snap.logId)

                val state = _uiState.value
                val (nextDate, nextUsed, nextExtra) = rollbackNewCardQuota(
                    today = todayIso(),
                    quotaDate = state.newCardQuotaDate,
                    studiedToday = state.newCardsStudiedToday,
                    extraGranted = state.extraNewCardsGranted,
                    wasNew = snap.prevEntity == null
                )
                if (snap.prevEntity == null && nextUsed != state.newCardsStudiedToday) {
                    prefsStore.setNewCardQuota(nextDate, nextUsed, nextExtra)
                }

                _uiState.update {
                    val counts = it.reviewCounts.toMutableMap().apply {
                        put(snap.rating, ((get(snap.rating) ?: 1) - 1).coerceAtLeast(0))
                    }
                    it.copy(
                        newCardQuotaDate = nextDate,
                        newCardsStudiedToday = nextUsed,
                        extraNewCardsGranted = nextExtra,
                        reviewIndex = snap.cardIndex.coerceIn(0, (it.sessionCardKeys.size - 1).coerceAtLeast(0)),
                        reviewDone = false,
                        reviewFlipped = true,
                        reviewCounts = counts,
                        lastUndo = null,
                        toastMessage = null
                    )
                }
                recomputeDueQueue(resetSession = false)
                refreshCurrentReviewPreview()
            } finally {
                isGrading = false
            }
        }
    }

    fun resetReviewSession() {
        val state = _uiState.value
        val (dueKeys, waiting, unlockedCount) = computeDueKeys(state.primaryTrack, System.currentTimeMillis(), state.reviewLineFilter)
        if (dueKeys.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    dueCardKeys = dueKeys,
                    sessionCardKeys = dueKeys,
                    newCardsWaitingToday = waiting,
                    unlockedReviewCount = unlockedCount,
                    practiceAhead = false,
                    reviewIndex = 0,
                    reviewDone = false,
                    reviewFlipped = false,
                    reviewBridgePeek = false,
                    reviewCounts = emptyMap(),
                    lastUndo = null
                )
            }
            refreshCurrentReviewPreview()
        } else {
            startPracticeAhead()
        }
    }

    fun nextShareCard() {
        audioPlayer.stop()
        val size = ContentRegistry.activeShareCards.size.coerceAtLeast(1)
        _uiState.update { it.copy(shareIndex = (it.shareIndex + 1) % size) }
    }

    fun setShareIndex(index: Int) {
        val maxIdx = (ContentRegistry.activeShareCards.size - 1).coerceAtLeast(0)
        val safe = index.coerceIn(0, maxIdx)
        if (safe == _uiState.value.shareIndex) return
        audioPlayer.stop()
        _uiState.update { it.copy(shareIndex = safe) }
    }

    fun setShareDark(dark: Boolean) {
        _uiState.update { it.copy(shareDarkOverride = dark) }
    }

    fun exportShareCard(bitmap: Bitmap) {
        viewModelScope.launch {
            runCatching { ShareCardExporter.exportAndShare(getApplication(), bitmap) }
                .onFailure { showToast("Could not export share card. Please try again.") }
        }
    }

    fun markStoryDone(storyId: String) {
        viewModelScope.launch {
            dao.markEpisodeDone(LessonProgressEntity(storyId, System.currentTimeMillis()))
            markActiveStudyToday()
        }
        _uiState.update {
            it.copy(completedEpisodeIds = it.completedEpisodeIds + storyId)
        }
        showToast("Story marked complete")
    }

    fun playSpeech(
        id: String,
        text: String,
        langTag: String,
        assetPath: String? = null,
        speedOverride: Float? = null,
        clipId: String? = null,
        speakerId: String? = null
    ): Long {
        autoPlayJob?.cancel()
        return audioPlayer.play(
            id = id,
            text = text,
            langTag = langTag,
            slow = _uiState.value.display.slowAudio,
            assetPath = assetPath,
            speedOverride = speedOverride,
            clipId = clipId,
            speakerId = speakerId
        )
    }

    fun stopAudio() {
        audioPlayer.stop()
    }

    fun showToast(msg: String) {
        _uiState.update { it.copy(toastMessage = msg) }
    }

    fun dismissToast() {
        _uiState.update { it.copy(toastMessage = null, lastUndo = null) }
    }

    private fun refreshCurrentReviewPreview() {
        previewJob?.cancel()
        val state = _uiState.value
        val card = state.sessionCards().getOrNull(state.reviewIndex) ?: run {
            _uiState.update { it.copy(currentPreview = null) }
            return
        }
        val tid = trackId(state.primaryTrack)
        val key = "${card.cardKey}_$tid"
        previewJob = viewModelScope.launch {
            val entity = dao.getCard(key)
            val model = entity?.toModel() ?: FsrsCardState()
            val preview = scheduler.preview(model, System.currentTimeMillis())
            _uiState.update { it.copy(currentPreview = preview) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
        dictionaryRepo.close()
    }
}

private fun FsrsCardEntity.toModel(): FsrsCardState = FsrsCardState(
    stability = stability,
    difficulty = difficulty,
    elapsedDays = elapsedDays,
    scheduledDays = scheduledDays,
    reps = reps,
    lapses = lapses,
    phase = runCatching { CardPhase.valueOf(phase) }.getOrDefault(CardPhase.NEW),
    lastReviewUtcMillis = lastReviewUtcMillis,
    dueUtcMillis = dueUtcMillis
)

private fun FsrsCardState.toEntity(cardKey: String, entryUid: String, trackId: String): FsrsCardEntity =
    FsrsCardEntity(
        cardKey = cardKey,
        entryUid = entryUid,
        trackId = trackId,
        stability = stability,
        difficulty = difficulty,
        elapsedDays = elapsedDays,
        scheduledDays = scheduledDays,
        reps = reps,
        lapses = lapses,
        phase = phase.name,
        lastReviewUtcMillis = lastReviewUtcMillis,
        dueUtcMillis = dueUtcMillis
    )

internal fun rollbackNewCardQuota(
    today: String,
    quotaDate: String,
    studiedToday: Int,
    extraGranted: Int,
    wasNew: Boolean
): Triple<String, Int, Int> {
    if (!wasNew || quotaDate != today) {
        return Triple(quotaDate, studiedToday, extraGranted)
    }
    return Triple(today, (studiedToday - 1).coerceAtLeast(0), extraGranted)
}
