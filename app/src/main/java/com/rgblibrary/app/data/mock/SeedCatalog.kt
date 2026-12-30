package com.rgblibrary.app.data.mock

import androidx.compose.ui.graphics.Color
import com.rgblibrary.app.domain.model.*

object SeedCatalog {
    val publishers: List<Publisher> = listOf(
        Publisher("pub-001", LocalizedText("نشر موج و مرکّب", "Ink & Wave Press"), LocalizedText("تهران", "Tehran"), 2016),
        Publisher("pub-002", LocalizedText("دفتر شبانه", "Nocturne Folio"), LocalizedText("شیراز", "Shiraz"), 2012),
        Publisher("pub-003", LocalizedText("کتابخانهٔ افق", "Horizon House"), LocalizedText("اصفهان", "Isfahan"), 2009),
        Publisher("pub-004", LocalizedText("نشر کاغذ و صدا", "Paper & Resonance"), LocalizedText("لندن", "London"), 2018),
        Publisher("pub-005", LocalizedText("استودیو رواق", "Arcade Studio Editions"), LocalizedText("برلین", "Berlin"), 2020),
    )

    val people: List<Person> = listOf(
        Person(
            id = "per-001",
            name = LocalizedText("آرش کامروا", "Arash Kamrava"),
            bio = LocalizedText("نویسنده و پژوهشگر تاریخ شهرسازی و فضاهای خواندن شبانه.", "Writer and historian of urbanism and nocturnal reading spaces."),
            roles = listOf(SpeakerRole.AUTHOR, SpeakerRole.HOST),
            avatarPalette = CoverPaletteKey.INDIGO_AMBER,
            initials = LocalizedText("آک", "AK"),
            featuredBookIds = listOf("book-001", "book-007", "book-013"),
            featuredSeriesIds = listOf("ser-001", "ser-004"),
            accentColor = Color(0xFFF2A93B),
        ),
        Person(
            id = "per-002",
            name = LocalizedText("مریم سپهر", "Maryam Sepehr"),
            bio = LocalizedText("گوینده و طراح صدا با بیش از ده سال تجربه در کتاب صوتی و مستند.", "Narrator and sound designer with a decade in audiobooks and radio essays."),
            roles = listOf(SpeakerRole.NARRATOR, SpeakerRole.HOST),
            avatarPalette = CoverPaletteKey.MIDNIGHT_TEAL,
            initials = LocalizedText("مس", "MS"),
            featuredBookIds = listOf("book-002", "book-008", "book-014"),
            featuredSeriesIds = listOf("ser-001", "ser-002", "ser-006"),
            accentColor = Color(0xFF3CC8B4),
        ),
        Person(
            id = "per-003",
            name = LocalizedText("سامان نوری", "Saman Nouri"),
            bio = LocalizedText("مترجم ادبیات تطبیقی و میزبان گفت‌وگوهای فلسفی.", "Translator of comparative literature and host of philosophy dialogues."),
            roles = listOf(SpeakerRole.TRANSLATOR, SpeakerRole.HOST),
            avatarPalette = CoverPaletteKey.PLUM_CORAL,
            initials = LocalizedText("سن", "SN"),
            featuredBookIds = listOf("book-003", "book-009", "book-015"),
            featuredSeriesIds = listOf("ser-003"),
            accentColor = Color(0xFFE8705F),
        ),
        Person(
            id = "per-004",
            name = LocalizedText("نیلوفر راد", "Niloofar Rad"),
            bio = LocalizedText("فیزیکدان و نویسندهٔ آثار علمی برای مخاطب عمومی.", "Physicist and author of narrative science books for general readers."),
            roles = listOf(SpeakerRole.AUTHOR, SpeakerRole.GUEST),
            avatarPalette = CoverPaletteKey.COBALT_SAND,
            initials = LocalizedText("نر", "NR"),
            featuredBookIds = listOf("book-004", "book-010", "book-016"),
            featuredSeriesIds = listOf("ser-004"),
            accentColor = Color(0xFF6EA8FE),
        ),
        Person(
            id = "per-005",
            name = LocalizedText("بهرام فرهادی", "Bahram Farhadi"),
            bio = LocalizedText("پژوهشگر علوم شناختی و راوی مجموعهٔ حافظه و توجه.", "Cognitive science researcher and narrator of the Memory & Attention series."),
            roles = listOf(SpeakerRole.AUTHOR, SpeakerRole.NARRATOR),
            avatarPalette = CoverPaletteKey.CEDAR_GOLD,
            initials = LocalizedText("بف", "BF"),
            featuredBookIds = listOf("book-005", "book-011", "book-017"),
            featuredSeriesIds = listOf("ser-005"),
            accentColor = Color(0xFFD99B52),
        ),
        Person(
            id = "per-006",
            name = LocalizedText("ترانه مینوی", "Taraneh Minoui"),
            bio = LocalizedText("معمار و مقاله‌نویس در حوزهٔ آکوستیک و نور در کتابخانه‌ها.", "Architect and essayist studying acoustics and light in public libraries."),
            roles = listOf(SpeakerRole.AUTHOR, SpeakerRole.GUEST),
            avatarPalette = CoverPaletteKey.FOREST_PEARL,
            initials = LocalizedText("تم", "TM"),
            featuredBookIds = listOf("book-006", "book-012", "book-018"),
            featuredSeriesIds = listOf("ser-001", "ser-006"),
            accentColor = Color(0xFF76D1A6),
        ),
        Person(
            id = "per-007",
            name = LocalizedText("کسرا شمس", "Kasra Shams"),
            bio = LocalizedText("مترجم متون کلاسیک و گویندهٔ مهمان در استودیو RGB Library.", "Translator of classic texts and guest speaker at RGB Library Studio."),
            roles = listOf(SpeakerRole.TRANSLATOR, SpeakerRole.GUEST),
            avatarPalette = CoverPaletteKey.ESPRESSO_OCHRE,
            initials = LocalizedText("کش", "KS"),
            featuredBookIds = listOf("book-019", "book-021"),
            featuredSeriesIds = listOf("ser-002", "ser-004"),
            accentColor = Color(0xFFC59DF5),
        ),
        Person(
            id = "per-008",
            name = LocalizedText("سارا الوندی", "Sara Alvandi"),
            bio = LocalizedText("رمان‌نویس معاصر و خالق سه‌گانهٔ «ایستگاه‌های خاموش».", "Contemporary novelist and creator of the Quiet Stations trilogy."),
            roles = listOf(SpeakerRole.AUTHOR, SpeakerRole.GUEST),
            avatarPalette = CoverPaletteKey.SLATE_JADE,
            initials = LocalizedText("سا", "SA"),
            featuredBookIds = listOf("book-020", "book-022"),
            featuredSeriesIds = listOf("ser-003", "ser-006"),
            accentColor = Color(0xFFF39CB1),
        ),
        Person(
            id = "per-009",
            name = LocalizedText("پارسا داوری", "Parsa Davari"),
            bio = LocalizedText("تدوین‌گر صدا و گویندهٔ داستان‌های کوتاه فارسی و انگلیسی.", "Audio editor and narrator of bilingual short fiction."),
            roles = listOf(SpeakerRole.NARRATOR, SpeakerRole.HOST),
            avatarPalette = CoverPaletteKey.INDIGO_AMBER,
            initials = LocalizedText("پد", "PD"),
            featuredBookIds = listOf("book-023"),
            featuredSeriesIds = listOf("ser-005"),
            accentColor = Color(0xFF58C4DD),
        ),
        Person(
            id = "per-010",
            name = LocalizedText("لادن بهار", "Ladan Bahar"),
            bio = LocalizedText("پژوهشگر تاریخ چاپ، خط و صفحه‌آرایی مدرن.", "Historian of typography, bookbinding, and modern page layout."),
            roles = listOf(SpeakerRole.AUTHOR, SpeakerRole.NARRATOR),
            avatarPalette = CoverPaletteKey.PLUM_CORAL,
            initials = LocalizedText("لب", "LB"),
            featuredBookIds = listOf("book-024"),
            featuredSeriesIds = listOf("ser-001", "ser-006"),
            accentColor = Color(0xFFF0C76B),
        ),
    )

