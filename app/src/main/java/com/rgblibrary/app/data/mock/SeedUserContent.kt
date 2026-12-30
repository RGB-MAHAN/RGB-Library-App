package com.rgblibrary.app.data.mock

import com.rgblibrary.app.domain.model.*

object SeedUserContent {
    val defaultGuestUser = ReaderSummary(
        id = "usr-001",
        displayName = "کاربر مهمان",
        username = "guest_reader",
        email = "guest@rgblibrary.local",
        bio = "",
        photoUrl = "",
        avatarPalette = CoverPaletteKey.INDIGO_AMBER,
        preferredLanguage = LanguageCode.FA,
        dailyGoalMinutes = 20,
        streakDays = 4,
        minutesListenedTotal = 180,
        booksFinishedCount = 2,
        isGuest = true,
    )

    val defaultShelves: List<Shelf> = listOf(
        Shelf("shf-001", LocalizedText("در حال مطالعه", "Currently Reading"),
            LocalizedText("کتاب‌هایی که این هفته روی میز شما هستند", "Editions currently open on your desk"),
            listOf("book-001", "book-003", "book-006"), isSystem = true),
        Shelf("shf-002", LocalizedText("شنیدن شبانه", "Evening Listening"),
            LocalizedText("گزیدهٔ کتاب‌های صوتی آرام", "Calm audio selections for night hours"),
            listOf("book-002", "book-004", "book-014"), isSystem = false),
        Shelf("shf-003", LocalizedText("معماری و طراحی", "Design & Space"),
            LocalizedText("منابع محبوب در حوزهٔ نور، صدا و حروف‌چینی", "Saved titles on light, acoustics, and type"),
            listOf("book-001", "book-006", "book-012", "book-013"), isSystem = false),
        Shelf("shf-004", LocalizedText("آرشیو", "Archive"),
            LocalizedText("آثار تمام‌شده یا کنار گذاشته‌شده", "Completed or tucked-away editions"),
            listOf("book-009", "book-019"), isSystem = true),
    )

    val defaultReviews: List<Review> = listOf(
        Review("rev-001", "book-001", LocalizedText("هستی تهرانی", "Hasti Tehrani"), 5,
            LocalizedText("فصل نور و آکوستیک بی‌نظیر است؛ حس قدم زدن در یک کتابخانهٔ آرام را دارد.", "The chapter on light and acoustics feels like walking through a serene reading hall."), 21, "2026-12-20T12:00:00Z"),
        Review("rev-002", "book-001", LocalizedText("رها تهرانی", "Raha Tehrani"), 5,
            LocalizedText("ترکیب متن و گفت‌وگوی گویندگان تجربهٔ خواندن را بسیار زنده کرده است.", "Pairing the essays with speaker dialogue makes the reading feel wonderfully alive."), 14, "2026-12-21T15:00:00Z"),
        Review("rev-003", "book-002", LocalizedText("سهراب تهرانی", "Sohrab Tehrani"), 5,
            LocalizedText("فضاسازی تاریخی کتاب شنیدنی و دقیق است.", "Rich historical atmosphere with crisp pacing throughout."), 12, "2026-12-19T09:00:00Z"),
        Review("rev-004", "book-003", LocalizedText("دانیال تهرانی", "Danial Tehrani"), 4,
            LocalizedText("نگاه تازه و انسانی به یادداشت‌های کنار صفحه.", "A thoughtful, warm perspective on penciled margins."), 9, "2026-12-18T11:00:00Z"),
        Review("rev-005", "book-004", LocalizedText("رضا تهرانی", "Reza Tehrani"), 5,
            LocalizedText("پیچیده‌ترین مفاهیم فیزیک زمان با زبانی ساده روایت شده‌اند.", "Complex ideas about time told with remarkable clarity."), 18, "2026-12-22T18:00:00Z"),
        Review("rev-006", "book-006", LocalizedText("کیوان تهرانی", "Keyvan Tehrani"), 5,
            LocalizedText("برای هر کسی که به فضا و صدا علاقه دارد خواندنی است.", "Essential reading for anyone drawn to architecture and resonance."), 11, "2026-12-23T20:00:00Z"),
    )

    val defaultProgress: List<Progress> = listOf(
        Progress("prg-001", "book-001", "book", 98, 284, 35, "2026-12-28T09:15:00Z"),
        Progress("prg-002", "book-006", "book", 162, 294, 55, "2026-12-27T21:10:00Z"),
        Progress("prg-003", "ep-01-01", "episode", 285, 720, 40, "2026-12-28T08:40:00Z"),
        Progress("prg-004", "ep-03-01", "episode", 510, 780, 65, "2026-12-26T22:20:00Z"),
    )

    val defaultBookmarks: List<Bookmark> = listOf(
        Bookmark("bmk-001", "ep-01-01", "episode", 255, LocalizedText("تعریف بافت صوتی کتابخانه", "Definition of library acoustics"), "2026-12-28T08:30:00Z"),
        Bookmark("bmk-002", "book-001", "book", 98, LocalizedText("فصل نور گرم", "Warm lighting chapter"), "2026-12-27T20:00:00Z"),
    )

    val defaultNotes: List<Note> = listOf(
        Note("not-001", "ep-01-01", "episode", 405,
            "نور کهربایی روی میز دقیقاً همان مرزی را می‌سازد که خواننده نیاز دارد.",
            "ایدهٔ جالب برای طراحی حالت مطالعهٔ شبانه در اپ.", "2026-12-28T09:00:00Z"),
    )

    val defaultFavorites: List<String> = listOf("book-001", "book-006")
    val defaultEntitlement = Entitlement(id = "ent-guest-001", planCode = "free", status = EntitlementStatus.NONE, isDemo = true)
}
