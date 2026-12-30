package com.rgblibrary.app.domain.model

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

const val APP_PACKAGE_ID = "com.rgblibrary.app"
const val APP_DISPLAY_NAME = "RGB Library"

@Serializable
enum class LanguageCode(val code: String) {
    FA("fa"),
    EN("en");

    companion object {
        fun fromCode(code: String?): LanguageCode = if (code == "en") EN else FA
    }
}

@Serializable
enum class ThemeMode(val code: String) {
    DARK("dark"),
    LIGHT("light"),
    SYSTEM("system");

    companion object {
        fun fromCode(code: String?): ThemeMode = when (code) {
            "light" -> LIGHT
            "system" -> SYSTEM
            else -> DARK
        }
    }
}

@Serializable
enum class AccessTier {
    FREE_INTRO,
    SAMPLE,
    FREE_CHAPTER,
    PREMIUM_CHAPTER,
    SUBSCRIPTION_FULL,
}

@Serializable
enum class SpeakerRole {
    HOST, GUEST, NARRATOR, AUTHOR, TRANSLATOR
}

@Serializable
enum class CoverMotif {
    WAVES, ASTROLABE, ARCHES, FOLIOS, MERIDIAN, HORIZON, PLEATS, CONSTELLATION
}

@Serializable
enum class CoverPaletteKey(val code: String) {
    INDIGO_AMBER("indigo_amber"),
    MIDNIGHT_TEAL("midnight_teal"),
    CEDAR_GOLD("cedar_gold"),
    PLUM_CORAL("plum_coral"),
    SLATE_JADE("slate_jade"),
    COBALT_SAND("cobalt_sand"),
    ESPRESSO_OCHRE("espresso_ochre"),
    FOREST_PEARL("forest_pearl");

    companion object {
        fun fromCode(code: String?): CoverPaletteKey =
            entries.firstOrNull { it.code == code } ?: COBALT_SAND
    }
}

@Serializable
enum class EntitlementStatus {
    ACTIVE, EXPIRED, CANCELLED, NONE
}

@Serializable
enum class SortOption {
    POPULAR, RATING, NEWEST, DURATION_ASC, DURATION_DESC, TITLE
}

@Serializable
enum class DurationBucket {
    ALL, SHORT, MEDIUM, LONG
}

@Serializable
data class LocalizedText(val fa: String, val en: String) {
    fun get(lang: LanguageCode): String = if (lang == LanguageCode.FA) fa else en
}

data class Person(
    val id: String,
    val name: LocalizedText,
    val bio: LocalizedText,
    val roles: List<SpeakerRole>,
    val avatarPalette: CoverPaletteKey,
    val initials: LocalizedText,
    val featuredBookIds: List<String>,
    val featuredSeriesIds: List<String>,
    val accentColor: Color,
)

data class Publisher(
    val id: String,
    val name: LocalizedText,
    val city: LocalizedText,
    val foundedYear: Int,
)

data class Book(
    val id: String,
    val title: LocalizedText,
    val subtitle: LocalizedText,
    val shortIntro: LocalizedText,
    val description: LocalizedText,
    val authorId: String,
    val translatorId: String? = null,
    val narratorId: String? = null,
    val publisherId: String,
    val originalLanguage: LanguageCode,
    val genre: String,
    val genreLabel: LocalizedText,
    val coverMotif: CoverMotif,
    val coverPalette: CoverPaletteKey,
    val pageCount: Int,
    val audioDurationSec: Int,
    val chapterCount: Int,
    val publishYear: Int,
    val accessTier: AccessTier,
    val audioSeriesId: String? = null,
    val rating: Double,
    val reviewCount: Int,
    val isEditorPick: Boolean = false,
    val isPopular: Boolean = false,
    val popularityRank: Int? = null,
)

data class AudioSeries(
    val id: String,
    val bookId: String,
    val title: LocalizedText,
    val description: LocalizedText,
    val hostId: String,
    val guestIds: List<String>,
    val narratorId: String,
    val coverMotif: CoverMotif,
    val coverPalette: CoverPaletteKey,
    val episodeCount: Int,
    val totalDurationSec: Int,
    val accessTier: AccessTier,
    val followerCount: Int,
    val latestEpisodeAt: String,
)

