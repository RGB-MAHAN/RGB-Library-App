package com.rgblibrary.app.data.supabase

import com.rgblibrary.app.domain.model.AppPreferences
import com.rgblibrary.app.domain.model.CoverPaletteKey
import com.rgblibrary.app.domain.model.LanguageCode
import com.rgblibrary.app.domain.model.ReaderSummary
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

@Serializable
data class UserProfileRecord(
    val id: String,
    val email: String = "",
    @SerialName("display_name") val displayName: String = "",
    val username: String = "",
    val role: String = "reader",
    @SerialName("photo_url") val photoUrl: String = "",
    @SerialName("avatar_palette") val avatarPalette: String = "cobalt_sand",
    val bio: String = "",
    @SerialName("preferred_language") val preferredLanguage: String = "fa",
    @SerialName("daily_goal_minutes") val dailyGoalMinutes: Int = 20,
    @SerialName("favorite_genres") val favoriteGenres: List<String> = emptyList(),
    @SerialName("streak_days") val streakDays: Int = 0,
    @SerialName("minutes_listened_total") val minutesListenedTotal: Int = 0,
    @SerialName("books_finished_count") val booksFinishedCount: Int = 0,
    @SerialName("account_status") val accountStatus: String = "active",
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null,
) {
    fun toReaderSummary(): ReaderSummary = ReaderSummary(
        id = id,
        displayName = displayName.ifBlank { username.ifBlank { "RGB Reader" } },
        username = username,
        email = email,
        bio = bio,
        photoUrl = photoUrl,
        avatarPalette = CoverPaletteKey.fromCode(avatarPalette),
        preferredLanguage = LanguageCode.fromCode(preferredLanguage),
        dailyGoalMinutes = dailyGoalMinutes.coerceIn(5, 480),
        streakDays = streakDays,
        minutesListenedTotal = minutesListenedTotal,
        booksFinishedCount = booksFinishedCount,
        isGuest = false,
    )
}

@Serializable
private data class ProfileInsertPayload(
    val id: String,
    val email: String,
    @SerialName("display_name") val displayName: String,
    val username: String,
    @SerialName("photo_url") val photoUrl: String,
    @SerialName("avatar_palette") val avatarPalette: String,
    val bio: String,
    @SerialName("preferred_language") val preferredLanguage: String,
    @SerialName("daily_goal_minutes") val dailyGoalMinutes: Int,
    @SerialName("favorite_genres") val favoriteGenres: List<String>,
)

@Serializable
private data class ProfileUpdatePayload(
    @SerialName("display_name") val displayName: String,
    val username: String,
    @SerialName("avatar_palette") val avatarPalette: String,
    val bio: String,
    @SerialName("preferred_language") val preferredLanguage: String,
    @SerialName("daily_goal_minutes") val dailyGoalMinutes: Int,
)

@Serializable
private data class UserPreferencesUpsertPayload(
    @SerialName("user_id") val userId: String,
    val language: String,
    val theme: String,
    @SerialName("reduced_motion") val reducedMotion: Boolean,
    @SerialName("font_scale") val fontScale: Double,
)

sealed interface AuthFlowResult {
    data class SignedIn(
        val authUser: UserInfo,
        val profile: UserProfileRecord,
        val passwordLinkWarning: String? = null,
    ) : AuthFlowResult

    data class NeedsProfile(
        val authUser: UserInfo,
        val email: String,
        val displayName: String,
        val photoUrl: String,
        val suggestedUsername: String,
    ) : AuthFlowResult

    data class NeedsEmailConfirmation(val email: String) : AuthFlowResult
}

data class PasswordStrength(
    val score: Int, // 0..4
    val hasLength: Boolean,
    val hasUpperLower: Boolean,
    val hasDigit: Boolean,
    val hasSymbol: Boolean,
)

object SupabaseAuthService {
    val USERNAME_REGEX = Regex("^[a-z0-9_]{3,24}$")
    val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
    const val DISPLAY_NAME_MIN = 2
    const val DISPLAY_NAME_MAX = 60
    const val BIO_MAX = 240
    const val DAILY_GOAL_MIN = 5
    const val DAILY_GOAL_MAX = 480

    val ALLOWED_PALETTES = listOf(
        CoverPaletteKey.INDIGO_AMBER,
        CoverPaletteKey.MIDNIGHT_TEAL,
        CoverPaletteKey.CEDAR_GOLD,
        CoverPaletteKey.PLUM_CORAL,
        CoverPaletteKey.SLATE_JADE,
        CoverPaletteKey.COBALT_SAND,
        CoverPaletteKey.ESPRESSO_OCHRE,
        CoverPaletteKey.FOREST_PEARL,
    )

