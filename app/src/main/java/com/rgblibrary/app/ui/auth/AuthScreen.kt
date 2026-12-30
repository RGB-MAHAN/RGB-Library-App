package com.rgblibrary.app.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rgblibrary.app.core.design.AmbientBackdrop
import com.rgblibrary.app.core.design.GoogleColorBadge
import com.rgblibrary.app.core.design.PrismBrandMark
import com.rgblibrary.app.core.design.RgbHairline
import com.rgblibrary.app.core.design.paletteSpec
import com.rgblibrary.app.core.i18n.localizeNumber
import com.rgblibrary.app.core.i18n.tr
import com.rgblibrary.app.core.theme.RgbTheme
import com.rgblibrary.app.data.supabase.AuthFlowResult
import com.rgblibrary.app.data.supabase.SupabaseAuthService
import com.rgblibrary.app.data.supabase.SupabaseProvider
import com.rgblibrary.app.data.supabase.UserProfileRecord
import com.rgblibrary.app.domain.model.AppPreferences
import com.rgblibrary.app.domain.model.CoverPaletteKey
import com.rgblibrary.app.domain.model.LanguageCode
import com.rgblibrary.app.ui.viewmodel.AuthMode
import com.rgblibrary.app.ui.viewmodel.PendingGoogleState
import io.github.jan.supabase.auth.user.UserInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val GOAL_OPTIONS = listOf(10, 20, 30, 45)

