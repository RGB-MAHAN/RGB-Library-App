package com.rgblibrary.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rgblibrary.app.core.design.ErrorState
import com.rgblibrary.app.core.design.LoadingState
import com.rgblibrary.app.core.design.OfflineNotice
import com.rgblibrary.app.core.i18n.tr
import com.rgblibrary.app.core.theme.RgbLibraryTheme
import com.rgblibrary.app.core.theme.RgbTheme
import com.rgblibrary.app.data.mock.SeedCatalog
import com.rgblibrary.app.domain.model.LanguageCode
import com.rgblibrary.app.domain.model.ThemeMode
import com.rgblibrary.app.ui.audio.FullPlayerSheet
import com.rgblibrary.app.ui.audio.MiniPlayer
import com.rgblibrary.app.ui.auth.AuthScreen
import com.rgblibrary.app.ui.navigation.NavigationShell
import com.rgblibrary.app.ui.screens.DiscoverScreen
import com.rgblibrary.app.ui.screens.HomeScreen
import com.rgblibrary.app.ui.screens.LibraryScreen
import com.rgblibrary.app.ui.screens.PodcastsScreen
import com.rgblibrary.app.ui.screens.ProfileScreen
import com.rgblibrary.app.ui.sheets.BookDetailSheet
import com.rgblibrary.app.ui.sheets.PersonDetailSheet
import com.rgblibrary.app.ui.sheets.SearchOverlay
import com.rgblibrary.app.ui.sheets.SeriesDetailSheet
import com.rgblibrary.app.ui.viewmodel.AppTab
import com.rgblibrary.app.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        intent?.let { viewModel.handleDeepLink(it) }

        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            val lang = state.prefs.language
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (state.prefs.theme) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> systemDark
            }
            val layoutDirection = if (lang == LanguageCode.FA) LayoutDirection.Rtl else LayoutDirection.Ltr

            RgbLibraryTheme(
                darkTheme = darkTheme,
                lang = lang,
                fontScale = state.prefs.fontScale,
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                    val c = RgbTheme.colors
                    val showAuth = state.pendingGoogle != null || (state.authScreenOpen && !state.guestBypassed)

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(c.bg),
                    ) {
                        when {
                            state.isLoading -> {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    LoadingState(
                                        label = tr(lang, "در حال آماده‌سازی کتابخانه...", "Preparing RGB Library..."),
                                    )
                                }
                            }

                            showAuth -> {
                                AuthScreen(
                                    lang = lang,
                                    prefs = state.prefs,
                                    initialMode = state.authMode,
                                    pendingGoogle = state.pendingGoogle,
                                    onToggleLanguage = {
                                        viewModel.updatePrefs { p ->
                                            p.copy(language = if (p.language == LanguageCode.FA) LanguageCode.EN else LanguageCode.FA)
                                        }
                                    },
                                    onToggleTheme = {
                                        viewModel.updatePrefs { p ->
                                            p.copy(theme = if (darkTheme) ThemeMode.LIGHT else ThemeMode.DARK)
                                        }
                                    },
                                    onAuthSuccess = { user, profile, warning ->
                                        viewModel.applySignedIn(user, profile, warning)
                                    },
                                    onContinueAsGuest = { viewModel.continueAsGuest() },
                                )
                            }

                            else -> {
                                val activeEp = state.activeEpisode
                                val activeSer = state.activeSeries

                                NavigationShell(
                                    currentTab = state.currentTab,
                                    lang = lang,
                                    isPlaying = state.isPlaying,
                                    reducedMotion = state.prefs.reducedMotion,
                                    onSelectTab = { viewModel.selectTab(it) },
                                    onOpenSearch = { viewModel.openSearch() },
                                    miniPlayer = if (activeEp != null && activeSer != null && !state.playerExpanded) {
                                        {
                                            MiniPlayer(
                                                episode = activeEp,
                                                series = activeSer,
                                                isPlaying = state.isPlaying,
                                                currentTimeSec = state.currentTimeSec,
                                                lang = lang,
                                                onTogglePlay = { viewModel.togglePlayPause() },
                                                onSkipForward = { viewModel.skipBy(10) },
                                                onExpand = { viewModel.expandPlayer() },
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                ) {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        if (state.prefs.simulatedOffline) {
                                            OfflineNotice(
                                                lang = lang,
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                            )
                                        }

                                        if (state.prefs.simulatedError) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(16.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                ErrorState(
                                                    title = tr(lang, "خطای شبیه‌سازی‌شده در بارگذاری", "Simulated loading error"),
                                                    description = tr(
                                                        lang,
                                                        "برای بازگشت به حالت عادی روی تلاش دوباره بزنید.",
                                                        "Tap retry to clear the simulated error state.",
                                                    ),
                                                    retryLabel = tr(lang, "تلاش دوباره", "Retry"),
                                                    onRetry = {
                                                        viewModel.updatePrefs { it.copy(simulatedError = false) }
                                                    },
                                                )
                                            }
                                        } else {
                                            when (state.currentTab) {
                                                AppTab.HOME -> HomeScreen(
                                                    books = state.books,
                                                    series = state.series,
                                                    episodes = state.episodes,
                                                    collections = state.collections,
                                                    genres = state.genres,
                                                    progressList = state.progressList,
                                                    favoriteIds = state.favorites,
                                                    peopleById = SeedCatalog.peopleById,
                                                    lang = lang,
                                                    onOpenSearch = { viewModel.openSearch() },
                                                    onSelectBook = { viewModel.openBook(it) },
                                                    onSelectSeries = { viewModel.openSeries(it) },
                                                    onNavigateGenre = { viewModel.navigateDiscoverWithGenre(it) },
                                                    onNavigateDiscover = { viewModel.selectTab(AppTab.DISCOVER) },
                                                )

                                                AppTab.DISCOVER -> DiscoverScreen(
                                                    books = state.books,
                                                    genres = state.genres,
                                                    peopleById = SeedCatalog.peopleById,
                                                    initialGenre = state.discoverInitialGenre,
                                                    lang = lang,
                                                    onSelectBook = { viewModel.openBook(it) },
                                                )

                                                AppTab.PODCASTS -> PodcastsScreen(
                                                    series = state.series,
                                                    episodes = state.episodes,
                                                    peopleById = SeedCatalog.peopleById,
                                                    entitlement = state.entitlement,
                                                    activeEpisodeId = state.activeEpisodeId,
                                                    isPlaying = state.isPlaying,
                                                    currentTimeSec = state.currentTimeSec,
                                                    lang = lang,
                                                    onSelectSeries = { viewModel.openSeries(it) },
                                                    onSelectPerson = { viewModel.openPerson(it) },
                                                    onPlayEpisode = { ep, sec -> viewModel.playEpisode(ep, sec) },
                                                    onTogglePlay = { viewModel.togglePlayPause() },
                                                    onSaveClipNote = { epId, sec, excerpt, body ->
                                                        viewModel.saveClipNote(epId, sec, excerpt, body)
                                                    },
                                                )

                                                AppTab.LIBRARY -> LibraryScreen(
                                                    books = state.books,
                                                    shelves = state.shelves,
                                                    favoriteIds = state.favorites,
                                                    bookmarks = state.bookmarks,
                                                    notes = state.notes,
                                                    peopleById = SeedCatalog.peopleById,
                                                    entitlement = state.entitlement,
                                                    lang = lang,
                                                    onSelectBook = { viewModel.openBook(it) },
                                                    onCreateShelf = { viewModel.createShelf(it) },
                                                    onActivateDemo = { viewModel.activateDemoPass() },
                                                    onCancelDemo = { viewModel.cancelDemoPass() },
                                                )

                                                AppTab.PROFILE -> ProfileScreen(
                                                    reader = state.reader,
                                                    authUser = state.authUser,
                                                    profileRecord = state.profileRecord,
                                                    prefs = state.prefs,
                                                    lang = lang,
                                                    onUpdatePrefs = { viewModel.updatePrefs(it) },
                                                    onResetAll = { viewModel.resetLocalData() },
                                                    onOpenAuth = { viewModel.openAuth(it) },
                                                    onSignOut = { viewModel.signOut() },
                                                    onProfileUpdated = { viewModel.applyProfileUpdated(it) },
                                                )
                                            }
                                        }
                                    }
                                }

                                // Overlays
                                AnimatedVisibility(
                                    visible = state.searchOpen,
                                    enter = fadeIn(),
                                    exit = fadeOut(),
                                ) {
                                    SearchOverlay(
                                        lang = lang,
                                        history = state.searchHistory,
                                        peopleById = SeedCatalog.peopleById,
                                        seriesById = SeedCatalog.seriesById,
                                        onSearch = { viewModel.performSearch(it) },
                                        onCommitHistory = { viewModel.commitSearchHistory(it) },
                                        onRemoveHistory = { viewModel.removeSearchHistoryItem(it) },
                                        onClearHistory = { viewModel.clearSearchHistory() },
                                        onSelectBook = { viewModel.openBook(it) },
                                        onSelectEpisode = { ep, sec ->
                                            viewModel.closeSearch()
                                            viewModel.playEpisode(ep, sec)
                                            viewModel.expandPlayer()
                                        },
                                        onSelectPerson = { viewModel.openPerson(it) },
                                        onClose = { viewModel.closeSearch() },
                                    )
                                }

                                state.selectedBook?.let { book ->
                                    BookDetailSheet(
                                        book = book,
                                        allBooks = state.books,
                                        peopleById = SeedCatalog.peopleById,
                                        publishersById = SeedCatalog.publishersById,
                                        shelves = state.shelves,
                                        reviews = state.reviews,
                                        helpfulReviewIds = state.helpfulReviewIds,
                                        isFavorite = book.id in state.favorites,
                                        entitlement = state.entitlement,
                                        lang = lang,
                                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                                        onToggleBookInShelf = { shId, bId -> viewModel.toggleBookInShelf(shId, bId) },
                                        onCreateShelfAndAdd = { name, bId -> viewModel.createShelf(name, bId) },
                                        onStartReading = { viewModel.recordBookSession(it, "reading") },
                                        onStartListening = { b ->
                                            viewModel.recordBookSession(b, "listening")
                                            if (b.audioSeriesId != null) {
                                                viewModel.closeDetailSheets()
                                                viewModel.expandPlayer()
                                            }
                                        },
                                        onAddReview = { bId, rating, body -> viewModel.addReview(bId, rating, body) },
                                        onToggleHelpful = { viewModel.toggleHelpfulReview(it) },
                                        onSelectPerson = { viewModel.openPerson(it) },
                                        onSelectBook = { viewModel.openBook(it) },
                                        onClose = { viewModel.closeDetailSheets() },
                                    )
                                }

                                state.selectedSeries?.let { ser ->
                                    SeriesDetailSheet(
                                        series = ser,
                                        episodes = state.episodes,
                                        peopleById = SeedCatalog.peopleById,
                                        entitlement = state.entitlement,
                                        activeEpisodeId = state.activeEpisodeId,
                                        isPlaying = state.isPlaying,
                                        lang = lang,
                                        onPlayEpisode = { ep -> viewModel.playEpisode(ep) },
                                        onTogglePlay = { viewModel.togglePlayPause() },
                                        onSelectPerson = { viewModel.openPerson(it) },
                                        onClose = { viewModel.closeDetailSheets() },
                                    )
                                }

                                state.selectedPerson?.let { person ->
                                    PersonDetailSheet(
                                        person = person,
                                        allBooks = state.books,
                                        allSeries = state.series,
                                        lang = lang,
                                        onSelectBook = { viewModel.openBook(it) },
                                        onSelectSeries = { viewModel.openSeries(it) },
                                        onClose = { viewModel.closeDetailSheets() },
                                    )
                                }

                                AnimatedVisibility(
                                    visible = state.playerExpanded && activeEp != null && activeSer != null,
                                    enter = slideInVertically { it } + fadeIn(),
                                    exit = slideOutVertically { it } + fadeOut(),
                                ) {
                                    if (activeEp != null && activeSer != null) {
                                        FullPlayerSheet(
                                            episode = activeEp,
                                            series = activeSer,
                                            segments = SeedCatalog.transcriptsByEpisode[activeEp.id].orEmpty(),
                                            peopleById = SeedCatalog.peopleById,
                                            allSeriesById = SeedCatalog.seriesById,
                                            queue = state.queueEpisodes,
                                            isPlaying = state.isPlaying,
                                            currentTimeSec = state.currentTimeSec,
                                            speed = state.speed,
                                            volume = state.volume,
                                            sleepTimer = state.sleepTimer,
                                            sleepRemainingSec = state.sleepRemainingSec,
                                            smartRewindNotice = state.smartRewindNotice,
                                            lang = lang,
                                            onTogglePlay = { viewModel.togglePlayPause() },
                                            onSeek = { viewModel.seekTo(it) },
                                            onSkip = { viewModel.skipBy(it) },
                                            onChangeSpeed = { viewModel.setSpeed(it) },
                                            onChangeVolume = { viewModel.setVolume(it) },
                                            onChangeSleepTimer = { viewModel.setSleepTimer(it) },
                                            onBookmarkNow = { viewModel.bookmarkCurrentMoment() },
                                            onPlayQueueItem = { viewModel.playEpisode(it) },
                                            onMoveQueueItem = { idx, dir -> viewModel.moveQueueItem(idx, dir) },
                                            onRemoveQueueItem = { viewModel.removeQueueItem(it) },
                                            onClose = { viewModel.collapsePlayer() },
                                        )
                                    }
                                }
                            }
                        }

                        // Toast / Banner notification
                        val banner = state.bannerMessage
                        if (!banner.isNullOrBlank()) {
                            BannerToast(
                                message = banner,
                                onDismiss = { viewModel.clearBanner() },
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .statusBarsPadding()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleDeepLink(intent)
    }
}

@Composable
private fun BannerToast(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = RgbTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(c.surfaceElevated)
            .border(1.dp, c.rgbB.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(Icons.Outlined.Info, contentDescription = null, tint = c.accentBlueText, modifier = Modifier.size(18.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = c.text,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onDismiss) {
            Icon(Icons.Outlined.Close, contentDescription = "Dismiss", tint = c.textMuted, modifier = Modifier.size(18.dp))
        }
    }
}