    private val client get() = SupabaseProvider.client

    fun normalizeUsername(raw: String): String = raw
        .trim()
        .lowercase()
        .replace(Regex("^@+"), "")
        .replace(Regex("[^a-z0-9_]"), "_")
        .replace(Regex("_+"), "_")
        .trim('_')
        .take(24)

    fun suggestUsername(email: String, displayName: String): String {
        val fromEmail = email.substringBefore('@')
        var candidate = normalizeUsername(fromEmail.ifBlank { displayName })
        if (candidate.length < 3) candidate = "rgb_${candidate.ifBlank { "reader" }}"
        if (!USERNAME_REGEX.matches(candidate)) candidate = "rgb_reader"
        return candidate
    }

    fun extractDisplayName(user: UserInfo): String {
        val meta: JsonObject = user.userMetadata ?: return ""
        val keys = listOf("full_name", "name", "display_name")
        for (k in keys) {
            val v = meta[k]?.jsonPrimitive?.contentOrNull?.trim()
            if (!v.isNullOrEmpty()) return v.take(DISPLAY_NAME_MAX)
        }
        return ""
    }

    fun extractPhotoUrl(user: UserInfo): String {
        val meta: JsonObject = user.userMetadata ?: return ""
        val raw = meta["avatar_url"]?.jsonPrimitive?.contentOrNull
            ?: meta["picture"]?.jsonPrimitive?.contentOrNull
            ?: return ""
        return if (raw.startsWith("https://") && raw.length <= 500) raw else ""
    }

    fun isEmailVerified(user: UserInfo?): Boolean = user?.emailConfirmedAt != null

    fun evaluatePasswordStrength(password: String): PasswordStrength {
        val hasLength = password.length >= 8
        val hasUpperLower = password.any { it.isUpperCase() } && password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSymbol = password.any { !it.isLetterOrDigit() }
        var score = 0
        if (hasLength) score++
        if (hasUpperLower) score++
        if (hasDigit) score++
        if (hasSymbol || password.length >= 12) score++
        return PasswordStrength(score.coerceIn(0, 4), hasLength, hasUpperLower, hasDigit, hasSymbol)
    }

    suspend fun fetchUserProfile(userId: String): UserProfileRecord? {
        return client.postgrest
            .from("profiles")
            .select {
                filter {
                    eq("id", userId)
                }
            }
            .decodeSingleOrNull<UserProfileRecord>()
    }

    suspend fun checkUsernameAvailability(
        rawUsername: String,
        currentUsername: String? = null,
    ): Boolean {
        val cleaned = rawUsername.trim().lowercase().removePrefix("@")
        if (!USERNAME_REGEX.matches(cleaned)) return false
        if (currentUsername != null && currentUsername.equals(cleaned, ignoreCase = true)) return true

        val response = client.postgrest.rpc(
            function = "is_username_available",
            parameters = buildJsonObject {
                put("candidate", cleaned)
            },
        )
        return response.decodeAs<Boolean>()
    }

    suspend fun resolvePostAuth(authUser: UserInfo): AuthFlowResult {
        val profile = fetchUserProfile(authUser.id)
        return if (profile != null) {
            AuthFlowResult.SignedIn(authUser, profile)
        } else {
            val email = authUser.email.orEmpty()
            val name = extractDisplayName(authUser)
            AuthFlowResult.NeedsProfile(
                authUser = authUser,
                email = email,
                displayName = name,
                photoUrl = extractPhotoUrl(authUser),
                suggestedUsername = suggestUsername(email, name),
            )
        }
    }

    suspend fun signInWithEmail(email: String, password: String): AuthFlowResult {
        val cleanedEmail = email.trim()
        client.auth.signInWith(Email) {
            this.email = cleanedEmail
            this.password = password
        }
        val user = client.auth.currentUserOrNull()
            ?: error("Unable to retrieve authenticated user session.")
        return resolvePostAuth(user)
    }