@Composable
fun AuthScreen(
    lang: LanguageCode,
    prefs: AppPreferences,
    initialMode: AuthMode,
    pendingGoogle: PendingGoogleState?,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    onAuthSuccess: (UserInfo, UserProfileRecord, String?) -> Unit,
    onContinueAsGuest: () -> Unit,
) {
    val c = RgbTheme.colors
    val scope = rememberCoroutineScope()

    var mode by remember(pendingGoogle, initialMode) {
        mutableStateOf(if (pendingGoogle != null) AuthMode.COMPLETE_GOOGLE else initialMode)
    }
    var activePending by remember(pendingGoogle) { mutableStateOf(pendingGoogle) }

    var email by remember { mutableStateOf(pendingGoogle?.email.orEmpty()) }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf(pendingGoogle?.displayName.orEmpty()) }
    var username by remember { mutableStateOf(pendingGoogle?.suggestedUsername.orEmpty()) }
    var bio by remember { mutableStateOf("") }
    var avatarPalette by remember { mutableStateOf(CoverPaletteKey.COBALT_SAND) }
    var dailyGoal by remember { mutableIntStateOf(20) }

    var showPassword by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var infoMsg by remember { mutableStateOf<String?>(null) }

    // Live username availability via Supabase RPC is_username_available
    var usernameStatus by remember { mutableStateOf("idle") } // idle | checking | available | taken | invalid
    var usernameHint by remember { mutableStateOf("") }

    LaunchedEffect(username, mode, lang) {
        if (mode != AuthMode.SIGNUP && mode != AuthMode.COMPLETE_GOOGLE) return@LaunchedEffect
        val cleaned = username.trim().lowercase().removePrefix("@")
        if (cleaned.isEmpty()) {
            usernameStatus = "idle"
            usernameHint = ""
            return@LaunchedEffect
        }
        if (cleaned.length < 3) {
            usernameStatus = "invalid"
            usernameHint = tr(lang, "دست‌کم ۳ کاراکتر انگلیسی کوچک", "At least 3 lowercase characters")
            return@LaunchedEffect
        }
        if (!SupabaseAuthService.USERNAME_REGEX.matches(cleaned)) {
            usernameStatus = "invalid"
            usernameHint = tr(lang, "فقط حروف کوچک انگلیسی، عدد و خط زیر (_)", "Only a–z, 0–9, and underscore (_)")
            return@LaunchedEffect
        }
        usernameStatus = "checking"
        usernameHint = tr(lang, "در حال بررسی آزاد بودن...", "Checking availability...")
        delay(380)
        runCatching { SupabaseAuthService.checkUsernameAvailability(cleaned) }
            .onSuccess { avail ->
                if (avail) {
                    usernameStatus = "available"
                    usernameHint = tr(lang, "@$cleaned آزاد است!", "@$cleaned is available!")
                } else {
                    usernameStatus = "taken"
                    usernameHint = tr(lang, "این نام کاربری قبلاً انتخاب شده است.", "This username is already taken.")
                }
            }
            .onFailure {
                usernameStatus = "idle"
                usernameHint = ""
            }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = c.rgbB,
        unfocusedBorderColor = c.border,
        focusedTextColor = c.text,
        unfocusedTextColor = c.text,
        focusedContainerColor = c.surfaceElevated,
        unfocusedContainerColor = c.surfaceElevated,
        cursorColor = c.rgbB,
        focusedLabelColor = c.accentBlueText,
        unfocusedLabelColor = c.textMuted,
    )

    Box(modifier = Modifier.fillMaxSize()) {
        AmbientBackdrop(reducedMotion = prefs.reducedMotion)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar: Brand + Language/Theme switches
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrismBrandMark(size = 40.dp)
                    Column {
                        Text("RGB Library", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.text)
                        Text(
                            tr(lang, "کتابخانهٔ شبانه و استودیوی گفت‌وگو", "Nocturnal Library & Studio"),
                            style = MaterialTheme.typography.labelSmall,
                            color = c.textMuted,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = onToggleLanguage,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("auth_lang_toggle"),
                    ) {
                        Text(
                            text = if (lang == LanguageCode.FA) "EN" else "فا",
                            color = c.accentBlueText,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    IconButton(onClick = onToggleTheme, modifier = Modifier.testTag("auth_theme_toggle")) {
                        Icon(
                            if (c.isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = tr(lang, "تغییر تم", "Toggle theme"),
                            tint = c.textMuted,
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // Main Auth Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(c.surface.copy(alpha = 0.94f))
                    .border(1.dp, c.border, RoundedCornerShape(24.dp)),
            ) {
                RgbHairline()

                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Header
                    if (mode != AuthMode.LOGIN && mode != AuthMode.COMPLETE_GOOGLE) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable {
                                    mode = AuthMode.LOGIN
                                    errorMsg = null
                                    infoMsg = null
                                }
                                .padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = c.textMuted, modifier = Modifier.size(18.dp))
                            Text(tr(lang, "بازگشت به ورود", "Back to sign in"), style = MaterialTheme.typography.labelLarge, color = c.textMuted)
                        }
                    }

                    Text(
                        text = when (mode) {
                            AuthMode.LOGIN -> tr(lang, "ورود به کتابخانهٔ شبانه", "Sign in to RGB Library")
                            AuthMode.SIGNUP -> tr(lang, "ساخت حساب جدید", "Create your account")
                            AuthMode.COMPLETE_GOOGLE -> tr(lang, "تکمیل پروفایل گوگل", "Complete your profile")
                            AuthMode.FORGOT -> tr(lang, "بازیابی رمز عبور", "Reset your password")
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = c.text,
                    )
                    Text(
                        text = when (mode) {
                            AuthMode.LOGIN -> tr(lang, "با جیمیل یا ایمیل خود وارد شوید یا با گوگل ادامه دهید.", "Sign in with email & password, or continue with Google.")
                            AuthMode.SIGNUP -> tr(lang, "پروفایل اختصاصی شما روی سرور Supabase ذخیره و همگام می‌شود.", "Your profile syncs securely with Supabase.")
                            AuthMode.COMPLETE_GOOGLE -> tr(lang, "ایمیل شما در پروفایل‌ها نبود؛ این آخرین قدم است.", "Welcome! Finish setting up your reader identity.")
                            AuthMode.FORGOT -> tr(lang, "لینک بازنشانی رمز عبور به ایمیل شما ارسال می‌شود.", "We will send a password reset link to your email.")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted,
                    )

                    // Error / Info banners
                    if (!errorMsg.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.accentCoralSoft)
                                .border(1.dp, c.rgbR.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = c.accentCoralText, modifier = Modifier.size(18.dp))
                            Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = c.text)
                        }
                    }
                    if (!infoMsg.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.accentMintSoft)
                                .border(1.dp, c.rgbG.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = c.accentMintText, modifier = Modifier.size(18.dp))
                            Text(infoMsg!!, style = MaterialTheme.typography.bodySmall, color = c.text)
                        }
                    }

                    // Primary Google OAuth button on Login / Signup
                    if (mode == AuthMode.LOGIN || mode == AuthMode.SIGNUP) {
                        OutlinedButton(
                            onClick = {
                                errorMsg = null
                                infoMsg = null
                                isGoogleLoading = true
                                scope.launch {
                                    runCatching { SupabaseAuthService.signInWithGoogleOAuth() }
                                        .onFailure {
                                            errorMsg = SupabaseAuthService.mapError(it, lang)
                                        }
                                    isGoogleLoading = false
                                }
                            },
                            enabled = !isGoogleLoading && !isSubmitting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("google_oauth_btn"),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, c.border),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = c.surfaceElevated,
                                contentColor = c.text,
                            ),
                        ) {
                            if (isGoogleLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = c.accentBlue)
                            } else {
                                GoogleColorBadge()
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = tr(lang, "ادامه با گوگل", "Continue with Google"),
                                    style = MaterialTheme.typography.titleSmall,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            HorizontalDivider(modifier = Modifier.weight(1f), color = c.border)
                            Text(
                                text = tr(lang, "یا با ایمیل", "or email"),
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textSubtle,
                            )
                            HorizontalDivider(modifier = Modifier.weight(1f), color = c.border)
                        }
                    }

                    // Form fields per mode
                    if (mode == AuthMode.SIGNUP || mode == AuthMode.COMPLETE_GOOGLE) {
                        if (mode == AuthMode.COMPLETE_GOOGLE && activePending != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(c.accentBlueSoft)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Outlined.MailOutline, contentDescription = null, tint = c.accentBlueText, modifier = Modifier.size(18.dp))
                                Text(activePending!!.email, style = MaterialTheme.typography.bodySmall, color = c.text)
                            }
                        }

                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it.take(SupabaseAuthService.DISPLAY_NAME_MAX) },
                            label = { Text(tr(lang, "نام و نام خانوادگی", "Full name")) },
                            leadingIcon = { Icon(Icons.Outlined.Person, null, tint = c.textSubtle) },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("auth_display_name_input"),
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = username,
                                onValueChange = { username = it.lowercase().replace(" ", "_").take(24) },
                                label = { Text(tr(lang, "نام کاربری یکتا (@username)", "Unique username (@handle)")) },
                                leadingIcon = { Icon(Icons.Outlined.AlternateEmail, null, tint = c.textSubtle) },
                                trailingIcon = {
                                    when (usernameStatus) {
                                        "checking" -> CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = c.accentBlue)
                                        "available" -> Icon(Icons.Rounded.Check, null, tint = c.accentMintText)
                                        "taken", "invalid" -> Icon(Icons.Outlined.ErrorOutline, null, tint = c.accentCoralText)
                                    }
                                },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("auth_username_input"),
                            )
                            if (usernameHint.isNotBlank()) {
                                Text(
                                    text = usernameHint,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = when (usernameStatus) {
                                        "available" -> c.accentMintText
                                        "taken", "invalid" -> c.accentCoralText
                                        else -> c.textMuted
                                    },
                                )
                            }
                        }

                        // Avatar palette picker
                        Text(tr(lang, "رنگ آواتار", "Avatar palette"), style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SupabaseAuthService.ALLOWED_PALETTES.forEach { pal ->
                                val spec = paletteSpec(pal)
                                val selected = pal == avatarPalette
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(spec.from, spec.accent)))
                                        .border(if (selected) 2.5.dp else 1.dp, if (selected) c.text else c.border, CircleShape)
                                        .clickable { avatarPalette = pal },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                        }

                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it.take(SupabaseAuthService.BIO_MAX) },
                            label = { Text(tr(lang, "بیوگرافی کوتاه (اختیاری)", "Short bio (optional)")) },
                            maxLines = 2,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        // Daily goal minutes
                        Text(tr(lang, "هدف مطالعه روزانه (دقیقه)", "Daily reading goal (minutes)"), style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GOAL_OPTIONS.forEach { mins ->
                                val sel = dailyGoal == mins
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (sel) c.accentBlueSoft else c.surfaceElevated)
                                        .border(1.dp, if (sel) c.rgbB else c.border, RoundedCornerShape(12.dp))
                                        .clickable { dailyGoal = mins },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = localizeNumber(mins, lang),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (sel) c.accentBlueText else c.text,
                                    )
                                }
                            }
                        }
                    }

                    if (mode == AuthMode.LOGIN || mode == AuthMode.SIGNUP || mode == AuthMode.FORGOT) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text(tr(lang, "ایمیل یا جیمیل", "Email / Gmail")) },
                            leadingIcon = { Icon(Icons.Outlined.MailOutline, null, tint = c.textSubtle) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("auth_email_input"),
                        )
                    }

                    if (mode != AuthMode.FORGOT) {
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = {
                                Text(
                                    if (mode == AuthMode.COMPLETE_GOOGLE) tr(lang, "رمز عبور برای ورود مستقیم با ایمیل", "Set password for email login")
                                    else tr(lang, "رمز عبور", "Password"),
                                )
                            },
                            leadingIcon = { Icon(Icons.Outlined.Lock, null, tint = c.textSubtle) },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                        contentDescription = tr(lang, "نمایش رمز", "Toggle password"),
                                        tint = c.textSubtle,
                                    )
                                }
                            },
                            singleLine = true,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("auth_password_input"),
                        )

                        if ((mode == AuthMode.SIGNUP || mode == AuthMode.COMPLETE_GOOGLE) && password.isNotEmpty()) {
                            val strength = SupabaseAuthService.evaluatePasswordStrength(password)
                            val labels = if (lang == LanguageCode.FA) listOf("خیلی ضعیف", "ضعیف", "متوسط", "خوب", "عالی")
                            else listOf("Very weak", "Weak", "Fair", "Good", "Strong")
                            val barColor = when (strength.score) {
                                0, 1 -> c.rgbR
                                2 -> c.warningAmber
                                3 -> c.rgbB
                                else -> c.rgbG
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(tr(lang, "قدرت رمز عبور", "Password strength"), style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                                    Text(labels[strength.score], style = MaterialTheme.typography.labelSmall, color = barColor)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    for (i in 1..4) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(if (strength.score >= i) barColor else c.border),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (mode == AuthMode.SIGNUP) {
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text(tr(lang, "تکرار رمز عبور", "Confirm password")) },
                            leadingIcon = { Icon(Icons.Outlined.Lock, null, tint = c.textSubtle) },
                            singleLine = true,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    if (mode == AuthMode.LOGIN) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(
                                onClick = {
                                    mode = AuthMode.FORGOT
                                    errorMsg = null
                                    infoMsg = null
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(tr(lang, "فراموشی رمز عبور؟", "Forgot password?"), style = MaterialTheme.typography.labelMedium, color = c.accentBlueText)
                            }
                        }
                    }

                    // Primary submit button
                    Button(
                        onClick = {
                            errorMsg = null
                            infoMsg = null
                            scope.launch {
                                when (mode) {
                                    AuthMode.LOGIN -> {
                                        if (!SupabaseAuthService.EMAIL_REGEX.matches(email.trim())) {
                                            errorMsg = tr(lang, "لطفاً یک ایمیل معتبر وارد کنید.", "Enter a valid email.")
                                            return@launch
                                        }
                                        if (password.isEmpty()) {
                                            errorMsg = tr(lang, "لطفاً رمز عبور را وارد کنید.", "Enter your password.")
                                            return@launch
                                        }
                                        isSubmitting = true
                                        runCatching { SupabaseAuthService.signInWithEmail(email, password) }
                                            .onSuccess { res ->
                                                when (res) {
                                                    is AuthFlowResult.SignedIn -> onAuthSuccess(res.authUser, res.profile, res.passwordLinkWarning)
                                                    is AuthFlowResult.NeedsProfile -> {
                                                        activePending = PendingGoogleState(res.authUser, res.email, res.displayName, res.photoUrl, res.suggestedUsername)
                                                        displayName = res.displayName
                                                        username = res.suggestedUsername
                                                        mode = AuthMode.COMPLETE_GOOGLE
                                                    }
                                                    else -> Unit
                                                }
                                            }
                                            .onFailure { errorMsg = SupabaseAuthService.mapError(it, lang) }
                                        isSubmitting = false
                                    }

                                    AuthMode.SIGNUP -> {
                                        val cleanUser = username.trim().lowercase().removePrefix("@")
                                        if (displayName.trim().length < 2) {
                                            errorMsg = tr(lang, "نام باید دست‌کم ۲ کاراکتر باشد.", "Name must be at least 2 characters.")
                                            return@launch
                                        }
                                        if (!SupabaseAuthService.USERNAME_REGEX.matches(cleanUser)) {
                                            errorMsg = tr(lang, "نام کاربری معتبر نیست.", "Invalid username.")
                                            return@launch
                                        }
                                        if (usernameStatus == "taken") {
                                            errorMsg = tr(lang, "این نام کاربری قبلاً انتخاب شده است.", "Username is already taken.")
                                            return@launch
                                        }
                                        if (!SupabaseAuthService.EMAIL_REGEX.matches(email.trim())) {
                                            errorMsg = tr(lang, "ایمیل معتبر نیست.", "Invalid email.")
                                            return@launch
                                        }
                                        if (password.length < 6 || password != confirmPassword) {
                                            errorMsg = tr(lang, "رمز عبور حداقل ۶ کاراکتر و یکسان با تکرار باشد.", "Passwords must match and be 6+ chars.")
                                            return@launch
                                        }
                                        isSubmitting = true
                                        runCatching {
                                            SupabaseAuthService.signUpWithEmail(
                                                email = email,
                                                password = password,
                                                displayName = displayName,
                                                username = cleanUser,
                                                avatarPalette = avatarPalette,
                                                bio = bio,
                                                preferredLanguage = lang,
                                                dailyGoalMinutes = dailyGoal,
                                                preferences = prefs,
                                            )
                                        }.onSuccess { res ->
                                            when (res) {
                                                is AuthFlowResult.SignedIn -> onAuthSuccess(res.authUser, res.profile, null)
                                                is AuthFlowResult.NeedsEmailConfirmation -> {
                                                    infoMsg = tr(
                                                        lang,
                                                        "حساب ساخته شد! لینک تأیید به ${res.email} ارسال شد.",
                                                        "Account created! Check ${res.email} to confirm your email.",
                                                    )
                                                    mode = AuthMode.LOGIN
                                                    password = ""
                                                    confirmPassword = ""
                                                }
                                                else -> Unit
                                            }
                                        }.onFailure { errorMsg = SupabaseAuthService.mapError(it, lang) }
                                        isSubmitting = false
                                    }

                                    AuthMode.COMPLETE_GOOGLE -> {
                                        val pending = activePending ?: return@launch
                                        val cleanUser = username.trim().lowercase().removePrefix("@")
                                        if (displayName.trim().length < 2) {
                                            errorMsg = tr(lang, "نام باید دست‌کم ۲ کاراکتر باشد.", "Name must be at least 2 characters.")
                                            return@launch
                                        }
                                        if (!SupabaseAuthService.USERNAME_REGEX.matches(cleanUser)) {
                                            errorMsg = tr(lang, "نام کاربری معتبر نیست.", "Invalid username.")
                                            return@launch
                                        }
                                        if (usernameStatus == "taken") {
                                            errorMsg = tr(lang, "این نام کاربری قبلاً انتخاب شده است.", "Username is already taken.")
                                            return@launch
                                        }
                                        if (password.length < 6) {
                                            errorMsg = tr(lang, "لطفاً یک رمز عبور ۶+ کاراکتری تعیین کنید.", "Please set a password of 6+ characters.")
                                            return@launch
                                        }
                                        isSubmitting = true
                                        runCatching {
                                            SupabaseAuthService.completeGoogleProfile(
                                                authUser = pending.authUser,
                                                password = password,
                                                displayName = displayName,
                                                username = cleanUser,
                                                avatarPalette = avatarPalette,
                                                bio = bio,
                                                preferredLanguage = lang,
                                                dailyGoalMinutes = dailyGoal,
                                                preferences = prefs,
                                                lang = lang,
                                            )
                                        }.onSuccess { signedIn ->
                                            onAuthSuccess(signedIn.authUser, signedIn.profile, signedIn.passwordLinkWarning)
                                        }.onFailure { errorMsg = SupabaseAuthService.mapError(it, lang) }
                                        isSubmitting = false
                                    }

                                    AuthMode.FORGOT -> {
                                        if (!SupabaseAuthService.EMAIL_REGEX.matches(email.trim())) {
                                            errorMsg = tr(lang, "ایمیل معتبر نیست.", "Invalid email.")
                                            return@launch
                                        }
                                        isSubmitting = true
                                        runCatching { SupabaseAuthService.sendPasswordReset(email) }
                                            .onSuccess {
                                                infoMsg = tr(lang, "لینک بازیابی رمز عبور ارسال شد.", "Password reset link sent!")
                                            }
                                            .onFailure { errorMsg = SupabaseAuthService.mapError(it, lang) }
                                        isSubmitting = false
                                    }
                                }
                            }
                        },
                        enabled = !isSubmitting && !isGoogleLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("auth_submit_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = c.accentBlue, contentColor = c.accentBlueInk),
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = c.accentBlueInk)
                        } else {
                            Text(
                                text = when (mode) {
                                    AuthMode.LOGIN -> tr(lang, "ورود", "Sign in")
                                    AuthMode.SIGNUP -> tr(lang, "ثبت‌نام و ساخت پروفایل", "Create account")
                                    AuthMode.COMPLETE_GOOGLE -> tr(lang, "تکمیل ثبت‌نام و ورود", "Finish & enter library")
                                    AuthMode.FORGOT -> tr(lang, "ارسال لینک بازیابی", "Send reset link")
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }

                    // Small signup link on Login
                    if (mode == AuthMode.LOGIN) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(tr(lang, "حساب کاربری ندارید؟", "New here?"), style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                            TextButton(
                                onClick = {
                                    mode = AuthMode.SIGNUP
                                    errorMsg = null
                                    infoMsg = null
                                },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("auth_goto_signup_btn"),
                            ) {
                                Text(tr(lang, "ثبت‌نام", "Sign up"), style = MaterialTheme.typography.labelLarge, color = c.accentMintText)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Guest bypass button
            if (mode != AuthMode.COMPLETE_GOOGLE) {
                TextButton(
                    onClick = onContinueAsGuest,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("auth_guest_btn"),
                ) {
                    Text(
                        text = tr(lang, "مرور به‌عنوان مهمان (بدون ورود)", "Browse as guest"),
                        style = MaterialTheme.typography.labelLarge,
                        color = c.textMuted,
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = "Redirect URI: ${SupabaseProvider.REDIRECT_URI}",
                style = MaterialTheme.typography.labelSmall,
                color = c.textSubtle.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}
