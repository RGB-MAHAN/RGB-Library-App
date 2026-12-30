package com.rgblibrary.app.ui.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rgblibrary.app.audio.StudioAudioEngine
import com.rgblibrary.app.core.i18n.normalizePersianText
import com.rgblibrary.app.data.local.LocalPreferencesStore
import com.rgblibrary.app.data.mock.SeedCatalog
import com.rgblibrary.app.data.mock.SeedUserContent
import com.rgblibrary.app.data.supabase.AuthFlowResult
import com.rgblibrary.app.data.supabase.SupabaseAuthService
import com.rgblibrary.app.data.supabase.SupabaseProvider
import com.rgblibrary.app.data.supabase.UserProfileRecord
import com.rgblibrary.app.domain.model.*
import com.rgblibrary.app.domain.policy.AccessPolicy
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.handleDeeplinks
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

enum class AppTab { HOME, DISCOVER, PODCASTS, LIBRARY, PROFILE }
enum class AuthMode { LOGIN, SIGNUP, COMPLETE_GOOGLE, FORGOT }

data class PendingGoogleState(
    val authUser: UserInfo,
    val email: String,
    val displayName: String,
    val photoUrl: String,
    val suggestedUsername: String,
)

data class MainUiState(
    val isLoading: Boolean = true,
    val prefs: AppPreferences = AppPreferences(),
    val currentTab: AppTab = AppTab.HOME,
    val discoverInitialGenre: String = "all",

    // Auth state
    val authReady: Boolean = false,
    val authScreenOpen: Boolean = true,
    val authMode: AuthMode = AuthMode.LOGIN,
    val guestBypassed: Boolean = false,
    val authUser: UserInfo? = null,
    val profileRecord: UserProfileRecord? = null,
    val pendingGoogle: PendingGoogleState? = null,
    val reader: ReaderSummary = SeedUserContent.defaultGuestUser,
    val bannerMessage: String? = null,

    // Catalog & user data
    val books: List<Book> = SeedCatalog.books,
    val series: List<AudioSeries> = SeedCatalog.series,
    val episodes: List<Episode> = SeedCatalog.episodes,
    val people: List<Person> = SeedCatalog.people,
    val publishers: List<Publisher> = SeedCatalog.publishers,
    val collections: List<com.rgblibrary.app.domain.model.Collection> = SeedCatalog.collections,
    val genres: List<GenreSummary> = SeedCatalog.genres,
    val favorites: List<String> = SeedUserContent.defaultFavorites,
    val shelves: List<Shelf> = SeedUserContent.defaultShelves,
    val progressList: List<Progress> = SeedUserContent.defaultProgress,
    val bookmarks: List<Bookmark> = SeedUserContent.defaultBookmarks,
    val notes: List<Note> = SeedUserContent.defaultNotes,
    val reviews: List<Review> = SeedUserContent.defaultReviews,
    val helpfulReviewIds: List<String> = emptyList(),
    val searchHistory: List<String> = emptyList(),
    val entitlement: Entitlement = SeedUserContent.defaultEntitlement,

    // Overlays
    val searchOpen: Boolean = false,
    val selectedBook: Book? = null,
    val selectedSeries: AudioSeries? = null,
    val selectedPerson: Person? = null,

    // Audio player
    val activeEpisodeId: String? = null,
    val isPlaying: Boolean = false,
    val currentTimeSec: Int = 0,
    val speed: Float = 1.0f,
    val volume: Float = 0.72f,
    val playerExpanded: Boolean = false,
    val queueIds: List<String> = SeedCatalog.episodes.take(4).map { it.id },
    val sleepTimer: SleepTimerOption = SleepTimerOption.OFF,
    val sleepRemainingSec: Int? = null,
    val smartRewindNotice: Boolean = false,
) {
    val activeEpisode: Episode? get() = activeEpisodeId?.let { SeedCatalog.episodesById[it] }
    val activeSeries: AudioSeries? get() = activeEpisode?.let { SeedCatalog.seriesById[it.seriesId] }
    val queueEpisodes: List<Episode> get() = queueIds.mapNotNull { SeedCatalog.episodesById[it] }
    val isAuthenticated: Boolean get() = authUser != null && profileRecord != null
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val store = LocalPreferencesStore(application)
    private val audioEngine = StudioAudioEngine(viewModelScope)
    private val _state = MutableStateFlow(MainUiState())
    val state: StateFlow<MainUiState> = _state.asStateFlow()

    private var playbackTickerJob: Job? = null
    private var lastPausedAtMs: Long? = null
    private var playbackAccumulator: Float = 0f

    init {
        loadInitialData()
        observeSupabaseSession()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            val prefs = store.loadPreferences()
            val favorites = store.loadFavorites()
            val shelves = store.loadShelves()
            val progress = store.loadProgress()
            val bookmarks = store.loadBookmarks()
            val notes = store.loadNotes()
            val reviews = store.loadReviews()
            val helpful = store.loadHelpfulIds()
            val history = store.loadSearchHistory()
            val ent = store.loadEntitlement()

            _state.update {
                it.copy(
                    isLoading = false,
                    prefs = prefs,
                    favorites = favorites,
                    shelves = shelves,
                    progressList = progress,
                    bookmarks = bookmarks,
                    notes = notes,
                    reviews = reviews,
                    helpfulReviewIds = helpful,
                    searchHistory = history,
                    entitlement = ent,
                    books = computeBooksWithReviews(reviews),
                )
            }
        }
    }

    private fun observeSupabaseSession() {
        viewModelScope.launch {
            runCatching {
                SupabaseProvider.client.auth.sessionStatus.collect { status ->
                    when (status) {
                        is SessionStatus.Authenticated -> {
                            val user = status.session.user ?: SupabaseProvider.client.auth.currentUserOrNull()
                            if (user != null) {
                                handleAuthenticatedUser(user)
                            } else {
                                _state.update { it.copy(authReady = true) }
                            }
                        }
                        is SessionStatus.NotAuthenticated -> {
                            _state.update {
                                it.copy(
                                    authReady = true,
                                    authUser = null,
                                    profileRecord = null,
                                    pendingGoogle = null,
                                    reader = SeedUserContent.defaultGuestUser,
                                )
                            }
                        }
                        else -> {
                            // Initializing or refresh failure; allow UI to render
                            delay(1500)
                            _state.update { if (!it.authReady) it.copy(authReady = true) else it }
                        }
                    }
                }
            }.onFailure {
                _state.update { it.copy(authReady = true) }
            }
        }
    }

    fun handleDeepLink(intent: Intent) {
        runCatching {
            SupabaseProvider.client.handleDeeplinks(intent) { session ->
                viewModelScope.launch {
                    val user = session.user ?: SupabaseProvider.client.auth.currentUserOrNull()
                    if (user != null) {
                        handleAuthenticatedUser(user)
                    }
                }
            }
        }
    }

    private suspend fun handleAuthenticatedUser(user: UserInfo) {
        runCatching { SupabaseAuthService.resolvePostAuth(user) }
            .onSuccess { result ->
                when (result) {
                    is AuthFlowResult.SignedIn -> {
                        applySignedIn(result.authUser, result.profile, result.passwordLinkWarning)
                    }
                    is AuthFlowResult.NeedsProfile -> {
                        _state.update {
                            it.copy(
                                authReady = true,
                                authUser = result.authUser,
                                profileRecord = null,
                                pendingGoogle = PendingGoogleState(
                                    authUser = result.authUser,
                                    email = result.email,
                                    displayName = result.displayName,
                                    photoUrl = result.photoUrl,
                                    suggestedUsername = result.suggestedUsername,
                                ),
                                authMode = AuthMode.COMPLETE_GOOGLE,
                                authScreenOpen = true,
                            )
                        }
                    }
                    else -> Unit
                }
            }
            .onFailure {
                _state.update { it.copy(authReady = true) }
            }
    }

    fun applySignedIn(
        authUser: UserInfo,
        profile: UserProfileRecord,
        warning: String? = null,
    ) {
        val lang = LanguageCode.fromCode(profile.preferredLanguage)
        _state.update {
            it.copy(
                authReady = true,
                authUser = authUser,
                profileRecord = profile,
                pendingGoogle = null,
                guestBypassed = false,
                authScreenOpen = false,
                reader = profile.toReaderSummary(),
                prefs = it.prefs.copy(language = lang),
                bannerMessage = warning,
            )
        }
        viewModelScope.launch { store.savePreferences(_state.value.prefs) }
    }

    fun applyProfileUpdated(next: UserProfileRecord) {
        _state.update {
            it.copy(
                profileRecord = next,
                reader = next.toReaderSummary(),
                prefs = it.prefs.copy(language = LanguageCode.fromCode(next.preferredLanguage)),
                bannerMessage = if (it.prefs.language == LanguageCode.FA) "تغییرات پروفایل ذخیره شد." else "Profile saved.",
            )
        }
        viewModelScope.launch { store.savePreferences(_state.value.prefs) }
    }

    fun openAuth(mode: AuthMode = AuthMode.LOGIN) {
        _state.update { it.copy(authMode = mode, guestBypassed = false, authScreenOpen = true) }
    }

    fun continueAsGuest() {
        _state.update { it.copy(guestBypassed = true, authScreenOpen = false) }
    }

    fun signOut() {
        viewModelScope.launch {
            runCatching { SupabaseAuthService.signOut() }
            _state.update {
                it.copy(
                    authUser = null,
                    profileRecord = null,
                    pendingGoogle = null,
                    guestBypassed = false,
                    authMode = AuthMode.LOGIN,
                    authScreenOpen = true,
                    reader = SeedUserContent.defaultGuestUser,
                    bannerMessage = null,
                )
            }
        }
    }

    fun clearBanner() {
        _state.update { it.copy(bannerMessage = null) }
    }

    fun selectTab(tab: AppTab) {
        _state.update { it.copy(currentTab = tab) }
    }

    fun navigateDiscoverWithGenre(genre: String) {
        _state.update { it.copy(discoverInitialGenre = genre, currentTab = AppTab.DISCOVER) }
    }

    fun updatePrefs(transform: (AppPreferences) -> AppPreferences) {
        val updated = transform(_state.value.prefs)
        _state.update { it.copy(prefs = updated) }
        viewModelScope.launch {
            store.savePreferences(updated)
            val userId = _state.value.authUser?.id
            if (userId != null) {
                runCatching { SupabaseAuthService.syncUserPreferences(userId, updated) }
            }
        }
    }

    fun resetLocalData() {
        viewModelScope.launch {
            audioEngine.stop()
            playbackAccumulator = 0f
            store.resetAll()
            val defaultReviews = SeedUserContent.defaultReviews
            val freshBooks = computeBooksWithReviews(defaultReviews)
            _state.update {
                it.copy(
                    prefs = AppPreferences(),
                    favorites = SeedUserContent.defaultFavorites,
                    shelves = SeedUserContent.defaultShelves,
                    progressList = SeedUserContent.defaultProgress,
                    bookmarks = SeedUserContent.defaultBookmarks,
                    notes = SeedUserContent.defaultNotes,
                    reviews = defaultReviews,
                    helpfulReviewIds = emptyList(),
                    searchHistory = emptyList(),
                    entitlement = SeedUserContent.defaultEntitlement,
                    books = freshBooks,
                    selectedBook = it.selectedBook?.let { sel -> freshBooks.firstOrNull { b -> b.id == sel.id } },
                    isPlaying = false,
                    speed = 1.0f,
                    sleepTimer = SleepTimerOption.OFF,
                    sleepRemainingSec = null,
                    bannerMessage = if (it.prefs.language == LanguageCode.FA) "تنظیمات به حالت اولیه بازگشت." else "Local preferences reset.",
                )
            }
        }
    }

    // Overlays
    fun openSearch() = _state.update { it.copy(searchOpen = true) }
    fun closeSearch() = _state.update { it.copy(searchOpen = false) }
    fun openBook(book: Book) = _state.update { it.copy(selectedBook = book, selectedSeries = null, selectedPerson = null, searchOpen = false) }
    fun openSeries(series: AudioSeries) = _state.update { it.copy(selectedSeries = series, selectedBook = null, selectedPerson = null, searchOpen = false) }
    fun openPerson(person: Person) = _state.update { it.copy(selectedPerson = person, selectedBook = null, selectedSeries = null, searchOpen = false) }
    fun closeDetailSheets() = _state.update { it.copy(selectedBook = null, selectedSeries = null, selectedPerson = null) }

    // Search with Persian normalization
    fun performSearch(rawQuery: String): SearchResults {
        val q = normalizePersianText(rawQuery)
        if (q.isEmpty()) return SearchResults()
        val s = _state.value
        val matchedBooks = s.books.filter { b ->
            val author = SeedCatalog.peopleById[b.authorId]?.name
            val hay = normalizePersianText("${b.title.fa} ${b.title.en} ${b.subtitle.fa} ${b.subtitle.en} ${b.genreLabel.fa} ${b.genreLabel.en} ${author?.fa.orEmpty()} ${author?.en.orEmpty()}")
            hay.contains(q)
        }
        val matchedEpisodes = s.episodes.filter { ep ->
            val ser = SeedCatalog.seriesById[ep.seriesId]?.title
            normalizePersianText("${ep.title.fa} ${ep.title.en} ${ep.description.fa} ${ep.description.en} ${ser?.fa.orEmpty()} ${ser?.en.orEmpty()}").contains(q)
        }
        val matchedPeople = s.people.filter { p ->
            normalizePersianText("${p.name.fa} ${p.name.en} ${p.bio.fa} ${p.bio.en}").contains(q)
        }
        val matchedTranscripts = SeedCatalog.transcripts.mapNotNull { seg ->
            if (!normalizePersianText("${seg.text.fa} ${seg.text.en}").contains(q)) return@mapNotNull null
            val ep = SeedCatalog.episodesById[seg.episodeId] ?: return@mapNotNull null
            val ser = SeedCatalog.seriesById[ep.seriesId] ?: return@mapNotNull null
            TranscriptSearchHit(seg, ep, ser, SeedCatalog.peopleById[seg.speakerId])
        }
        return SearchResults(matchedBooks, matchedEpisodes, matchedPeople, matchedTranscripts)
    }

    fun commitSearchHistory(term: String) {
        val clean = term.trim()
        if (clean.isEmpty()) return
        val next = (listOf(clean) + _state.value.searchHistory.filterNot { it.equals(clean, ignoreCase = true) }).take(8)
        _state.update { it.copy(searchHistory = next) }
        viewModelScope.launch { store.saveSearchHistory(next) }
    }

    fun removeSearchHistoryItem(term: String) {
        val next = _state.value.searchHistory.filterNot { it == term }
        _state.update { it.copy(searchHistory = next) }
        viewModelScope.launch { store.saveSearchHistory(next) }
    }

    fun clearSearchHistory() {
        _state.update { it.copy(searchHistory = emptyList()) }
        viewModelScope.launch { store.saveSearchHistory(emptyList()) }
    }

    // Library actions
    fun toggleFavorite(bookId: String) {
        val current = _state.value.favorites
        val next = if (bookId in current) current - bookId else current + bookId
        _state.update { it.copy(favorites = next) }
        viewModelScope.launch { store.saveFavorites(next) }
    }

    fun createShelf(name: String, initialBookId: String? = null) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val shelf = Shelf(
            id = "shf-${UUID.randomUUID().toString().take(6)}",
            name = LocalizedText(clean, clean),
            description = LocalizedText("قفسهٔ شخصی", "Personal shelf"),
            bookIds = if (initialBookId != null) listOf(initialBookId) else emptyList(),
            isSystem = false,
        )
        val next = listOf(shelf) + _state.value.shelves
        _state.update { it.copy(shelves = next) }
        viewModelScope.launch { store.saveShelves(next) }
    }

    fun toggleBookInShelf(shelfId: String, bookId: String) {
        val next = _state.value.shelves.map { shelf ->
            if (shelf.id != shelfId) shelf
            else {
                val ids = if (bookId in shelf.bookIds) shelf.bookIds - bookId else shelf.bookIds + bookId
                shelf.copy(bookIds = ids)
            }
        }
        _state.update { it.copy(shelves = next) }
        viewModelScope.launch { store.saveShelves(next) }
    }

    fun recordBookSession(book: Book, mode: String): Boolean {
        val lang = _state.value.prefs.language
        val decision = AccessPolicy.evaluate(book.accessTier, _state.value.entitlement)
        if (!decision.allowed) {
            _state.update {
                it.copy(
                    bannerMessage = if (lang == LanguageCode.FA) {
                        "این اثر ویژه است؛ اشتراک نمایشی را در تب کتابخانه فعال کنید."
                    } else {
                        "This edition requires an active pass. Enable the demo pass in Library."
                    },
                )
            }
            return false
        }
        if (mode == "listening") {
            val ep = book.audioSeriesId?.let { sid ->
                _state.value.episodes.firstOrNull { it.seriesId == sid }
            }
            if (ep == null) {
                _state.update {
                    it.copy(
                        bannerMessage = if (lang == LanguageCode.FA) {
                            "برای این اثر هنوز نسخهٔ صوتی اختصاصی منتشر نشده است."
                        } else {
                            "No audio series is linked to this edition yet."
                        },
                    )
                }
                return false
            }
            playEpisode(ep)
            return true
        }
        val existing = _state.value.progressList.firstOrNull { it.contentId == book.id && it.contentType == "book" }
        val pos = existing?.positionSecOrPage ?: max(12, book.pageCount / 10)
        val prg = Progress(
            id = existing?.id ?: "prg-${book.id}",
            contentId = book.id,
            contentType = "book",
            positionSecOrPage = pos,
            totalSecOrPages = book.pageCount,
            percentComplete = ((pos.toFloat() / book.pageCount.coerceAtLeast(1)) * 100).toInt().coerceIn(1, 100),
            lastAccessedAt = nowIso(),
        )
        val next = (listOf(prg) + _state.value.progressList.filterNot { it.contentId == book.id && it.contentType == "book" })
        _state.update {
            it.copy(
                progressList = next,
                bannerMessage = if (lang == LanguageCode.FA) {
                    "جلسهٔ مطالعهٔ «${book.title.fa}» در ادامهٔ مطالعه ثبت شد."
                } else {
                    "Reading session saved for \"${book.title.en}\"."
                },
            )
        }
        viewModelScope.launch { store.saveProgress(next) }
        return true
    }

    fun addReview(bookId: String, rating: Int, body: String) {
        val clean = body.trim()
        if (clean.isEmpty()) return
        val name = _state.value.reader.displayName
        val review = Review(
            id = "rev-${UUID.randomUUID().toString().take(6)}",
            bookId = bookId,
            userName = LocalizedText(name, name),
            rating = rating.coerceIn(1, 5),
            body = LocalizedText(clean, clean),
            helpfulCount = 0,
            createdAt = nowIso(),
        )
        val nextReviews = listOf(review) + _state.value.reviews
        val nextBooks = computeBooksWithReviews(nextReviews)
        val refreshedSelected = _state.value.selectedBook?.let { sel -> nextBooks.firstOrNull { it.id == sel.id } ?: sel }
        _state.update { it.copy(reviews = nextReviews, books = nextBooks, selectedBook = refreshedSelected) }
        viewModelScope.launch { store.saveReviews(nextReviews) }
    }

    fun toggleHelpfulReview(reviewId: String) {
        val current = _state.value.helpfulReviewIds
        val wasHelpful = reviewId in current
        val nextHelpful = if (wasHelpful) current - reviewId else current + reviewId
        val nextReviews = _state.value.reviews.map { r ->
            if (r.id == reviewId) r.copy(helpfulCount = max(0, r.helpfulCount + if (wasHelpful) -1 else 1)) else r
        }
        _state.update { it.copy(helpfulReviewIds = nextHelpful, reviews = nextReviews) }
        viewModelScope.launch {
            store.saveHelpfulIds(nextHelpful)
            store.saveReviews(nextReviews)
        }
    }

    fun activateDemoPass() {
        val ent = Entitlement(
            id = "ent-demo-active",
            planCode = "annual",
            status = EntitlementStatus.ACTIVE,
            expiresAt = "2027-12-30T00:00:00Z",
            isDemo = true,
        )
        _state.update { it.copy(entitlement = ent) }
        viewModelScope.launch { store.saveEntitlement(ent) }
    }

    fun cancelDemoPass() {
        val ent = Entitlement(id = "ent-guest-001", planCode = "free", status = EntitlementStatus.NONE, isDemo = true)
        _state.update { it.copy(entitlement = ent) }
        viewModelScope.launch { store.saveEntitlement(ent) }
    }

    fun saveClipNote(episodeId: String, timestampSec: Int, excerpt: String, body: String) {
        val clean = body.trim()
        if (clean.isEmpty()) return
        val note = Note(
            id = "not-${UUID.randomUUID().toString().take(6)}",
            contentId = episodeId,
            contentType = "episode",
            positionSecOrPage = timestampSec,
            excerpt = excerpt,
            body = clean,
            createdAt = nowIso(),
        )
        val next = listOf(note) + _state.value.notes
        _state.update { it.copy(notes = next) }
        viewModelScope.launch { store.saveNotes(next) }
    }

    fun bookmarkCurrentMoment() {
        val ep = _state.value.activeEpisode ?: return
        val sec = _state.value.currentTimeSec
        val bm = Bookmark(
            id = "bmk-${UUID.randomUUID().toString().take(6)}",
            contentId = ep.id,
            contentType = "episode",
            positionSecOrPage = sec,
            label = LocalizedText("نشانک ${ep.title.fa}", "Bookmark: ${ep.title.en}"),
            createdAt = nowIso(),
        )
        val next = listOf(bm) + _state.value.bookmarks
        _state.update { it.copy(bookmarks = next) }
        viewModelScope.launch { store.saveBookmarks(next) }
    }

    // Audio playback controls
    fun playEpisode(ep: Episode, startSec: Int? = null) {
        val decision = AccessPolicy.evaluate(ep.accessTier, _state.value.entitlement)
        if (!decision.allowed) {
            _state.update {
                it.copy(
                    bannerMessage = if (it.prefs.language == LanguageCode.FA) {
                        "این قسمت ویژه است؛ اشتراک نمایشی را در تب کتابخانه فعال کنید."
                    } else {
                        "This episode is locked; activate the demo pass in Library to play it."
                    },
                )
            }
            return
        }
        val prevProgress = _state.value.progressList.firstOrNull { it.contentId == ep.id && it.contentType == "episode" }
        val seekTarget = startSec ?: if (_state.value.activeEpisodeId == ep.id) _state.value.currentTimeSec else (prevProgress?.positionSecOrPage ?: 0)
        val queue = if (ep.id in _state.value.queueIds) _state.value.queueIds else listOf(ep.id) + _state.value.queueIds

        _state.update {
            it.copy(
                activeEpisodeId = ep.id,
                currentTimeSec = seekTarget.coerceIn(0, ep.durationSec),
                isPlaying = true,
                queueIds = queue,
                smartRewindNotice = false,
            )
        }
        lastPausedAtMs = null
        audioEngine.start(_state.value.volume)
        ensureTickerRunning()
        saveEpisodeProgress(ep, seekTarget)
    }

    fun togglePlayPause() {
        val current = _state.value
        val ep = current.activeEpisode ?: return
        if (current.isPlaying) {
            lastPausedAtMs = System.currentTimeMillis()
            audioEngine.stop()
            _state.update { it.copy(isPlaying = false) }
            saveEpisodeProgress(ep, current.currentTimeSec)
        } else {
            // Smart rewind of 3s if paused for more than 12s
            val pausedMs = lastPausedAtMs
            val didRewind = pausedMs != null && (System.currentTimeMillis() - pausedMs) > 12_000L && current.currentTimeSec > 5
            val nextTime = if (didRewind) (current.currentTimeSec - 3).coerceAtLeast(0) else current.currentTimeSec
            lastPausedAtMs = null
            _state.update { it.copy(isPlaying = true, currentTimeSec = nextTime, smartRewindNotice = didRewind) }
            audioEngine.start(current.volume)
            ensureTickerRunning()
        }
    }

    fun seekTo(sec: Int) {
        val ep = _state.value.activeEpisode ?: return
        val clamped = sec.coerceIn(0, ep.durationSec)
        _state.update { it.copy(currentTimeSec = clamped) }
        saveEpisodeProgress(ep, clamped)
    }

    fun skipBy(deltaSec: Int) {
        val ep = _state.value.activeEpisode ?: return
        seekTo(_state.value.currentTimeSec + deltaSec)
    }

    fun setSpeed(speed: Float) {
        _state.update { it.copy(speed = speed.coerceIn(0.5f, 3.0f)) }
    }

    fun setVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        _state.update { it.copy(volume = clamped) }
        audioEngine.updateVolume(clamped)
    }

    fun setSleepTimer(option: SleepTimerOption) {
        val remaining = when (option.minutes) {
            null -> null
            -1 -> {
                val ep = _state.value.activeEpisode
                if (ep == null) null else {
                    val chLen = ceil(ep.durationSec.toDouble() / max(1, ep.chapterCount)).toInt().coerceAtLeast(1)
                    val chEnd = ((_state.value.currentTimeSec / chLen) + 1) * chLen
                    max(5, min(ep.durationSec, chEnd) - _state.value.currentTimeSec)
                }
            }
            else -> option.minutes * 60
        }
        _state.update { it.copy(sleepTimer = option, sleepRemainingSec = remaining) }
    }

    fun expandPlayer() = _state.update { it.copy(playerExpanded = true) }
    fun collapsePlayer() = _state.update { it.copy(playerExpanded = false) }

    fun moveQueueItem(index: Int, direction: Int) {
        val list = _state.value.queueIds.toMutableList()
        val target = index + direction
        if (index !in list.indices || target !in list.indices) return
        val tmp = list[index]
        list[index] = list[target]
        list[target] = tmp
        _state.update { it.copy(queueIds = list) }
    }

    fun removeQueueItem(episodeId: String) {
        val list = _state.value.queueIds.filterNot { it == episodeId }
        _state.update { it.copy(queueIds = list) }
    }

    private fun ensureTickerRunning() {
        if (playbackTickerJob?.isActive == true) return
        playbackTickerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val s = _state.value
                if (!s.isPlaying) continue
                val ep = s.activeEpisode ?: continue
                playbackAccumulator += s.speed
                val step = playbackAccumulator.toInt()
                if (step >= 1) playbackAccumulator -= step
                val nextTime = s.currentTimeSec + step
                val seg = SeedCatalog.transcriptsByEpisode[ep.id]?.firstOrNull { nextTime in it.startSec until it.endSec }
                audioEngine.updateSpeakerTone(seg?.speakerId)

                val nextSleep = s.sleepRemainingSec?.minus(1)
                if (nextSleep != null && nextSleep <= 0) {
                    audioEngine.stop()
                    playbackAccumulator = 0f
                    _state.update { it.copy(isPlaying = false, sleepTimer = SleepTimerOption.OFF, sleepRemainingSec = null) }
                    continue
                }

                if (nextTime >= ep.durationSec) {
                    audioEngine.stop()
                    playbackAccumulator = 0f
                    _state.update { it.copy(isPlaying = false, currentTimeSec = ep.durationSec, sleepRemainingSec = nextSleep) }
                    saveEpisodeProgress(ep, ep.durationSec)
                } else {
                    _state.update { it.copy(currentTimeSec = nextTime, sleepRemainingSec = nextSleep) }
                    if (step > 0 && nextTime % 10 == 0) saveEpisodeProgress(ep, nextTime)
                }
            }
        }
    }

    private fun saveEpisodeProgress(ep: Episode, sec: Int) {
        val pct = ((sec.toFloat() / ep.durationSec.coerceAtLeast(1)) * 100f).toInt().coerceIn(0, 100)
        val prg = Progress(
            id = "prg-${ep.id}",
            contentId = ep.id,
            contentType = "episode",
            positionSecOrPage = sec,
            totalSecOrPages = ep.durationSec,
            percentComplete = pct,
            lastAccessedAt = nowIso(),
        )
        val next = (listOf(prg) + _state.value.progressList.filterNot { it.contentId == ep.id && it.contentType == "episode" })
        _state.update { it.copy(progressList = next) }
        viewModelScope.launch { store.saveProgress(next) }
    }

    private fun computeBooksWithReviews(reviews: List<Review>): List<Book> {
        val defaultIds = SeedUserContent.defaultReviews.map { it.id }.toSet()
        val customByBook = reviews.filterNot { it.id in defaultIds }.groupBy { it.bookId }
        return SeedCatalog.books.map { book ->
            val custom = customByBook[book.id].orEmpty()
            if (custom.isEmpty()) book
            else {
                val total = book.reviewCount + custom.size
                val avg = (book.rating * book.reviewCount + custom.sumOf { it.rating }) / total.coerceAtLeast(1)
                book.copy(rating = ((avg * 10).toInt() / 10.0), reviewCount = total)
            }
        }
    }

    private fun nowIso(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return fmt.format(Date())
    }

    override fun onCleared() {
        audioEngine.stop()
        super.onCleared()
    }
}