    private fun book(
        idx: Int,
        tFa: String, tEn: String,
        sFa: String, sEn: String,
        iFa: String, iEn: String,
        genre: String, gFa: String, gEn: String,
        authorId: String,
        pubId: String,
        orig: LanguageCode,
        motif: CoverMotif,
        palette: CoverPaletteKey,
        pages: Int, audioSec: Int, chapters: Int, year: Int,
        tier: AccessTier,
        rating: Double, reviews: Int,
        translatorId: String? = null,
        narratorId: String? = null,
        seriesId: String? = null,
        editorPick: Boolean = false,
        popularRank: Int? = null,
    ) = Book(
        id = "book-%03d".format(idx),
        title = LocalizedText(tFa, tEn),
        subtitle = LocalizedText(sFa, sEn),
        shortIntro = LocalizedText(iFa, iEn),
        description = LocalizedText(
            "$iFa این نسخه در RGB Library برای مطالعهٔ آرام، کشف هوشمند و همراهی با گفت‌وگوهای صوتی آماده شده است.",
            "$iEn Prepared inside RGB Library for calm reading, smart discovery, and companion dialogue sessions.",
        ),
        authorId = authorId,
        translatorId = translatorId,
        narratorId = narratorId,
        publisherId = pubId,
        originalLanguage = orig,
        genre = genre,
        genreLabel = LocalizedText(gFa, gEn),
        coverMotif = motif,
        coverPalette = palette,
        pageCount = pages,
        audioDurationSec = audioSec,
        chapterCount = chapters,
        publishYear = year,
        accessTier = tier,
        audioSeriesId = seriesId,
        rating = rating,
        reviewCount = reviews,
        isEditorPick = editorPick,
        isPopular = popularRank != null,
        popularityRank = popularRank,
    )