data class Episode(
    val id: String,
    val seriesId: String,
    val number: Int,
    val title: LocalizedText,
    val description: LocalizedText,
    val durationSec: Int,
    val accessTier: AccessTier,
    val speakerIds: List<String>,
    val chapterCount: Int,
    val publishedAt: String,
    val hasTranscript: Boolean = true,
)

data class Chapter(
    val id: String,
    val parentId: String,
    val index: Int,
    val title: LocalizedText,
    val startSec: Int,
    val endSec: Int,
    val accessTier: AccessTier,
)

data class TranscriptSegment(
    val id: String,
    val episodeId: String,
    val speakerId: String,
    val startSec: Int,
    val endSec: Int,
    val text: LocalizedText,
)

@Serializable
data class Bookmark(
    val id: String,
    val contentId: String,
    val contentType: String, // "book" | "episode"
    val positionSecOrPage: Int,
    val label: LocalizedText,
    val createdAt: String,
)

@Serializable
data class Note(
    val id: String,
    val contentId: String,
    val contentType: String, // "book" | "episode"
    val positionSecOrPage: Int,
    val excerpt: String,
    val body: String,
    val createdAt: String,
)

@Serializable
data class Progress(
    val id: String,
    val contentId: String,
    val contentType: String, // "book" | "episode"
    val positionSecOrPage: Int,
    val totalSecOrPages: Int,
    val percentComplete: Int,
    val lastAccessedAt: String,
)

@Serializable
data class Shelf(
    val id: String,
    val name: LocalizedText,
    val description: LocalizedText,
    val bookIds: List<String>,
    val isSystem: Boolean = false,
)

data class Collection(
    val id: String,
    val title: LocalizedText,
    val subtitle: LocalizedText,
    val curatorName: LocalizedText,
    val bookIds: List<String>,
    val coverPalette: CoverPaletteKey,
    val coverMotif: CoverMotif,
)

@Serializable
data class Review(
    val id: String,
    val bookId: String,
    val userName: LocalizedText,
    val rating: Int,
    val body: LocalizedText,
    val helpfulCount: Int,
    val createdAt: String,
)

@Serializable
data class Entitlement(
    val id: String,
    val planCode: String = "free",
    val status: EntitlementStatus = EntitlementStatus.NONE,
    val expiresAt: String? = null,
    val isDemo: Boolean = true,
)

@Serializable
data class AppPreferences(
    val language: LanguageCode = LanguageCode.FA,
    val theme: ThemeMode = ThemeMode.DARK,
    val reducedMotion: Boolean = false,
    val fontScale: Float = 1f,
    val simulatedOffline: Boolean = false,
    val simulatedError: Boolean = false,
)

data class GenreSummary(
    val key: String,
    val label: LocalizedText,
    val count: Int,
)

data class TranscriptSearchHit(
    val segment: TranscriptSegment,
    val episode: Episode,
    val series: AudioSeries,
    val speaker: Person?,
)

data class SearchResults(
    val books: List<Book> = emptyList(),
    val episodes: List<Episode> = emptyList(),
    val people: List<Person> = emptyList(),
    val transcripts: List<TranscriptSearchHit> = emptyList(),
)

data class ReaderSummary(
    val id: String,
    val displayName: String,
    val username: String,
    val email: String,
    val bio: String,
    val photoUrl: String,
    val avatarPalette: CoverPaletteKey,
    val preferredLanguage: LanguageCode,
    val dailyGoalMinutes: Int,
    val streakDays: Int,
    val minutesListenedTotal: Int,
    val booksFinishedCount: Int,
    val isGuest: Boolean,
)

enum class SleepTimerOption(val labelFa: String, val labelEn: String, val minutes: Int?) {
    OFF("خاموش", "Off", null),
    MIN_5("۵ دقیقه", "5 min", 5),
    MIN_15("۱۵ دقیقه", "15 min", 15),
    MIN_30("۳۰ دقیقه", "30 min", 30),
    END_CHAPTER("پایان فصل", "End of chapter", -1),
}
