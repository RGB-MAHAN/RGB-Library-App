package com.rgblibrary.app.core.i18n

import com.rgblibrary.app.domain.model.AccessTier
import com.rgblibrary.app.domain.model.LanguageCode
import com.rgblibrary.app.domain.model.SpeakerRole
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.math.max
import kotlin.math.roundToInt

private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

fun localizeNumber(value: Any, lang: LanguageCode): String {
    val raw = value.toString()
    if (lang != LanguageCode.FA) return raw
    return buildString(raw.length) {
        for (ch in raw) {
            if (ch in '0'..'9') {
                append(PERSIAN_DIGITS[ch - '0'])
            } else {
                append(ch)
            }
        }
    }
}

fun formatDuration(totalSeconds: Int, lang: LanguageCode): String {
    val safe = max(0, totalSeconds)
    val hours = safe / 3600
    val minutes = (safe % 3600) / 60
    val seconds = safe % 60
    return when {
        hours > 0 -> if (lang == LanguageCode.FA) {
            "${localizeNumber(hours, lang)} ساعت و ${localizeNumber(minutes, lang)} دقیقه"
        } else {
            "${hours}h ${minutes}m"
        }
        minutes > 0 -> if (lang == LanguageCode.FA) {
            "${localizeNumber(minutes, lang)} دقیقه"
        } else {
            "$minutes min"
        }
        else -> if (lang == LanguageCode.FA) {
            "${localizeNumber(seconds, lang)} ثانیه"
        } else {
            "${seconds}s"
        }
    }
}

fun formatClock(totalSeconds: Int, lang: LanguageCode): String {
    val safe = max(0, totalSeconds)
    val mins = safe / 60
    val secs = safe % 60
    val raw = String.format(Locale.US, "%02d:%02d", mins, secs)
    return localizeNumber(raw, lang)
}

fun formatDecimal(value: Double, lang: LanguageCode, digits: Int = 1): String {
    val raw = String.format(Locale.US, "%.${digits}f", value)
    return localizeNumber(raw, lang)
}

fun formatIsoDate(iso: String, lang: LanguageCode): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val clean = iso.substringBefore(".").substringBefore("Z")
        val date = parser.parse(clean) ?: return iso.take(10)
        val locale = if (lang == LanguageCode.FA) Locale("fa", "IR") else Locale.US
        val out = SimpleDateFormat("yyyy/MM/dd", locale).format(date)
        localizeNumber(out, lang)
    } catch (_: Exception) {
        localizeNumber(iso.take(10), lang)
    }
}

fun normalizePersianText(input: String): String {
    return input
        .lowercase(Locale.ROOT)
        .replace('ي', 'ی')
        .replace('ى', 'ی')
        .replace('ئ', 'ی')
        .replace('ك', 'ک')
        .replace('ة', 'ه')
        .replace('ۀ', 'ه')
        .replace('ؤ', 'و')
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('آ', 'ا')
        .replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
        .replace('\u200c', ' ')
        .replace(Regex("\\s+"), " ")
        .trim()
}

fun tierLabel(tier: AccessTier, lang: LanguageCode): String = when (lang) {
    LanguageCode.FA -> when (tier) {
        AccessTier.FREE_INTRO -> "مقدمهٔ رایگان"
        AccessTier.SAMPLE -> "نمونه"
        AccessTier.FREE_CHAPTER -> "فصل رایگان"
        AccessTier.PREMIUM_CHAPTER -> "فصل ویژه"
        AccessTier.SUBSCRIPTION_FULL -> "نسخهٔ کامل اشتراکی"
    }
    LanguageCode.EN -> when (tier) {
        AccessTier.FREE_INTRO -> "Free Intro"
        AccessTier.SAMPLE -> "Sample"
        AccessTier.FREE_CHAPTER -> "Free Chapter"
        AccessTier.PREMIUM_CHAPTER -> "Premium Chapter"
        AccessTier.SUBSCRIPTION_FULL -> "Subscription Full"
    }
}

fun roleLabel(role: SpeakerRole, lang: LanguageCode): String = when (lang) {
    LanguageCode.FA -> when (role) {
        SpeakerRole.HOST -> "میزبان"
        SpeakerRole.GUEST -> "مهمان"
        SpeakerRole.NARRATOR -> "راوی"
        SpeakerRole.AUTHOR -> "نویسنده"
        SpeakerRole.TRANSLATOR -> "مترجم"
    }
    LanguageCode.EN -> when (role) {
        SpeakerRole.HOST -> "Host"
        SpeakerRole.GUEST -> "Guest"
        SpeakerRole.NARRATOR -> "Narrator"
        SpeakerRole.AUTHOR -> "Author"
        SpeakerRole.TRANSLATOR -> "Translator"
    }
}

fun tr(lang: LanguageCode, fa: String, en: String): String =
    if (lang == LanguageCode.FA) fa else en

fun roundedPercent(current: Int, total: Int): Int {
    if (total <= 0) return 0
    return ((current.toFloat() / total.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
}