    val books: List<Book> = listOf(
        book(1, "معماری سکوت در شهرهای شب", "Architecture of Silence in Night Cities",
            "جستارهایی دربارهٔ کتابخانه‌ها، نور گرم و گوش‌دادن", "Essays on libraries, warm light, and deep listening",
            "سفری آرام میان فضاهایی که برای تمرکز، خواندن و گفت‌وگوی بی‌شتاب ساخته شده‌اند.", "A quiet journey through rooms built for attention, slow reading, and unhurried conversation.",
            "architecture", "معماری و طراحی", "Architecture", "per-001", "pub-001", LanguageCode.FA,
            CoverMotif.WAVES, CoverPaletteKey.INDIGO_AMBER, 284, 23400, 12, 2026, AccessTier.FREE_INTRO, 4.9, 148,
            narratorId = "per-002", seriesId = "ser-001", editorPick = true, popularRank = 1),
        book(2, "نقشهٔ امواج گمشده", "Atlas of Lost Waves",
            "سرگذشت صداهای شهری در یک قرن گذشته", "A century of disappearing acoustic landscapes",
            "چگونه صدای رادیو، ساعت‌های دیواری و چاپخانه‌ها حافظهٔ جمعی ما را شکل دادند.", "How radio dials, hallway clocks, and letterpress rooms shaped our shared memory.",
            "history", "تاریخ", "History", "per-002", "pub-002", LanguageCode.FA,
            CoverMotif.MERIDIAN, CoverPaletteKey.MIDNIGHT_TEAL, 312, 26820, 14, 2025, AccessTier.SUBSCRIPTION_FULL, 4.8, 94,
            narratorId = "per-002", seriesId = "ser-002", editorPick = true, popularRank = 2),
        book(3, "فلسفهٔ حاشیه‌نویسی", "Philosophy of Marginalia",
            "گفت‌وگو با کتاب‌هایی که پیش از ما خوانده شده‌اند", "Conversing with books annotated before our time",
            "بررسی زیبایی و معنای یادداشت‌های کوتاه، خط‌کشیدن‌ها و نشانک‌های میان صفحات.", "Why penciled notes, folded corners, and quiet margin marks outlive polished essays.",
            "philosophy", "فلسفه", "Philosophy", "per-003", "pub-003", LanguageCode.EN,
            CoverMotif.FOLIOS, CoverPaletteKey.PLUM_CORAL, 228, 18900, 9, 2026, AccessTier.FREE_CHAPTER, 4.7, 83,
            translatorId = "per-007", narratorId = "per-003", seriesId = "ser-003", popularRank = 3),
        book(4, "ساعت‌شمار ستاره‌ها", "Starlight Chronometer",
            "زمان در مقیاس کیهانی و ضرباهنگ روزمره", "Time from cosmic clocks to everyday pulse",
            "روایتی روشن و شاعرانه از فیزیک زمان، رصدخانه‌های کهن و ساعت‌های اتمی.", "A luminous account of timekeeping from brass astrolabes to optical atomic clocks.",
            "science", "علم و دانش", "Science", "per-004", "pub-004", LanguageCode.EN,
            CoverMotif.ASTROLABE, CoverPaletteKey.COBALT_SAND, 360, 31200, 16, 2025, AccessTier.PREMIUM_CHAPTER, 4.9, 121,
            narratorId = "per-007", seriesId = "ser-004", editorPick = true, popularRank = 4),
        book(5, "هنر توجه طولانی", "The Craft of Deep Attention",
            "تمرین‌های عملی برای بازگشت به مطالعهٔ پیوسته", "Practical habits for restoring sustained focus",
            "یافته‌های تازهٔ علوم شناختی دربارهٔ حافظهٔ کاری، خواندن عمیق و گوش‌دادن فعال.", "Fresh cognitive insights on working memory, slow comprehension, and active listening.",
            "psychology", "روان‌شناسی", "Psychology", "per-005", "pub-005", LanguageCode.FA,
            CoverMotif.HORIZON, CoverPaletteKey.CEDAR_GOLD, 256, 21060, 10, 2026, AccessTier.SAMPLE, 4.6, 76,
            narratorId = "per-009", seriesId = "ser-005", popularRank = 5),
        book(6, "رواق‌های نور و آجر", "Arcades of Light and Brick",
            "بوطیقای آکوستیک و سایه در معماری معاصر", "Acoustic poetics and daylight in contemporary halls",
            "تحلیل شش کتابخانه و تالار گفت‌وگو که صدا را مثل مصالح ساختمانی به‌کار می‌گیرند.", "Case studies of six public reading halls treating resonance as a structural material.",
            "architecture", "معماری و طراحی", "Architecture", "per-006", "pub-001", LanguageCode.FA,
            CoverMotif.ARCHES, CoverPaletteKey.FOREST_PEARL, 294, 24300, 11, 2024, AccessTier.FREE_INTRO, 4.8, 62,
            narratorId = "per-010", seriesId = "ser-006", editorPick = true),
        book(7, "شب‌نامه‌های میدان قدیمی", "Night Letters from the Old Square",
            "رمان کوتاه دربارهٔ نامه‌رسانان و کتاب‌فروشان", "A novella of couriers and nocturnal booksellers",
            "داستان هفت نامهٔ گم‌شده که میان یک کتاب‌فروشی زیرزمینی و ایستگاه قطار دست‌به‌دست می‌شوند.", "Seven misplaced letters travelling between a cellar bookshop and the midnight rail desk.",
            "literature", "ادبیات و داستان", "Literature", "per-001", "pub-002", LanguageCode.FA,
            CoverMotif.PLEATS, CoverPaletteKey.ESPRESSO_OCHRE, 184, 13800, 8, 2025, AccessTier.FREE_CHAPTER, 4.5, 55,
            narratorId = "per-002"),
        book(8, "حافظهٔ آب‌های شمال", "Memory of Northern Waters",
            "سفرنامهٔ صوتی و تصویری از شهرهای ساحلی", "Coastal dispatches in essays and field notes",
            "ثبت داستان‌هایی دربارهٔ فانوس‌های دریایی، اسکله‌های متروک و لهجه‌های محلی.", "Recorded observations from lighthouses, wooden piers, and coastal storytelling clubs.",
            "history", "تاریخ", "History", "per-002", "pub-003", LanguageCode.FA,
            CoverMotif.WAVES, CoverPaletteKey.SLATE_JADE, 240, 19200, 10, 2024, AccessTier.SUBSCRIPTION_FULL, 4.4, 41),
        book(9, "اخلاق گفت‌وگو در عصر شتاب", "Ethics of Dialogue in Fast Times",
            "پرسش‌هایی دربارهٔ شنیدن و نقد منصفانه", "Questions on charitable listening and calm debate",
            "چارچوبی ساده برای ساختن گفت‌وگوهایی که به‌جای برنده شدن، فهم مشترک می‌سازند.", "A calm framework for building conversations aimed at clarity rather than triumph.",
            "philosophy", "فلسفه", "Philosophy", "per-003", "pub-004", LanguageCode.EN,
            CoverMotif.CONSTELLATION, CoverPaletteKey.INDIGO_AMBER, 210, 16500, 9, 2026, AccessTier.FREE_INTRO, 4.7, 69),
        book(10, "موسیقی اعداد اول", "Music of Prime Numbers",
            "الگوهای پنهان در ریاضیات و سازهای زهی", "Hidden symmetries linking number theory and strings",
            "چگونه نسبت‌های ساده و اعداد اول از هندسه تا هارمونی مدرن را هدایت کرده‌اند.", "Tracing simple ratios and primes from classical geometry to modern acoustics.",
            "science", "علم و دانش", "Science", "per-004", "pub-005", LanguageCode.EN,
            CoverMotif.ASTROLABE, CoverPaletteKey.MIDNIGHT_TEAL, 332, 27900, 15, 2024, AccessTier.PREMIUM_CHAPTER, 4.8, 88),
        book(11, "عادت‌های آرامِ ذهن خلاق", "Quiet Habits of Creative Minds",
            "دفترچهٔ روزانه برای کار عمیق و بی‌وقفه", "Daily rhythms for deliberate creative work",
            "الگوهای مشترک میان نویسندگان، طراحان و آهنگسازان در مدیریت انرژی فکری.", "Shared daily practices among writers, designers, and composers protecting deep energy.",
            "psychology", "روان‌شناسی", "Psychology", "per-005", "pub-001", LanguageCode.FA,
            CoverMotif.FOLIOS, CoverPaletteKey.CEDAR_GOLD, 224, 17400, 10, 2025, AccessTier.SAMPLE, 4.5, 59),
        book(12, "دستورزبان تایپ فارسی", "Grammar of Persian Type",
            "سیر حروف‌چینی از سنگ‌نگاره تا نمایشگرهای روشن", "Letterforms from stone relief to crisp displays",
            "نگاهی کاربردی به خوانایی، فاصله‌گذاری و هماهنگی متون دوزبانه در نشر دیجیتال.", "A practical study of legibility, spacing, and bilingual harmony in digital publishing.",
            "architecture", "معماری و طراحی", "Architecture", "per-010", "pub-002", LanguageCode.FA,
            CoverMotif.PLEATS, CoverPaletteKey.PLUM_CORAL, 268, 20100, 11, 2026, AccessTier.FREE_CHAPTER, 4.9, 104),
        book(13, "جغرافیای باد و بادگیر", "Geography of Wind and Towers",
            "فناوری‌های کهن برای خنکی و آسایش", "Ancient passive cooling systems revisited",
            "چگونه معماران فلات مرکزی بدون برق، هوای شب را در قلب خانه نگه می‌داشتند.", "How desert architects captured night air currents for calm indoor microclimates.",
            "architecture", "معماری و طراحی", "Architecture", "per-006", "pub-003", LanguageCode.FA,
            CoverMotif.ARCHES, CoverPaletteKey.COBALT_SAND, 245, 18600, 9, 2023, AccessTier.SUBSCRIPTION_FULL, 4.6, 47),
        book(14, "ایستگاه‌های خاموش", "Quiet Stations",
            "مجموعهٔ هفت داستان کوتاه دربارهٔ انتظار", "Seven short stories about intervals and waiting",
            "لحظه‌های کوچکی که پیش از یک تصمیم مهم، مسیر زندگی شخصیت‌ها را عوض می‌کنند.", "Small turning points suspended right before characters make life-altering choices.",
            "literature", "ادبیات و داستان", "Literature", "per-008", "pub-004", LanguageCode.FA,
            CoverMotif.HORIZON, CoverPaletteKey.SLATE_JADE, 196, 14700, 7, 2025, AccessTier.FREE_INTRO, 4.8, 91,
            narratorId = "per-009"),
        book(15, "منطق خیال و استعاره", "Logic of Metaphor",
            "چگونه زبان تصویری جهان را قابل‌فهم می‌کند", "How figurative language structures understanding",
            "مروری خواندنی بر نقش استعاره در علم، شعر و طراحی رابط کاربری.", "A crisp tour through metaphor in scientific discovery, poetry, and interface design.",
            "philosophy", "فلسفه", "Philosophy", "per-003", "pub-005", LanguageCode.EN,
            CoverMotif.CONSTELLATION, CoverPaletteKey.FOREST_PEARL, 278, 21900, 12, 2024, AccessTier.PREMIUM_CHAPTER, 4.4, 33),
        book(16, "اقلیم‌های پنهان خاک", "Hidden Climates of Soil",
            "شبکه‌های زیرزمینی که جنگل را زنده نگه می‌دارند", "Underground networks sustaining living forests",
            "گزارش علمی از زندگی میکروسکوپی زیر پا و چرخه‌های کربن در خاک‌های کهن.", "Field reporting from the microscopic ecosystems and carbon cycles beneath old growth.",
            "science", "علم و دانش", "Science", "per-004", "pub-001", LanguageCode.EN,
            CoverMotif.MERIDIAN, CoverPaletteKey.ESPRESSO_OCHRE, 304, 25200, 13, 2025, AccessTier.SUBSCRIPTION_FULL, 4.7, 52),
        book(17, "نقشهٔ خواب‌های بی‌صدا", "Map of Silent Dreams",
            "مقدمه‌ای روشن بر علم خواب و ریتم شبانه‌روزی", "A lucid guide to sleep science and circadian rhythm",
            "پیوند میان نور عصرگاهی، صدای آرام و کیفیت بازسازی حافظه در طول شب.", "Connecting twilight exposure, calm soundscapes, and overnight memory consolidation.",
            "psychology", "روان‌شناسی", "Psychology", "per-005", "pub-002", LanguageCode.FA,
            CoverMotif.WAVES, CoverPaletteKey.INDIGO_AMBER, 264, 19800, 10, 2026, AccessTier.FREE_CHAPTER, 4.6, 64),
        book(18, "کارگاه کاغذسازی سنتی", "The Traditional Paper Workshop",
            "از الیاف کتان تا جلد چرمی دست‌دوز", "From linen fibers to hand-stitched bindings",
            "روایتی مستند از آخرین استادکاران کاغذسازی و فنون ماندگار صحافی.", "Documentary portraits of master papermakers keeping tactile bookcraft alive.",
            "history", "تاریخ", "History", "per-010", "pub-003", LanguageCode.FA,
            CoverMotif.FOLIOS, CoverPaletteKey.CEDAR_GOLD, 216, 16200, 8, 2023, AccessTier.SAMPLE, 4.3, 28),
        book(19, "ترجمهٔ سکوت در شعر معاصر", "Translating Silence in Modern Verse",
            "مسئلهٔ ریتم و لحن در برگردان آثار دوزبانه", "Cadence and register in bilingual poetry translation",
            "تجربه‌های عملی از برگرداندن موسیقی درونی شعر بدون از دست دادن سادگی.", "Practical reflections on preserving inner musicality without sacrificing clarity.",
            "literature", "ادبیات و داستان", "Literature", "per-007", "pub-004", LanguageCode.EN,
            CoverMotif.PLEATS, CoverPaletteKey.MIDNIGHT_TEAL, 192, 14400, 8, 2025, AccessTier.FREE_INTRO, 4.7, 44,
            translatorId = "per-003"),
        book(20, "درختان نارنج حیاط جنوبی", "Bitter Oranges of the South Courtyard",
            "رمان خانوادگی با پس‌زمینهٔ موسیقی رادیو", "A family novel scored by afternoon radio broadcasts",
            "سه نسل از یک خانواده که خاطراتشان با برنامه‌های زندهٔ عصرگاهی گره خورده است.", "Three generations whose memories revolve around live afternoon radio programs.",
            "literature", "ادبیات و داستان", "Literature", "per-008", "pub-005", LanguageCode.FA,
            CoverMotif.ARCHES, CoverPaletteKey.PLUM_CORAL, 348, 28800, 16, 2026, AccessTier.SUBSCRIPTION_FULL, 4.8, 112),
        book(21, "تاریخ کوتاه رصدخانه‌ها", "Brief History of Observatories",
            "از گنبدهای آجری تا تلسکوپ‌های فضایی", "From brick domes to orbiting telescopes",
            "داستان همکاری منجمان در سراسر تاریخ برای ترسیم نقشهٔ آسمان شب.", "Centuries of astronomers collaborating across borders to chart the night sky.",
            "history", "تاریخ", "History", "per-007", "pub-001", LanguageCode.EN,
            CoverMotif.ASTROLABE, CoverPaletteKey.COBALT_SAND, 290, 23100, 12, 2024, AccessTier.PREMIUM_CHAPTER, 4.5, 19),
        book(22, "راهنمای نوشتن دفترهای روزانه", "Field Guide to Daily Notebooks",
            "چگونه ایده‌های پراکنده را به اثر ماندگار تبدیل کنیم", "Turning scattered notes into enduring drafts",
            "روش‌های ساده برای ثبت مشاهده‌ها، برش‌های صوتی و خلاصهٔ کتاب‌های خوانده‌شده.", "Simple systems for capturing observations, audio clips, and book distillations.",
            "psychology", "روان‌شناسی", "Psychology", "per-008", "pub-002", LanguageCode.FA,
            CoverMotif.HORIZON, CoverPaletteKey.FOREST_PEARL, 176, 12600, 7, 2026, AccessTier.FREE_CHAPTER, 4.6, 24),
        book(23, "صداشناسی فضاهای کوچک", "Acoustics for Small Rooms",
            "اصول ضبط شفاف برای استودیوهای خانگی", "Clean recording fundamentals for home studios",
            "توضیح بی‌تکلف دربارهٔ انعکاس، نویز محیط و چیدمان میکروفون برای پادکست.", "Plain-language guidance on reflections, noise floors, and microphone placement.",
            "science", "علم و دانش", "Science", "per-009", "pub-003", LanguageCode.FA,
            CoverMotif.WAVES, CoverPaletteKey.SLATE_JADE, 204, 15900, 9, 2026, AccessTier.FREE_INTRO, 4.4, 12),
        book(24, "کتاب‌خانهٔ بی‌پایان", "The Unfinished Library",
            "مجموعهٔ جستارهایی دربارهٔ آیندهٔ کتاب‌های دیجیتال", "Essays on the quiet future of digital reading",
            "بازاندیشی در پیوند میان کتاب چاپی، صوت تعاملی و مالکیت خواننده بر آرشیو شخصی.", "Rethinking the bridge between printed books, interactive audio, and personal archives.",
            "philosophy", "فلسفه", "Philosophy", "per-010", "pub-004", LanguageCode.FA,
            CoverMotif.CONSTELLATION, CoverPaletteKey.ESPRESSO_OCHRE, 252, 20400, 11, 2026, AccessTier.SAMPLE, 4.7, 37),
    )