    suspend fun signUpWithEmail(
        email: String,
        password: String,
        displayName: String,
        username: String,
        avatarPalette: CoverPaletteKey,
        bio: String,
        preferredLanguage: LanguageCode,
        dailyGoalMinutes: Int,
        preferences: AppPreferences,
    ): AuthFlowResult {
        val cleanedEmail = email.trim()
        val cleanedName = displayName.trim()
        val cleanedUser = username.trim().lowercase().removePrefix("@")
        val safeGoal = dailyGoalMinutes.coerceIn(DAILY_GOAL_MIN, DAILY_GOAL_MAX)

        val available = checkUsernameAvailability(cleanedUser)
        if (!available) throw IllegalArgumentException("username_taken")

        client.auth.signUpWith(Email, redirectUrl = SupabaseProvider.REDIRECT_URI) {
            this.email = cleanedEmail
            this.password = password
            data = buildJsonObject {
                put("display_name", cleanedName)
                put("username", cleanedUser)
                put("avatar_palette", avatarPalette.code)
                put("bio", bio.trim().take(BIO_MAX))
                put("preferred_language", preferredLanguage.code)
                put("daily_goal_minutes", safeGoal)
            }
        }

        val session = client.auth.currentSessionOrNull()
        val authUser = client.auth.currentUserOrNull()
        if (session == null || authUser == null) {
            return AuthFlowResult.NeedsEmailConfirmation(cleanedEmail)
        }

        val profile = createProfileRow(
            authUser = authUser,
            displayName = cleanedName,
            username = cleanedUser,
            avatarPalette = avatarPalette,
            bio = bio.trim().take(BIO_MAX),
            preferredLanguage = preferredLanguage,
            dailyGoalMinutes = safeGoal,
            preferences = preferences,
        )
        return AuthFlowResult.SignedIn(authUser, profile)
    }

    suspend fun signInWithGoogleOAuth() {
        client.auth.signInWith(Google, redirectUrl = SupabaseProvider.REDIRECT_URI) {
            queryParams["prompt"] = "select_account"
        }
    }

    suspend fun completeGoogleProfile(
        authUser: UserInfo,
        password: String,
        displayName: String,
        username: String,
        avatarPalette: CoverPaletteKey,
        bio: String,
        preferredLanguage: LanguageCode,
        dailyGoalMinutes: Int,
        preferences: AppPreferences,
        lang: LanguageCode,
    ): AuthFlowResult.SignedIn {
        val cleanedName = displayName.trim()
        val cleanedUser = username.trim().lowercase().removePrefix("@")
        val safeGoal = dailyGoalMinutes.coerceIn(DAILY_GOAL_MIN, DAILY_GOAL_MAX)

        val available = checkUsernameAvailability(cleanedUser)
        if (!available) throw IllegalArgumentException("username_taken")

        var warning: String? = null
        if (password.isNotBlank()) {
            try {
                client.auth.updateUser {
                    this.password = password
                    data = buildJsonObject {
                        put("display_name", cleanedName)
                        put("username", cleanedUser)
                    }
                }
            } catch (e: Exception) {
                val msg = e.message.orEmpty().lowercase()
                if (msg.contains("disabled") || msg.contains("not allowed")) {
                    warning = if (lang == LanguageCode.FA) {
                        "حساب با گوگل ثبت شد؛ اما چون گزینه Email/Password در Supabase فعال نشده، رمز عبور ذخیره نشد."
                    } else {
                        "Registered with Google, but Email/Password is not enabled in Supabase Dashboard yet."
                    }
                } else if (!msg.contains("different from the old")) {
                    throw e
                }
            }
        } else {
            runCatching {
                client.auth.updateUser {
                    data = buildJsonObject {
                        put("display_name", cleanedName)
                        put("username", cleanedUser)
                    }
                }
            }
        }

        val profile = createProfileRow(
            authUser = authUser,
            displayName = cleanedName,
            username = cleanedUser,
            avatarPalette = avatarPalette,
            bio = bio.trim().take(BIO_MAX),
            preferredLanguage = preferredLanguage,
            dailyGoalMinutes = safeGoal,
            preferences = preferences,
        )
        return AuthFlowResult.SignedIn(authUser, profile, warning)
    }

    private suspend fun createProfileRow(
        authUser: UserInfo,
        displayName: String,
        username: String,
        avatarPalette: CoverPaletteKey,
        bio: String,
        preferredLanguage: LanguageCode,
        dailyGoalMinutes: Int,
        preferences: AppPreferences,
    ): UserProfileRecord {
        val inserted = client.postgrest
            .from("profiles")
            .insert(
                ProfileInsertPayload(
                    id = authUser.id,
                    email = authUser.email.orEmpty(),
                    displayName = displayName,
                    username = username,
                    photoUrl = extractPhotoUrl(authUser),
                    avatarPalette = avatarPalette.code,
                    bio = bio,
                    preferredLanguage = preferredLanguage.code,
                    dailyGoalMinutes = dailyGoalMinutes,
                    favoriteGenres = emptyList(),
                ),
            ) {
                select()
            }
            .decodeSingle<UserProfileRecord>()

        runCatching { syncUserPreferences(authUser.id, preferences.copy(language = preferredLanguage)) }
        return inserted
    }

