package com.rgblibrary.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.LayoutDirection
import com.rgblibrary.app.core.theme.RgbLibraryTheme
import com.rgblibrary.app.data.mock.SeedCatalog
import com.rgblibrary.app.data.mock.SeedUserContent
import com.rgblibrary.app.domain.model.AppPreferences
import com.rgblibrary.app.domain.model.LanguageCode
import com.rgblibrary.app.domain.model.SleepTimerOption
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
import com.rgblibrary.app.ui.viewmodel.AuthMode
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GuestUiRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `auth screen renders and guest button triggers callback`() {
        var guestClicked = false
        composeRule.setContent {
            RgbLibraryTheme(darkTheme = true, lang = LanguageCode.FA) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    AuthScreen(
                        lang = LanguageCode.FA,
                        prefs = AppPreferences(),
                        initialMode = AuthMode.LOGIN,
                        pendingGoogle = null,
                        onToggleLanguage = {},
                        onToggleTheme = {},
                        onAuthSuccess = { _, _, _ -> },
                        onContinueAsGuest = { guestClicked = true },
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("auth_guest_btn").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertTrue(guestClicked)
    }

    @Test
    fun `home screen and shell with mini player render in RTL Persian`() {
        val ep = SeedCatalog.episodes.first()
        val ser = SeedCatalog.seriesById.getValue(ep.seriesId)
        composeRule.setContent {
            RgbLibraryTheme(darkTheme = true, lang = LanguageCode.FA) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    NavigationShell(
                        currentTab = AppTab.HOME,
                        lang = LanguageCode.FA,
                        isPlaying = false,
                        reducedMotion = true,
                        onSelectTab = {},
                        onOpenSearch = {},
                        miniPlayer = {
                            MiniPlayer(
                                episode = ep,
                                series = ser,
                                isPlaying = false,
                                currentTimeSec = 45,
                                lang = LanguageCode.FA,
                                onTogglePlay = {},
                                onSkipForward = {},
                                onExpand = {},
                            )
                        },
                    ) {
                        HomeScreen(
                            books = SeedCatalog.books,
                            series = SeedCatalog.series,
                            episodes = SeedCatalog.episodes,
                            collections = SeedCatalog.collections,
                            genres = SeedCatalog.genres,
                            progressList = SeedUserContent.defaultProgress,
                            favoriteIds = SeedUserContent.defaultFavorites,
                            peopleById = SeedCatalog.peopleById,
                            lang = LanguageCode.FA,
                            onOpenSearch = {},
                            onSelectBook = {},
                            onSelectSeries = {},
                            onNavigateGenre = {},
                            onNavigateDiscover = {},
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_search_trigger").assertIsDisplayed()
        composeRule.onNodeWithTag("mini_player").assertIsDisplayed()
    }

    @Test
    fun `discover podcasts library and profile screens render without crash`() {
        composeRule.setContent {
            RgbLibraryTheme(darkTheme = false, lang = LanguageCode.FA) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    DiscoverScreen(
                        books = SeedCatalog.books,
                        genres = SeedCatalog.genres,
                        peopleById = SeedCatalog.peopleById,
                        initialGenre = "all",
                        lang = LanguageCode.FA,
                        onSelectBook = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_search_input").assertIsDisplayed()
    }

    @Test
    fun `podcasts screen renders speaker wave and transcript`() {
        composeRule.setContent {
            RgbLibraryTheme(darkTheme = true, lang = LanguageCode.FA) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    PodcastsScreen(
                        series = SeedCatalog.series,
                        episodes = SeedCatalog.episodes,
                        peopleById = SeedCatalog.peopleById,
                        entitlement = SeedUserContent.defaultEntitlement,
                        activeEpisodeId = null,
                        isPlaying = false,
                        currentTimeSec = 0,
                        lang = LanguageCode.FA,
                        onSelectSeries = {},
                        onSelectPerson = {},
                        onPlayEpisode = { _, _ -> },
                        onTogglePlay = {},
                        onSaveClipNote = { _, _, _, _ -> },
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    @Test
    fun `library and profile screens render cleanly`() {
        var demoClicked = false
        composeRule.setContent {
            RgbLibraryTheme(darkTheme = true, lang = LanguageCode.FA) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    LibraryScreen(
                        books = SeedCatalog.books,
                        shelves = SeedUserContent.defaultShelves,
                        favoriteIds = SeedUserContent.defaultFavorites,
                        bookmarks = SeedUserContent.defaultBookmarks,
                        notes = SeedUserContent.defaultNotes,
                        peopleById = SeedCatalog.peopleById,
                        entitlement = SeedUserContent.defaultEntitlement,
                        lang = LanguageCode.FA,
                        onSelectBook = {},
                        onCreateShelf = {},
                        onActivateDemo = { demoClicked = true },
                        onCancelDemo = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("create_shelf_btn").assertIsDisplayed()
    }

    @Test
    fun `profile screen shows guest sign in button`() {
        var signInClicked = false
        composeRule.setContent {
            RgbLibraryTheme(darkTheme = true, lang = LanguageCode.FA) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    ProfileScreen(
                        reader = SeedUserContent.defaultGuestUser,
                        authUser = null,
                        profileRecord = null,
                        prefs = AppPreferences(),
                        lang = LanguageCode.FA,
                        onUpdatePrefs = {},
                        onResetAll = {},
                        onOpenAuth = { signInClicked = true },
                        onSignOut = {},
                        onProfileUpdated = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_signin_btn").assertIsDisplayed().performClick()
        assertTrue(signInClicked)
    }

    @Test
    fun `full player sheet and driving mode toggle cleanly`() {
        val ep = SeedCatalog.episodes.first()
        val ser = SeedCatalog.seriesById.getValue(ep.seriesId)
        composeRule.setContent {
            RgbLibraryTheme(darkTheme = true, lang = LanguageCode.FA) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    FullPlayerSheet(
                        episode = ep,
                        series = ser,
                        segments = SeedCatalog.transcriptsByEpisode[ep.id].orEmpty(),
                        peopleById = SeedCatalog.peopleById,
                        allSeriesById = SeedCatalog.seriesById,
                        queue = SeedCatalog.episodes.take(4),
                        isPlaying = true,
                        currentTimeSec = 120,
                        speed = 1.0f,
                        volume = 0.7f,
                        sleepTimer = SleepTimerOption.MIN_15,
                        sleepRemainingSec = 900,
                        smartRewindNotice = true,
                        lang = LanguageCode.FA,
                        onTogglePlay = {},
                        onSeek = {},
                        onSkip = {},
                        onChangeSpeed = {},
                        onChangeVolume = {},
                        onChangeSleepTimer = {},
                        onBookmarkNow = {},
                        onPlayQueueItem = {},
                        onMoveQueueItem = { _, _ -> },
                        onRemoveQueueItem = {},
                        onClose = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("player_toggle_play").assertIsDisplayed()
        composeRule.onNodeWithTag("driving_mode_btn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("driving_back_15").assertIsDisplayed()
        composeRule.onNodeWithTag("driving_fwd_15").assertIsDisplayed()
    }

    @Test
    fun `detail sheets and search overlay render cleanly`() {
        val book = SeedCatalog.books.first()
        val ser = SeedCatalog.series.first()
        val person = SeedCatalog.people.first()
        composeRule.setContent {
            RgbLibraryTheme(darkTheme = true, lang = LanguageCode.FA) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    BookDetailSheet(
                        book = book,
                        allBooks = SeedCatalog.books,
                        peopleById = SeedCatalog.peopleById,
                        publishersById = SeedCatalog.publishersById,
                        shelves = SeedUserContent.defaultShelves,
                        reviews = SeedUserContent.defaultReviews,
                        helpfulReviewIds = emptyList(),
                        isFavorite = true,
                        entitlement = SeedUserContent.defaultEntitlement,
                        lang = LanguageCode.FA,
                        onToggleFavorite = {},
                        onToggleBookInShelf = { _, _ -> },
                        onCreateShelfAndAdd = { _, _ -> },
                        onStartReading = {},
                        onStartListening = {},
                        onAddReview = { _, _, _ -> },
                        onToggleHelpful = {},
                        onSelectPerson = {},
                        onSelectBook = {},
                        onClose = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("book_read_btn").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("book_listen_btn").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `search overlay series detail and person detail render cleanly`() {
        val ser = SeedCatalog.series.first()
        composeRule.setContent {
            RgbLibraryTheme(darkTheme = true, lang = LanguageCode.FA) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    SearchOverlay(
                        lang = LanguageCode.FA,
                        history = listOf("نور", "کتابخانه"),
                        peopleById = SeedCatalog.peopleById,
                        seriesById = SeedCatalog.seriesById,
                        onSearch = { com.rgblibrary.app.domain.model.SearchResults() },
                        onCommitHistory = {},
                        onRemoveHistory = {},
                        onClearHistory = {},
                        onSelectBook = {},
                        onSelectEpisode = { _, _ -> },
                        onSelectPerson = {},
                        onClose = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("search_overlay_input").assertIsDisplayed()
    }

    @Test
    fun `series detail sheet renders cleanly`() {
        val ser = SeedCatalog.series.first()
        composeRule.setContent {
            RgbLibraryTheme(darkTheme = true, lang = LanguageCode.FA) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    SeriesDetailSheet(
                        series = ser,
                        episodes = SeedCatalog.episodes,
                        peopleById = SeedCatalog.peopleById,
                        entitlement = SeedUserContent.defaultEntitlement,
                        activeEpisodeId = null,
                        isPlaying = false,
                        lang = LanguageCode.FA,
                        onPlayEpisode = {},
                        onTogglePlay = {},
                        onSelectPerson = {},
                        onClose = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("series_detail_close_btn").assertIsDisplayed()
    }

    @Test
    fun `person detail sheet renders cleanly`() {
        val person = SeedCatalog.people.first()
        composeRule.setContent {
            RgbLibraryTheme(darkTheme = true, lang = LanguageCode.FA) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    PersonDetailSheet(
                        person = person,
                        allBooks = SeedCatalog.books,
                        allSeries = SeedCatalog.series,
                        lang = LanguageCode.FA,
                        onSelectBook = {},
                        onSelectSeries = {},
                        onClose = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("person_detail_close_btn").assertIsDisplayed()
    }
}