    val series: List<AudioSeries> = listOf(
        AudioSeries("ser-001", "book-001", LocalizedText("گفت‌وگوهای شبانهٔ شهر", "Nocturnal City Dialogues"),
            LocalizedText("بررسی آکوستیک کتابخانه‌ها و طراحی فضاهای آرام برای شنیدن و خواندن.", "Exploring library acoustics and architectural calm for listening and reading."),
            "per-001", listOf("per-006", "per-010"), "per-002", CoverMotif.WAVES, CoverPaletteKey.INDIGO_AMBER, 5, 5400, AccessTier.FREE_INTRO, 1840, "2026-12-27T18:00:00Z"),
        AudioSeries("ser-002", "book-002", LocalizedText("اطلس صداهای فراموش‌شده", "Atlas of Forgotten Sounds"),
            LocalizedText("روایت‌هایی از رادیوهای قدیمی، چاپخانه‌ها و ایستگاه‌های شلوغ قرن گذشته.", "Audio essays on vintage radios, letterpress shops, and historic transit halls."),
            "per-002", listOf("per-007"), "per-002", CoverMotif.MERIDIAN, CoverPaletteKey.MIDNIGHT_TEAL, 5, 6120, AccessTier.SUBSCRIPTION_FULL, 1290, "2026-12-24T15:00:00Z"),
        AudioSeries("ser-003", "book-003", LocalizedText("حاشیه‌های خوانده‌شده", "Annotated Margins"),
            LocalizedText("جلسات خوانش جمعی و گفت‌وگو دربارهٔ یادداشت‌های کنار صفحه.", "Close-reading sessions examining notes left along the edges of pages."),
            "per-003", listOf("per-008"), "per-003", CoverMotif.FOLIOS, CoverPaletteKey.PLUM_CORAL, 5, 4980, AccessTier.FREE_CHAPTER, 980, "2026-12-20T19:00:00Z"),
        AudioSeries("ser-004", "book-004", LocalizedText("نبض زمان و کیهان", "Pulse of Time & Cosmos"),
            LocalizedText("توضیح‌های روشن و گفت‌وگو محور دربارهٔ فیزیک زمان و ساعت‌های نجومی.", "Clear dialogue-driven episodes on the physics of time and star clocks."),
            "per-001", listOf("per-004", "per-007"), "per-007", CoverMotif.ASTROLABE, CoverPaletteKey.COBALT_SAND, 5, 6480, AccessTier.PREMIUM_CHAPTER, 1510, "2026-12-16T17:30:00Z"),
        AudioSeries("ser-005", "book-005", LocalizedText("استودیو توجه عمیق", "Deep Attention Studio"),
            LocalizedText("تمرین‌های صوتی و بررسی عادت‌های خواندن پیوسته در دنیای پرصدا.", "Guided discussions on restoring sustained reading in noisy environments."),
            "per-009", listOf("per-005"), "per-005", CoverMotif.HORIZON, CoverPaletteKey.CEDAR_GOLD, 5, 5220, AccessTier.SAMPLE, 1135, "2026-12-11T16:00:00Z"),
        AudioSeries("ser-006", "book-006", LocalizedText("نور، آجر، صدا", "Light, Brick, Sound"),
            LocalizedText("مجموعهٔ معماری دربارهٔ کتابخانه‌هایی که برای گوش و چشم آرامش می‌سازند.", "An architecture series visiting libraries built for optical and acoustic rest."),
            "per-002", listOf("per-006", "per-008", "per-010"), "per-010", CoverMotif.ARCHES, CoverPaletteKey.FOREST_PEARL, 5, 5760, AccessTier.FREE_INTRO, 1420, "2026-12-08T20:00:00Z"),
    )