    suspend fun updateExistingProfile(
        userId: String,
        currentUsername: String,
        displayName: String,
        username: String,
        avatarPalette: CoverPaletteKey,
        bio: String,
        preferredLanguage: LanguageCode,
        dailyGoalMinutes: Int,
    ): UserProfileRecord {
        val cleanedUser = username.trim().lowercase().removePrefix("@")
        if (!cleanedUser.equals(currentUsername, ignoreCase = true)) {
            if (!checkUsernameAvailability(cleanedUser, currentUsername)) {
                throw IllegalArgumentException("username_taken")
            }
        }
        val updated = client.postgrest
            .from("profiles")
            .update(
                ProfileUpdatePayload(
                    displayName = displayName.trim().take(DISPLAY_NAME_MAX),
                    username = cleanedUser,
                    avatarPalette = avatarPalette.code,
                    bio = bio.trim().take(BIO_MAX),
                    preferredLanguage = preferredLanguage.code,
                    dailyGoalMinutes = dailyGoalMinutes.coerceIn(DAILY_GOAL_MIN, DAILY_GOAL_MAX),
                ),
            ) {
                filter { eq("id", userId) }
                select()
            }
            .decodeSingle<UserProfileRecord>()

        runCatching {
            client.auth.updateUser {
                data = buildJsonObject {
                    put("display_name", updated.displayName)
                }
            }
        }
        return updated
    }

    suspend fun syncUserPreferences(userId: String, prefs: AppPreferences) {
        client.postgrest
            .from("user_preferences")
            .upsert(
                UserPreferencesUpsertPayload(
                    userId = userId,
                    language = prefs.language.code,
                    theme = prefs.theme.code,
                    reducedMotion = prefs.reducedMotion,
                    fontScale = prefs.fontScale.toDouble().coerceIn(1.0, 1.6),
                ),
            )
    }

    suspend fun sendPasswordReset(email: String) {
        client.auth.resetPasswordForEmail(
            email = email.trim(),
            redirectUrl = SupabaseProvider.REDIRECT_URI,
        )
    }

    suspend fun resendVerificationEmail(email: String) {
        client.auth.resendEmail(OtpType.Email.SIGNUP, email.trim())
    }

    suspend fun signOut() {
        client.auth.signOut()
    }

    fun mapError(error: Throwable, lang: LanguageCode): String {
        val msg = error.message.orEmpty().lowercase()
        return if (lang == LanguageCode.FA) {
            when {
                msg.contains("username_taken") || msg.contains("profiles_username_key") || msg.contains("duplicate key") ->
                    "این نام کاربری قبلاً انتخاب شده است. نام دیگری امتحان کنید."
                msg.contains("invalid login credentials") || msg.contains("invalid_credentials") ->
                    "ایمیل یا رمز عبور اشتباه است. اگر هنوز ثبت‌نام نکرده‌اید، از پایین صفحه ثبت‌نام کنید."
                msg.contains("email not confirmed") ->
                    "ابتدا ایمیل خود را از طریق لینکی که ارسال شده تأیید کنید."
                msg.contains("already registered") || msg.contains("already exists") ->
                    "این ایمیل قبلاً ثبت‌نام شده است. وارد شوید یا از فراموشی رمز استفاده کنید."
                msg.contains("password should be at least") || msg.contains("weak_password") ->
                    "رمز عبور ضعیف است. دست‌کم ۶ کاراکتر وارد کنید."
                msg.contains("provider is not enabled") || msg.contains("unsupported provider") ->
                    "این روش ورود هنوز در داشبورد Supabase (Authentication → Providers) فعال نشده است."
                msg.contains("unable to resolve host") || msg.contains("failed to connect") || msg.contains("timeout") ->
                    "ارتباط با Supabase برقرار نشد. اتصال اینترنت را بررسی کنید."
                else -> error.message?.take(180)?.let { "خطا در احراز هویت: $it" }
                    ?: "خطایی در احراز هویت رخ داد. دوباره تلاش کنید."
            }
        } else {
            when {
                msg.contains("username_taken") || msg.contains("profiles_username_key") ->
                    "That username is already taken. Please pick another."
                msg.contains("invalid login credentials") || msg.contains("invalid_credentials") ->
                    "Incorrect email or password."
                msg.contains("email not confirmed") ->
                    "Please confirm your email address via the link in your inbox."
                msg.contains("already registered") || msg.contains("already exists") ->
                    "This email is already registered. Sign in or reset your password."
                msg.contains("provider is not enabled") ->
                    "This provider is not enabled yet in Supabase Dashboard (Authentication → Providers)."
                msg.contains("unable to resolve host") || msg.contains("failed to connect") || msg.contains("timeout") ->
                    "Network error reaching Supabase. Check your internet connection."
                else -> error.message?.take(180) ?: "Authentication error occurred."
            }
        }
    }
}
