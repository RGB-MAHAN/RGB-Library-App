package com.rgblibrary.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.rgblibrary.app.core.i18n.formatClock
import com.rgblibrary.app.core.i18n.formatDuration
import com.rgblibrary.app.core.i18n.localizeNumber
import com.rgblibrary.app.core.i18n.normalizePersianText
import com.rgblibrary.app.data.mock.SeedCatalog
import com.rgblibrary.app.data.supabase.SupabaseAuthService
import com.rgblibrary.app.domain.model.AccessTier
import com.rgblibrary.app.domain.model.Entitlement
import com.rgblibrary.app.domain.model.EntitlementStatus
import com.rgblibrary.app.domain.model.LanguageCode
import com.rgblibrary.app.domain.model.SleepTimerOption
import com.rgblibrary.app.domain.model.ThemeMode
import com.rgblibrary.app.domain.policy.AccessDenyReason
import com.rgblibrary.app.domain.policy.AccessPolicy
import com.rgblibrary.app.ui.viewmodel.AppTab
import com.rgblibrary.app.ui.viewmodel.AuthMode
import com.rgblibrary.app.ui.viewmodel.MainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GuestFlowRobolectricTest {

    private lateinit var vm: MainViewModel

    @Before
    fun setUp() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        vm = MainViewModel(app)
    }

    @Test
    fun `app name matches RGB Library`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        assertEquals("RGB Library", app.getString(R.string.app_name))
    }

    @Test
    fun `guest enters app and can reopen auth from profile`() {
        assertTrue(vm.state.value.authScreenOpen)
        assertFalse(vm.state.value.guestBypassed)

        vm.continueAsGuest()
        assertTrue(vm.state.value.guestBypassed)
        assertFalse(vm.state.value.authScreenOpen)

        // Bug #1 regression check: tapping sign-in from Profile as guest MUST open AuthScreen
        vm.openAuth(AuthMode.LOGIN)
        assertTrue(vm.state.value.authScreenOpen)
        assertFalse(vm.state.value.guestBypassed)
        assertEquals(AuthMode.LOGIN, vm.state.value.authMode)
    }

    @Test
    fun `guest navigates all 5 tabs and discovers genre`() {
        vm.continueAsGuest()
        AppTab.entries.forEach { tab ->
            vm.selectTab(tab)
            assertEquals(tab, vm.state.value.currentTab)
        }
        val firstGenre = SeedCatalog.genres.first().key
        vm.navigateDiscoverWithGenre(firstGenre)
        assertEquals(AppTab.DISCOVER, vm.state.value.currentTab)
        assertEquals(firstGenre, vm.state.value.discoverInitialGenre)
    }

    @Test
    fun `persian normalization and universal search work across catalog`() {
        assertEquals("کتابخانه شبانه", normalizePersianText("كتابخانۀ\u200c شبانه"))
        assertEquals("کتاب", normalizePersianText("كتاب"))
        assertEquals("۱۲۳", localizeNumber(123, LanguageCode.FA))
        assertEquals("01:05", formatClock(65, LanguageCode.EN))
        assertEquals("۰۱:۰۵", formatClock(65, LanguageCode.FA))
        assertTrue(formatDuration(3660, LanguageCode.FA).contains("ساعت"))

        // Search with Arabic kaf/yeh should still match Persian books/transcripts
        val resArabic = vm.performSearch("كتاب")
        assertTrue("Expected books for Arabic-normalized query", resArabic.books.isNotEmpty())

        val resPeople = vm.performSearch("آرش")
        assertTrue(resPeople.people.isNotEmpty())

        // History add, dedupe, remove, clear
        vm.commitSearchHistory("نور")
        vm.commitSearchHistory("کتابخانه")
        vm.commitSearchHistory("نور")
        assertEquals(listOf("نور", "کتابخانه"), vm.state.value.searchHistory)
        vm.removeSearchHistoryItem("نور")
        assertEquals(listOf("کتابخانه"), vm.state.value.searchHistory)
        vm.clearSearchHistory()
        assertTrue(vm.state.value.searchHistory.isEmpty())
    }

    @Test
    fun `access policy gates locked books and episodes until demo pass activated`() {
        val freeDec = AccessPolicy.evaluate(AccessTier.FREE_INTRO, Entitlement("e1", status = EntitlementStatus.NONE))
        assertTrue(freeDec.allowed)
        assertEquals(AccessDenyReason.OK, freeDec.reason)

        val lockedDec = AccessPolicy.evaluate(AccessTier.SUBSCRIPTION_FULL, Entitlement("e1", status = EntitlementStatus.NONE))
        assertFalse(lockedDec.allowed)
        assertEquals(AccessDenyReason.REQUIRES_SUBSCRIPTION, lockedDec.reason)

        val expiredDec = AccessPolicy.evaluate(AccessTier.PREMIUM_CHAPTER, Entitlement("e1", status = EntitlementStatus.EXPIRED))
        assertFalse(expiredDec.allowed)
        assertEquals(AccessDenyReason.SUBSCRIPTION_EXPIRED, expiredDec.reason)

        val lockedBook = SeedCatalog.books.first { it.accessTier == AccessTier.SUBSCRIPTION_FULL }
        val lockedEp = SeedCatalog.episodes.first { it.accessTier == AccessTier.SUBSCRIPTION_FULL }
        val freeEp = SeedCatalog.episodes.first { it.accessTier == AccessTier.FREE_INTRO || it.accessTier == AccessTier.FREE_CHAPTER }

        // Ensure free tier active
        vm.cancelDemoPass()
        assertFalse(vm.recordBookSession(lockedBook, "reading"))
        assertNotNull(vm.state.value.bannerMessage)

        vm.clearBanner()
        vm.playEpisode(lockedEp)
        assertFalse(vm.state.value.isPlaying)
        assertNotNull(vm.state.value.bannerMessage)

        // Activate demo pass -> locked content unlocks
        vm.activateDemoPass()
        assertEquals(EntitlementStatus.ACTIVE, vm.state.value.entitlement.status)
        assertTrue(vm.recordBookSession(lockedBook, "reading"))
        vm.playEpisode(lockedEp)
        assertEquals(lockedEp.id, vm.state.value.activeEpisodeId)
        assertTrue(vm.state.value.isPlaying)

        // Free episode always works after returning to free tier
        vm.cancelDemoPass()
        vm.playEpisode(freeEp)
        assertEquals(freeEp.id, vm.state.value.activeEpisodeId)
        assertTrue(vm.state.value.isPlaying)
        vm.togglePlayPause()
        assertFalse(vm.state.value.isPlaying)
    }

    @Test
    fun `favorites shelves reviews and clip notes mutate state cleanly`() {
        val book = SeedCatalog.books.first()
        val hadFav = book.id in vm.state.value.favorites
        vm.toggleFavorite(book.id)
        assertEquals(!hadFav, book.id in vm.state.value.favorites)

        vm.createShelf("شب‌خوانی تست", book.id)
        val created = vm.state.value.shelves.first()
        assertEquals("شب‌خوانی تست", created.name.fa)
        assertTrue(book.id in created.bookIds)

        vm.toggleBookInShelf(created.id, book.id)
        assertFalse(book.id in vm.state.value.shelves.first { it.id == created.id }.bookIds)

        val beforeReviews = vm.state.value.reviews.size
        vm.addReview(book.id, 5, "عالی و آرامش‌بخش!")
        assertEquals(beforeReviews + 1, vm.state.value.reviews.size)
        val addedReview = vm.state.value.reviews.first()
        vm.toggleHelpfulReview(addedReview.id)
        assertEquals(1, vm.state.value.reviews.first { it.id == addedReview.id }.helpfulCount)
        vm.toggleHelpfulReview(addedReview.id)
        assertEquals(0, vm.state.value.reviews.first { it.id == addedReview.id }.helpfulCount)

        val ep = SeedCatalog.episodes.first()
        val beforeNotes = vm.state.value.notes.size
        vm.saveClipNote(ep.id, 42, "نمونه متن", "یادداشت تستی")
        assertEquals(beforeNotes + 1, vm.state.value.notes.size)
        assertEquals(42, vm.state.value.notes.first().positionSecOrPage)
    }

    @Test
    fun `player controls skip seek speed sleep timer bookmark and queue work`() {
        val freeEp = SeedCatalog.episodes.first { it.accessTier == AccessTier.FREE_INTRO || it.accessTier == AccessTier.FREE_CHAPTER }
        vm.playEpisode(freeEp, startSec = 30)
        assertEquals(30, vm.state.value.currentTimeSec)

        vm.skipBy(15)
        assertEquals(45, vm.state.value.currentTimeSec)
        vm.skipBy(-15)
        assertEquals(30, vm.state.value.currentTimeSec)
        vm.seekTo(-50)
        assertEquals(0, vm.state.value.currentTimeSec)
        vm.seekTo(freeEp.durationSec + 999)
        assertEquals(freeEp.durationSec, vm.state.value.currentTimeSec)

        vm.setSpeed(1.5f)
        assertEquals(1.5f, vm.state.value.speed, 0.001f)
        vm.setVolume(0.4f)
        assertEquals(0.4f, vm.state.value.volume, 0.001f)

        vm.setSleepTimer(SleepTimerOption.MIN_15)
        assertEquals(900, vm.state.value.sleepRemainingSec)
        vm.setSleepTimer(SleepTimerOption.END_CHAPTER)
        assertNotNull(vm.state.value.sleepRemainingSec)
        vm.setSleepTimer(SleepTimerOption.OFF)
        assertNull(vm.state.value.sleepRemainingSec)

        val beforeBookmarks = vm.state.value.bookmarks.size
        vm.seekTo(75)
        vm.bookmarkCurrentMoment()
        assertEquals(beforeBookmarks + 1, vm.state.value.bookmarks.size)
        assertEquals(75, vm.state.value.bookmarks.first().positionSecOrPage)

        // Queue reorder & remove
        val originalQueue = vm.state.value.queueIds
        assertTrue(originalQueue.size >= 2)
        val firstId = originalQueue[0]
        val secondId = originalQueue[1]
        vm.moveQueueItem(0, 1)
        assertEquals(secondId, vm.state.value.queueIds[0])
        assertEquals(firstId, vm.state.value.queueIds[1])
        vm.removeQueueItem(firstId)
        assertFalse(firstId in vm.state.value.queueIds)

        vm.expandPlayer()
        assertTrue(vm.state.value.playerExpanded)
        vm.collapsePlayer()
        assertFalse(vm.state.value.playerExpanded)
        vm.togglePlayPause()
    }

    @Test
    fun `preferences theme language and auth helpers behave reliably`() {
        vm.updatePrefs {
            it.copy(
                language = LanguageCode.EN,
                theme = ThemeMode.LIGHT,
                reducedMotion = true,
                simulatedOffline = true,
            )
        }
        assertEquals(LanguageCode.EN, vm.state.value.prefs.language)
        assertEquals(ThemeMode.LIGHT, vm.state.value.prefs.theme)
        assertTrue(vm.state.value.prefs.reducedMotion)
        assertTrue(vm.state.value.prefs.simulatedOffline)

        assertEquals("rgb_user", SupabaseAuthService.normalizeUsername("@RGB User!!"))
        assertTrue(SupabaseAuthService.suggestUsername("mahan@rgb.ir", "Mahan").length >= 3)
        assertEquals(4, SupabaseAuthService.evaluatePasswordStrength("Abcdef1234!@").score)
        assertTrue(SupabaseAuthService.mapError(IllegalArgumentException("username_taken"), LanguageCode.FA).contains("نام کاربری"))
        assertTrue(SupabaseAuthService.mapError(IllegalArgumentException("invalid login credentials"), LanguageCode.EN).contains("Incorrect"))
    }

    @Test
    fun `listening on book without audio series returns false and shows notice`() {
        val noAudioBook = SeedCatalog.books.firstOrNull { it.audioSeriesId == null } ?: return
        vm.activateDemoPass()
        vm.clearBanner()
        val started = vm.recordBookSession(noAudioBook, "listening")
        assertFalse(started)
        assertNotNull(vm.state.value.bannerMessage)
    }
}