    private data class EpSpec(val fa: String, val en: String, val tier: AccessTier, val dur: Int)

    private val epMap: Map<String, List<EpSpec>> = mapOf(
        "ser-001" to listOf(
            EpSpec("مقدمه: چرا شهر به اتاق سکوت نیاز دارد", "Intro: Why Cities Need Quiet Rooms", AccessTier.FREE_INTRO, 720),
            EpSpec("نور گرم و تمرکز طولانی", "Warm Light & Sustained Focus", AccessTier.FREE_CHAPTER, 1080),
            EpSpec("آکوستیک سقف‌های بلند", "Acoustics of High Ceilings", AccessTier.SAMPLE, 1140),
            EpSpec("گفت‌وگو با طراحان قفسه‌های چوبی", "Designing Timber Stacks", AccessTier.PREMIUM_CHAPTER, 1260),
            EpSpec("آیندهٔ کتابخانه‌های محلی", "Future of Neighborhood Libraries", AccessTier.SUBSCRIPTION_FULL, 1200),
        ),
        "ser-002" to listOf(
            EpSpec("پیش‌درآمد: ضبط نخستین موج‌ها", "Prelude: Capturing First Waves", AccessTier.FREE_INTRO, 900),
            EpSpec("صدای چاپخانه‌های سربی", "Rhythm of Letterpress Rooms", AccessTier.PREMIUM_CHAPTER, 1320),
            EpSpec("ساعت‌های میدان در نیمه‌شب", "Town Clocks at Midnight", AccessTier.SUBSCRIPTION_FULL, 1260),
            EpSpec("نامه‌های رادیویی شبانگاهی", "Late-Night Radio Dispatches", AccessTier.SUBSCRIPTION_FULL, 1380),
            EpSpec("نگهداری آرشیوهای صوتی", "Preserving Fragile Archives", AccessTier.SUBSCRIPTION_FULL, 1260),
        ),
        "ser-003" to listOf(
            EpSpec("شروع: اولین خط کنار صفحه", "Opening: The First Margin Line", AccessTier.FREE_INTRO, 780),
            EpSpec("حاشیه‌نویسی جمعی در کتاب‌های کهن", "Shared Marginalia in Old Folios", AccessTier.FREE_CHAPTER, 1020),
            EpSpec("نشانک‌های فراموش‌شده", "Forgotten Bookmarks", AccessTier.SAMPLE, 960),
            EpSpec("ترجمهٔ یادداشت‌های نویسنده", "Translating Author Notes", AccessTier.PREMIUM_CHAPTER, 1140),
            EpSpec("چگونه برای خودمان حاشیه بنویسیم", "Annotating for Our Future Selves", AccessTier.SUBSCRIPTION_FULL, 1080),
        ),
        "ser-004" to listOf(
            EpSpec("معرفی: شمارش ثانیه‌ها در آسمان", "Intro: Counting Seconds in the Sky", AccessTier.FREE_INTRO, 960),
            EpSpec("اسطرلاب و مهندسی زاویه", "Astrolabes and Angle Craft", AccessTier.FREE_CHAPTER, 1260),
            EpSpec("نوسان پاندول تا کریستال", "From Pendulum to Quartz", AccessTier.PREMIUM_CHAPTER, 1380),
            EpSpec("ساعت‌های اتمی مدرن", "Modern Atomic Clocks", AccessTier.SUBSCRIPTION_FULL, 1440),
            EpSpec("زمان روانی و خاطره", "Felt Time and Memory", AccessTier.SUBSCRIPTION_FULL, 1440),
        ),
        "ser-005" to listOf(
            EpSpec("مقدمه: هزینهٔ قطع شدن تمرکز", "Intro: The Cost of Switching", AccessTier.FREE_INTRO, 840),
            EpSpec("تنفس و آغاز جلسهٔ مطالعه", "Starting a Calm Reading Session", AccessTier.SAMPLE, 1020),
            EpSpec("گوش‌دادن بدون حواس‌پرتی", "Distraction-Free Listening", AccessTier.FREE_CHAPTER, 1080),
            EpSpec("حافظهٔ کاری و یادداشت‌برداری", "Working Memory & Note Loops", AccessTier.PREMIUM_CHAPTER, 1140),
            EpSpec("ساختن ریتم هفتگی", "Building a Weekly Cadence", AccessTier.SUBSCRIPTION_FULL, 1140),
        ),
        "ser-006" to listOf(
            EpSpec("درآمد: مصالح صدا", "Opening: Materials of Sound", AccessTier.FREE_INTRO, 900),
            EpSpec("طاق‌های آجری و پژواک ملایم", "Brick Vaults and Soft Echo", AccessTier.FREE_CHAPTER, 1140),
            EpSpec("حیاط مرکزی و نور غیرمستقیم", "Courtyards and Diffused Light", AccessTier.FREE_CHAPTER, 1200),
            EpSpec("میزهای خواندن و حریم شخصی", "Reading Tables & Personal Space", AccessTier.SAMPLE, 1260),
            EpSpec("طراحی استودیو گفت‌وگو", "Designing a Dialogue Studio", AccessTier.SUBSCRIPTION_FULL, 1260),
        ),
    )

