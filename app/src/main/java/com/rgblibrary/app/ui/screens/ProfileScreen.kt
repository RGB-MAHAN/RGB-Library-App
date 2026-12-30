package com.rgblibrary.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import com.rgblibrary.app.core.design.AvatarMonogram
import com.rgblibrary.app.core.design.CoverSize
import com.rgblibrary.app.core.design.ProceduralCover
import com.rgblibrary.app.core.design.paletteSpec
import com.rgblibrary.app.core.i18n.formatDecimal
import com.rgblibrary.app.core.i18n.localizeNumber
import com.rgblibrary.app.core.i18n.tr
import com.rgblibrary.app.core.theme.RgbTheme
import com.rgblibrary.app.data.supabase.SupabaseAuthService
import com.rgblibrary.app.data.supabase.UserProfileRecord
import com.rgblibrary.app.domain.model.APP_PACKAGE_ID
import com.rgblibrary.app.domain.model.AppPreferences
import com.rgblibrary.app.domain.model.CoverMotif
import com.rgblibrary.app.domain.model.CoverPaletteKey
import com.rgblibrary.app.domain.model.LanguageCode
import com.rgblibrary.app.domain.model.ReaderSummary
import com.rgblibrary.app.domain.model.ThemeMode
import com.rgblibrary.app.ui.viewmodel.AuthMode
import io.github.jan.supabase.auth.user.UserInfo
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    reader: ReaderSummary,
    authUser: UserInfo?,
    profileRecord: UserProfileRecord?,
    prefs: AppPreferences,
    lang: LanguageCode,
    onUpdatePrefs: ((AppPreferences) -> AppPreferences) -> Unit,
    onResetAll: () -> Unit,
    onOpenAuth: (AuthMode) -> Unit,
    onSignOut: () -> Unit,
    onProfileUpdated: (UserProfileRecord) -> Unit,
) {
    val c = RgbTheme.colors
    val scope = rememberCoroutineScope()
    val isAuthenticated = authUser != null && profileRecord != null

    var editing by remember { mutableStateOf(false) }
    var editName by remember(profileRecord, reader) { mutableStateOf(profileRecord?.displayName ?: reader.displayName) }
    var editBio by remember(profileRecord) { mutableStateOf(profileRecord?.bio.orEmpty()) }
    var editPalette by remember(profileRecord, reader) { mutableStateOf(reader.avatarPalette) }
    var saving by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(tr(lang, "پروفایل و تنظیمات", "Profile & Settings"), style = MaterialTheme.typography.headlineLarge, color = c.text)
                Text(
                    tr(lang, "تنظیمات زبان، تم RGB Library، دسترس‌پذیری و حساب Supabase.", "Language, RGB theme, accessibility, and Supabase account."),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                )
            }
        }

        // User Identity Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(c.surface)
                    .border(1.dp, c.border, RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    AvatarMonogram(
                        initials = reader.displayName.take(2).ifBlank { "RG" },
                        palette = reader.avatarPalette,
                        size = 56.dp,
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(reader.displayName, style = MaterialTheme.typography.titleLarge, color = c.text)
                        Text(
                            text = if (isAuthenticated) "@${reader.username} · ${reader.email}" else tr(lang, "کاربر مهمان (محلی)", "Guest Reader (Local)"),
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted,
                        )
                        if (reader.bio.isNotBlank()) {
                            Text(reader.bio, style = MaterialTheme.typography.bodySmall, color = c.textSubtle)
                        }
                    }
                    if (isAuthenticated && SupabaseAuthService.isEmailVerified(authUser)) {
                        Icon(Icons.Outlined.VerifiedUser, tr(lang, "تأییدشده", "Verified"), tint = c.accentMintText)
                    }
                }

                // Stats row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProfileStat(localizeNumber(reader.streakDays, lang), tr(lang, "روز پیوسته", "Streak"), c.rgbR, Modifier.weight(1f))
                    ProfileStat(localizeNumber(reader.dailyGoalMinutes, lang), tr(lang, "هدف (دقیقه)", "Goal (min)"), c.rgbG, Modifier.weight(1f))
                    ProfileStat(localizeNumber(reader.booksFinishedCount, lang), tr(lang, "تمام‌شده", "Finished"), c.rgbB, Modifier.weight(1f))
                }

                if (!feedback.isNullOrBlank()) {
                    Text(feedback!!, style = MaterialTheme.typography.labelMedium, color = c.accentMintText)
                }

                if (isAuthenticated) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { editing = !editing },
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, c.border),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Icon(Icons.Outlined.Edit, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (editing) tr(lang, "بستن ویرایش", "Cancel") else tr(lang, "ویرایش پروفایل", "Edit profile"))
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, c.rgbR.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = c.accentCoralText),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("profile_signout_btn"),
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.Logout, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(tr(lang, "خروج", "Sign out"))
                        }
                    }

                    if (editing && profileRecord != null && authUser != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = editName,
                                onValueChange = { editName = it.take(SupabaseAuthService.DISPLAY_NAME_MAX) },
                                label = { Text(tr(lang, "نام نمایشی", "Display name")) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = c.rgbB, unfocusedBorderColor = c.border,
                                    focusedTextColor = c.text, unfocusedTextColor = c.text,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = editBio,
                                onValueChange = { editBio = it.take(SupabaseAuthService.BIO_MAX) },
                                label = { Text(tr(lang, "بیوگرافی کوتاه", "Short bio")) },
                                maxLines = 2,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = c.rgbB, unfocusedBorderColor = c.border,
                                    focusedTextColor = c.text, unfocusedTextColor = c.text,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                SupabaseAuthService.ALLOWED_PALETTES.forEach { pal ->
                                    val spec = paletteSpec(pal)
                                    val sel = pal == editPalette
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(spec.from, spec.accent)))
                                            .border(if (sel) 2.5.dp else 1.dp, if (sel) c.text else c.border, CircleShape)
                                            .clickable { editPalette = pal },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (sel) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Button(
                                onClick = {
                                    saving = true
                                    feedback = null
                                    scope.launch {
                                        runCatching {
                                            SupabaseAuthService.updateExistingProfile(
                                                userId = authUser.id,
                                                currentUsername = profileRecord.username,
                                                displayName = editName,
                                                username = profileRecord.username,
                                                avatarPalette = editPalette,
                                                bio = editBio,
                                                preferredLanguage = lang,
                                                dailyGoalMinutes = profileRecord.dailyGoalMinutes,
                                            )
                                        }.onSuccess { updated ->
                                            onProfileUpdated(updated)
                                            editing = false
                                            feedback = tr(lang, "پروفایل در Supabase ذخیره شد.", "Saved to Supabase.")
                                        }.onFailure {
                                            feedback = SupabaseAuthService.mapError(it, lang)
                                        }
                                        saving = false
                                    }
                                },
                                enabled = !saving,
                                colors = ButtonDefaults.buttonColors(containerColor = c.accentMint, contentColor = c.accentMintInk),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            ) {
                                if (saving) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = c.accentMintInk)
                                else Text(tr(lang, "ذخیرهٔ تغییرات در Supabase", "Save to Supabase"))
                            }
                        }
                    }
                } else {
                    Button(
                        onClick = { onOpenAuth(AuthMode.LOGIN) },
                        colors = ButtonDefaults.buttonColors(containerColor = c.accentBlue, contentColor = c.accentBlueInk),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("profile_signin_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Login, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(tr(lang, "ورود یا ثبت‌نام با Supabase / گوگل", "Sign in with Supabase / Google"))
                    }
                }
            }
        }

        // Theme & Language Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(c.surface)
                    .border(1.dp, c.border, RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(tr(lang, "ظاهر و زبان", "Appearance & Language"), style = MaterialTheme.typography.titleLarge, color = c.text)

                Text(tr(lang, "تم برنامه", "App theme"), style = MaterialTheme.typography.labelLarge, color = c.textMuted)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple(ThemeMode.DARK, tr(lang, "تیره", "Dark"), Icons.Outlined.DarkMode),
                        Triple(ThemeMode.LIGHT, tr(lang, "روشن", "Light"), Icons.Outlined.LightMode),
                        Triple(ThemeMode.SYSTEM, tr(lang, "سیستم", "System"), Icons.Outlined.SettingsBrightness),
                    ).forEach { (mode, label, icon) ->
                        val sel = prefs.theme == mode
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (sel) c.accentBlueSoft else c.surfaceElevated)
                                .border(1.dp, if (sel) c.rgbB else c.border, RoundedCornerShape(12.dp))
                                .clickable { onUpdatePrefs { it.copy(theme = mode) } }
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(icon, null, tint = if (sel) c.accentBlueText else c.textMuted, modifier = Modifier.size(18.dp))
                            Text(label, style = MaterialTheme.typography.labelMedium, color = if (sel) c.accentBlueText else c.text)
                        }
                    }
                }

                Text(tr(lang, "زبان و جهت صفحه", "Language & direction"), style = MaterialTheme.typography.labelLarge, color = c.textMuted)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        LanguageCode.FA to "فارسی (RTL)",
                        LanguageCode.EN to "English (LTR)",
                    ).forEach { (code, lbl) ->
                        val sel = prefs.language == code
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (sel) c.accentMintSoft else c.surfaceElevated)
                                .border(1.dp, if (sel) c.rgbG else c.border, RoundedCornerShape(12.dp))
                                .clickable { onUpdatePrefs { it.copy(language = code) } }
                                .testTag("lang_btn_${code.code}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(lbl, style = MaterialTheme.typography.labelLarge, color = if (sel) c.accentMintText else c.text)
                        }
                    }
                }
            }
        }

        // Accessibility & State Lab
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(c.surface)
                    .border(1.dp, c.border, RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(tr(lang, "دسترس‌پذیری و آزمایش حالت‌ها", "Accessibility & State Lab"), style = MaterialTheme.typography.titleLarge, color = c.text)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(tr(lang, "مقیاس اندازهٔ متن", "Text scale"), style = MaterialTheme.typography.bodyMedium, color = c.text)
                    Text("${formatDecimal(prefs.fontScale.toDouble(), lang)}×", style = MaterialTheme.typography.labelLarge, color = c.accentBlueText)
                }
                Slider(
                    value = prefs.fontScale,
                    onValueChange = { scale -> onUpdatePrefs { it.copy(fontScale = scale) } },
                    valueRange = 0.9f..1.35f,
                    colors = SliderDefaults.colors(thumbColor = c.rgbB, activeTrackColor = c.rgbB, inactiveTrackColor = c.border),
                )

                ToggleRow(
                    label = tr(lang, "کاهش حرکت و انیمیشن", "Reduce motion"),
                    checked = prefs.reducedMotion,
                    onCheckedChange = { checked -> onUpdatePrefs { it.copy(reducedMotion = checked) } },
                )
                ToggleRow(
                    label = tr(lang, "شبیه‌سازی حالت آفلاین", "Simulate offline mode"),
                    checked = prefs.simulatedOffline,
                    onCheckedChange = { checked -> onUpdatePrefs { it.copy(simulatedOffline = checked) } },
                )
                ToggleRow(
                    label = tr(lang, "شبیه‌سازی خطای بارگذاری", "Simulate load error"),
                    checked = prefs.simulatedError,
                    onCheckedChange = { checked -> onUpdatePrefs { it.copy(simulatedError = checked) } },
                )

                OutlinedButton(
                    onClick = onResetAll,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, c.border),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Outlined.Refresh, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr(lang, "بازنشانی تنظیمات محلی", "Reset local preferences"))
                }
            }
        }

        // RGB Design System Preview
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(c.surface)
                    .border(1.dp, c.border, RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(tr(lang, "مرجع بصری RGB Library", "RGB Library Design System"), style = MaterialTheme.typography.titleLarge, color = c.text)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SwatchBox("R #FF5C77", c.rgbR, Modifier.weight(1f))
                    SwatchBox("G #2EE59D", c.rgbG, Modifier.weight(1f))
                    SwatchBox("B #4DA3FF", c.rgbB, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        Triple(CoverMotif.WAVES, CoverPaletteKey.INDIGO_AMBER, tr(lang, "موج", "Waves")),
                        Triple(CoverMotif.ASTROLABE, CoverPaletteKey.COBALT_SAND, tr(lang, "اسطرلاب", "Astrolabe")),
                        Triple(CoverMotif.ARCHES, CoverPaletteKey.FOREST_PEARL, tr(lang, "رواق", "Arches")),
                        Triple(CoverMotif.FOLIOS, CoverPaletteKey.PLUM_CORAL, tr(lang, "دفتر", "Folios")),
                    ).forEach { (motif, pal, title) ->
                        Box(modifier = Modifier.weight(1f)) {
                            ProceduralCover(title = title, motif = motif, palette = pal, size = CoverSize.SM)
                        }
                    }
                }
                Text(
                    text = "${tr(lang, "شناسهٔ پکیج", "Package ID")}: $APP_PACKAGE_ID",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textSubtle,
                )
            }
        }
    }
}

@Composable
private fun ProfileStat(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    val c = RgbTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceElevated)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = c.textMuted, maxLines = 1)
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val c = RgbTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = c.text, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = c.accentMintInk,
                checkedTrackColor = c.rgbG,
            ),
        )
    }
}

@Composable
private fun SwatchBox(label: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(color),
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = RgbTheme.colors.textMuted)
    }
}