    val episodes: List<Episode> = series.flatMapIndexed { sIdx, ser ->
        epMap[ser.id].orEmpty().mapIndexed { eIdx, spec ->
            val num = eIdx + 1
            Episode(
                id = "ep-%02d-%02d".format(sIdx + 1, num),
                seriesId = ser.id,
                number = num,
                title = LocalizedText(spec.fa, spec.en),
                description = LocalizedText(
                    "قسمت $num از مجموعهٔ «${ser.title.fa}» همراه با گفت‌وگوی تخصصی و زمان‌بندی گوینده‌ها.",
                    "Episode $num of \"${ser.title.en}\" featuring speaker-attributed dialogue waves.",
                ),
                durationSec = spec.dur,
                accessTier = spec.tier,
                speakerIds = (listOf(ser.hostId) + ser.guestIds).take(3),
                chapterCount = 4,
                publishedAt = "2026-12-%02dT17:00:00Z".format((26 - eIdx * 3).coerceAtLeast(1)),
                hasTranscript = true,
            )
        }
    }

    val transcripts: List<TranscriptSegment> = listOf(
        TranscriptSegment("tr-001", "ep-01-01", "per-001", 0, 120, LocalizedText(
            "وقتی وارد یک کتابخانهٔ شبانه می‌شویم، نخستین چیزی که می‌شنویم نه سکوت مطلق، بلکه لایه‌ای ملایم از آرامش مشترک است.",
            "When we step into a nocturnal library, the first thing we hear is not total silence, but a gentle layer of shared calm.",
        )),
        TranscriptSegment("tr-002", "ep-01-01", "per-002", 120, 255, LocalizedText(
            "درست همین بافت صوتی ملایم است که به ذهن اجازه می‌دهد سرعت خودش را کم کند و با جمله‌ها همراه شود.",
            "It is precisely that soft acoustic texture that lets the mind slow down and keep pace with the sentences.",
        )),
        TranscriptSegment("tr-003", "ep-01-01", "per-006", 255, 405, LocalizedText(
            "ما در طراحی اتاق‌های خواندن، چوب، نمد و ارتفاع سقف را طوری کنار هم می‌گذاریم که صدای ورق خوردن کتاب زنده بماند اما آزاردهنده نباشد.",
            "When designing reading rooms, we balance timber, felt, and ceiling height so the sound of turning pages stays warm rather than sharp.",
        )),
        TranscriptSegment("tr-004", "ep-01-01", "per-001", 405, 540, LocalizedText(
            "و نور کهربایی روی میز دقیقاً همان مرزی را می‌سازد که خواننده بین خود و هیاهوی بیرون می‌کشد.",
            "And warm amber light across the desk draws the exact boundary a reader needs from the rush outside.",
        )),
        TranscriptSegment("tr-005", "ep-01-01", "per-010", 540, 720, LocalizedText(
            "موج گوینده‌ها در نسخهٔ صوتی همین فضا را به صفحه می‌آورد؛ می‌بینیم چه کسی صحبت می‌کند و کجا گفت‌وگو اوج می‌گیرد.",
            "The speaker wave brings that same room onto the screen: you see who is speaking and where the dialogue shifts.",
        )),
        TranscriptSegment("tr-006", "ep-02-01", "per-002", 0, 260, LocalizedText(
            "صداهای قدیمی پیش از آنکه از خاطره‌ها محو شوند، در حاشیهٔ شهر و آرشیوهای کوچک دوام می‌آورند.",
            "Older sounds linger along city edges and tiny tape archives long before fading from memory.",
        )),
        TranscriptSegment("tr-007", "ep-02-01", "per-007", 260, 610, LocalizedText(
            "گوش دادن به یک ضبط چهل‌ساله مثل باز کردن نامه‌ای است که با مرکّب دستی نوشته شده باشد.",
            "Listening to a forty-year-old recording feels like unfolding a letter written in fountain ink.",
        )),
        TranscriptSegment("tr-008", "ep-02-01", "per-002", 610, 900, LocalizedText(
            "در این مجموعه سعی می‌کنیم این لایه‌های صوتی را دوباره با توضیح‌های کوتاه بازخوانی کنیم.",
            "Across this series we revisit those layered recordings with concise historical notes.",
        )),
        TranscriptSegment("tr-009", "ep-03-01", "per-003", 0, 240, LocalizedText(
            "یک خط مدادی ساده در حاشیهٔ کتاب، گاهی سال‌ها بعد مهم‌ترین سرنخ برای فهم دوبارهٔ یک فصل است.",
            "A single pencil stroke in the margin can become the clearest compass when you revisit a chapter years later.",
        )),
        TranscriptSegment("tr-010", "ep-04-01", "per-004", 0, 320, LocalizedText(
            "پیش از ساعت‌های دیجیتال، آسمان شب بزرگ‌ترین و دقیق‌ترین ساعت‌شمار تمام شهرها بود.",
            "Before quartz or digital screens, the night sky served as every city's grandest clock.",
        )),
        TranscriptSegment("tr-011", "ep-05-01", "per-005", 0, 290, LocalizedText(
            "تمرکز طولانی یک استعداد ذاتی نیست؛ مثل گوش دادن به موسیقی، مهارتی است که با تمرین آرام برمی‌گردد.",
            "Deep attention is not a fixed gift; like musical listening, it returns quickly with calm practice.",
        )),
        TranscriptSegment("tr-012", "ep-06-01", "per-006", 0, 310, LocalizedText(
            "آجرهای سوراخ‌دار و طاق‌های منحنی صدا را پخش می‌کنند و اتاق را از پژواک تیز نجات می‌دهند.",
            "Perforated brickwork and vaulted ceilings scatter energy gently so a reading hall stays free of harsh echo.",
        )),
    )

    val chapters: List<Chapter> = books.take(8).flatMap { b ->
        (0 until minOf(4, b.chapterCount)).map { idx ->
            Chapter(
                id = "ch-${b.id}-${idx + 1}",
                parentId = b.id,
                index = idx + 1,
                title = LocalizedText(
                    "فصل ${idx + 1}: " + when (idx) {
                        0 -> "آغاز و چشم‌انداز"
                        1 -> "ردپاها و منابع"
                        2 -> "گفت‌وگوی اصلی"
                        else -> "جمع‌بندی و افق تازه"
                    },
                    "Chapter ${idx + 1}: " + when (idx) {
                        0 -> "Opening & Horizon"
                        1 -> "Traces & Sources"
                        2 -> "Core Dialogue"
                        else -> "Closing Reflections"
                    },
                ),
                startSec = idx * 900,
                endSec = (idx + 1) * 900,
                accessTier = if (idx == 0) AccessTier.FREE_CHAPTER else b.accessTier,
            )
        }
    }

    val collections: List<com.rgblibrary.app.domain.model.Collection> = listOf(
        com.rgblibrary.app.domain.model.Collection("col-001", LocalizedText("کتابخانهٔ نیمه‌شب", "Midnight Reading Room"),
            LocalizedText("چهار اثر آرام برای مطالعه و گوش‌دادن در ساعات پایانی شب", "Four quiet editions crafted for late-night reading and listening"),
            LocalizedText("سردبیری RGB Library", "RGB Library Editors"), listOf("book-001", "book-007", "book-014", "book-017"), CoverPaletteKey.INDIGO_AMBER, CoverMotif.WAVES),
        com.rgblibrary.app.domain.model.Collection("col-002", LocalizedText("معماری صدا و نور", "Architecture of Sound & Light"),
            LocalizedText("پیوند فضا، آکوستیک و طراحی کتاب", "Where space, acoustics, and book design intersect"),
            LocalizedText("ترانه مینوی", "Taraneh Minoui"), listOf("book-001", "book-006", "book-012", "book-013"), CoverPaletteKey.FOREST_PEARL, CoverMotif.ARCHES),
        com.rgblibrary.app.domain.model.Collection("col-003", LocalizedText("مجموعهٔ رایگان آغازین", "Open Starter Shelf"),
            LocalizedText("مقدمه‌ها و فصل‌های آزاد برای آشنایی با استودیو", "Free introductions and sample chapters open to every reader"),
            LocalizedText("RGB Library", "RGB Library"), listOf("book-001", "book-003", "book-006", "book-009", "book-014"), CoverPaletteKey.MIDNIGHT_TEAL, CoverMotif.FOLIOS),
        com.rgblibrary.app.domain.model.Collection("col-004", LocalizedText("علم به زبان ساده", "Lucid Science"),
            LocalizedText("از ساعت‌های کیهانی تا شبکه‌های پنهان خاک", "From cosmic chronometers to living underground networks"),
            LocalizedText("نیلوفر راد", "Niloofar Rad"), listOf("book-004", "book-010", "book-016"), CoverPaletteKey.COBALT_SAND, CoverMotif.ASTROLABE),
    )

    val genres: List<GenreSummary> = books
        .groupBy { it.genre }
        .map { (key, list) -> GenreSummary(key, list.first().genreLabel, list.size) }
        .sortedByDescending { it.count }

    val peopleById: Map<String, Person> = people.associateBy { it.id }
    val publishersById: Map<String, Publisher> = publishers.associateBy { it.id }
    val seriesById: Map<String, AudioSeries> = series.associateBy { it.id }
    val episodesById: Map<String, Episode> = episodes.associateBy { it.id }
    val booksById: Map<String, Book> = books.associateBy { it.id }

    val transcriptsBySeries: Map<String, List<TranscriptSegment>> =
        transcripts.groupBy { seg -> episodesById[seg.episodeId]?.seriesId ?: "ser-001" }

    val transcriptsByEpisode: Map<String, List<TranscriptSegment>> =
        transcripts.groupBy { it.episodeId }
}
