package com.rgblibrary.app.ui.audio

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Nightlight
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.rgblibrary.app.core.design.CoverSize
import com.rgblibrary.app.core.design.ProceduralCover
import com.rgblibrary.app.core.design.RgbHairline
import com.rgblibrary.app.core.design.SpeakerWave
import com.rgblibrary.app.core.i18n.formatClock
import com.rgblibrary.app.core.i18n.localizeNumber
import com.rgblibrary.app.core.i18n.tr
import com.rgblibrary.app.core.theme.IbmPlexMonoFamily
import com.rgblibrary.app.core.theme.RgbTheme
import com.rgblibrary.app.domain.model.AudioSeries
import com.rgblibrary.app.domain.model.Episode
import com.rgblibrary.app.domain.model.LanguageCode
import com.rgblibrary.app.domain.model.Person
import com.rgblibrary.app.domain.model.SleepTimerOption
import com.rgblibrary.app.domain.model.TranscriptSegment
import kotlin.math.ceil
import kotlin.math.max

private val SPEEDS = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 2.5f, 3.0f)

@Composable
fun FullPlayerSheet(
    episode: Episode,
    series: AudioSeries,
    segments: List<TranscriptSegment>,
    peopleById: Map<String, Person>,
    allSeriesById: Map<String, AudioSeries>,
    queue: List<Episode>,
    isPlaying: Boolean,
    currentTimeSec: Int,
    speed: Float,
    volume: Float,
    sleepTimer: SleepTimerOption,
    sleepRemainingSec: Int?,
    smartRewindNotice: Boolean,
    lang: LanguageCode,
    onTogglePlay: () -> Unit,
    onSeek: (Int) -> Unit,
    onSkip: (Int) -> Unit,
    onChangeSpeed: (Float) -> Unit,
    onChangeVolume: (Float) -> Unit,
    onChangeSleepTimer: (SleepTimerOption) -> Unit,
    onBookmarkNow: () -> Unit,
    onPlayQueueItem: (Episode) -> Unit,
    onMoveQueueItem: (Int, Int) -> Unit,
    onRemoveQueueItem: (String) -> Unit,
    onClose: () -> Unit,
) {
    val c = RgbTheme.colors
    var drivingMode by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }
    var bookmarkSaved by remember(episode.id) { mutableStateOf(false) }
    var activeSpeakerId by remember(episode.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(bookmarkSaved) {
        if (bookmarkSaved) {
            delay(2200)
            bookmarkSaved = false
        }
    }

    BackHandler {
        if (drivingMode) drivingMode = false else onClose()
    }

    if (drivingMode) {
        DrivingModeView(
            episode = episode,
            series = series,
            isPlaying = isPlaying,
            currentTimeSec = currentTimeSec,
            lang = lang,
            onTogglePlay = onTogglePlay,
            onSkip = onSkip,
            onExit = { drivingMode = false },
        )
        return
    }

    val activeSegment = segments.firstOrNull { currentTimeSec in it.startSec until it.endSec }
    val activeSpeaker = activeSegment?.let { peopleById[it.speakerId] }
    val chapterCount = max(1, episode.chapterCount)
    val chapterLen = ceil(episode.durationSec.toDouble() / chapterCount).toInt().coerceAtLeast(1)

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg),
        color = c.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            RgbHairline()

            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("full_player_close_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = tr(lang, "بستن پخش‌کننده", "Minimize player"),
                        tint = c.textMuted,
                    )
                }

                Text(
                    text = series.title.get(lang),
                    style = MaterialTheme.typography.labelLarge,
                    color = c.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    textAlign = TextAlign.Center,
                )

                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, c.border, RoundedCornerShape(12.dp))
                        .clickable { drivingMode = true }
                        .padding(horizontal = 12.dp)
                        .testTag("driving_mode_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Outlined.DirectionsCar, contentDescription = null, tint = c.accentBlueText, modifier = Modifier.size(18.dp))
                    Text(
                        text = tr(lang, "رانندگی", "Drive"),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = c.text,
                    )
                }
            }

            HorizontalDivider(color = c.border)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Hero info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.width(108.dp)) {
                        ProceduralCover(
                            title = series.title.get(lang),
                            motif = series.coverMotif,
                            palette = series.coverPalette,
                            size = CoverSize.MD,
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = episode.title.get(lang),
                            style = MaterialTheme.typography.headlineSmall,
                            color = c.text,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (activeSpeaker != null) {
                            Text(
                                text = activeSpeaker.name.get(lang),
                                style = MaterialTheme.typography.labelLarge,
                                color = activeSpeaker.accentColor,
                            )
                        }
                        Text(
                            text = tr(
                                lang,
                                "پخش استودیویی آفلاین هماهنگ با گوینده",
                                "Offline speaker-reactive studio audio bed",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textSubtle,
                        )
                        if (smartRewindNotice) {
                            Text(
                                text = tr(lang, "عقب‌گرد کوتاه برای یادآوری بافت اعمال شد.", "Smart rewind applied."),
                                style = MaterialTheme.typography.labelMedium,
                                color = c.accentMintText,
                            )
                        }
                    }
                }

                // SpeakerWave Seekbar or standard Slider
                if (segments.isNotEmpty()) {
                    SpeakerWave(
                        segments = segments,
                        peopleById = peopleById,
                        totalDurationSec = episode.durationSec,
                        lang = lang,
                        activeSpeakerId = activeSpeakerId,
                        onSelectSpeaker = { activeSpeakerId = it },
                        allLabel = tr(lang, "همهٔ گویندگان", "All speakers"),
                        currentTimeSec = currentTimeSec,
                        onSeekSec = onSeek,
                        showLegend = false,
                    )
                } else {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Column {
                            Slider(
                                value = currentTimeSec.toFloat().coerceIn(0f, episode.durationSec.toFloat().coerceAtLeast(1f)),
                                onValueChange = { onSeek(it.toInt()) },
                                valueRange = 0f..episode.durationSec.toFloat().coerceAtLeast(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = c.rgbB,
                                    activeTrackColor = c.rgbB,
                                    inactiveTrackColor = c.border,
                                ),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = formatClock(currentTimeSec, lang),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = IbmPlexMonoFamily),
                                    color = c.textMuted,
                                )
                                Text(
                                    text = "-${formatClock(max(0, episode.durationSec - currentTimeSec), lang)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = IbmPlexMonoFamily),
                                    color = c.textMuted,
                                )
                            }
                        }
                    }
                }

                // Transport buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { onSkip(-15) },
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(c.surfaceElevated)
                            .border(1.dp, c.border, CircleShape)
                            .testTag("player_skip_back_15"),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.FastRewind, contentDescription = tr(lang, "۱۵ ثانیه عقب", "Back 15s"), tint = c.text, modifier = Modifier.size(22.dp))
                            Text(
                                text = localizeNumber(15, lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textMuted,
                            )
                        }
                    }

                    Spacer(Modifier.width(24.dp))

                    IconButton(
                        onClick = onTogglePlay,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(c.accentBlue)
                            .testTag("player_toggle_play"),
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) tr(lang, "توقف", "Pause") else tr(lang, "پخش", "Play"),
                            tint = c.accentBlueInk,
                            modifier = Modifier.size(36.dp),
                        )
                    }

                    Spacer(Modifier.width(24.dp))

                    IconButton(
                        onClick = { onSkip(15) },
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(c.surfaceElevated)
                            .border(1.dp, c.border, CircleShape)
                            .testTag("player_skip_fwd_15"),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.FastForward, contentDescription = tr(lang, "۱۵ ثانیه جلو", "Forward 15s"), tint = c.text, modifier = Modifier.size(22.dp))
                            Text(
                                text = localizeNumber(15, lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textMuted,
                            )
                        }
                    }
                }

                // Controls card: Speed, Volume, Sleep Timer, Bookmark, Queue
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(c.surfaceElevated)
                        .border(1.dp, c.border, RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Speed chips
                    Text(tr(lang, "سرعت پخش", "Playback speed"), style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SPEEDS.forEach { s ->
                            val selected = kotlin.math.abs(speed - s) < 0.01f
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) c.accentBlue else c.surface)
                                    .border(1.dp, if (selected) Color.Transparent else c.border, RoundedCornerShape(10.dp))
                                    .clickable { onChangeSpeed(s) }
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${localizeNumber(if (s % 1f == 0f) s.toInt() else s, lang)}×",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (selected) c.accentBlueInk else c.text,
                                )
                            }
                        }
                    }

                    // Volume
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(onClick = { onChangeVolume(if (volume > 0f) 0f else 0.7f) }) {
                                Icon(
                                    if (volume <= 0f) Icons.Outlined.VolumeOff else Icons.Outlined.VolumeUp,
                                    contentDescription = tr(lang, "صدا", "Volume"),
                                    tint = c.textMuted,
                                )
                            }
                            Slider(
                                value = volume,
                                onValueChange = onChangeVolume,
                                modifier = Modifier.weight(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = c.rgbG,
                                    activeTrackColor = c.rgbG,
                                    inactiveTrackColor = c.border,
                                ),
                            )
                        }
                    }

                    // Sleep timer chips
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Nightlight, contentDescription = null, tint = c.accentMintText, modifier = Modifier.size(16.dp))
                        Text(tr(lang, "تایمر خواب", "Sleep timer"), style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                        if (sleepRemainingSec != null) {
                            Text(
                                text = "(${formatClock(sleepRemainingSec, lang)})",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = IbmPlexMonoFamily),
                                color = c.accentMintText,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SleepTimerOption.entries.forEach { opt ->
                            val selected = opt == sleepTimer
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) c.accentMintSoft else c.surface)
                                    .border(1.dp, if (selected) c.rgbG else c.border, RoundedCornerShape(10.dp))
                                    .clickable { onChangeSleepTimer(opt) }
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (lang == LanguageCode.FA) opt.labelFa else opt.labelEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) c.accentMintText else c.text,
                                )
                            }
                        }
                    }

                    // Bookmark & Queue buttons
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.surface)
                                .border(1.dp, if (bookmarkSaved) c.rgbG else c.border, RoundedCornerShape(12.dp))
                                .clickable {
                                    onBookmarkNow()
                                    bookmarkSaved = true
                                }
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, tint = c.rgbR, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (bookmarkSaved) tr(lang, "نشانک ذخیره شد", "Saved") else tr(lang, "نشانک این لحظه", "Bookmark"),
                                style = MaterialTheme.typography.labelMedium,
                                color = c.text,
                            )
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (showQueue) c.accentBlueSoft else c.surface)
                                .border(1.dp, if (showQueue) c.rgbB else c.border, RoundedCornerShape(12.dp))
                                .clickable { showQueue = !showQueue }
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = null, tint = c.accentBlueText, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${tr(lang, "صف پخش", "Queue")} (${localizeNumber(queue.size, lang)})",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (showQueue) c.accentBlueText else c.text,
                            )
                        }
                    }
                }

                // Queue panel
                if (showQueue) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(tr(lang, "صف پخش", "Up next queue"), style = MaterialTheme.typography.titleMedium, color = c.text)
                        queue.forEachIndexed { idx, item ->
                            val itemSeries = allSeriesById[item.seriesId]
                            val isCurrent = item.id == episode.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isCurrent) c.accentBlueSoft else c.surfaceElevated)
                                    .border(1.dp, if (isCurrent) c.rgbB else c.border, RoundedCornerShape(12.dp))
                                    .clickable { onPlayQueueItem(item) }
                                    .padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title.get(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isCurrent) c.accentBlueText else c.text,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (itemSeries != null) {
                                        Text(
                                            text = itemSeries.title.get(lang),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = c.textSubtle,
                                            maxLines = 1,
                                        )
                                    }
                                }
                                IconButton(onClick = { onMoveQueueItem(idx, -1) }, enabled = idx > 0) {
                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = tr(lang, "بالا", "Up"), tint = if (idx > 0) c.textMuted else c.border, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onMoveQueueItem(idx, 1) }, enabled = idx < queue.lastIndex) {
                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = tr(lang, "پایین", "Down"), tint = if (idx < queue.lastIndex) c.textMuted else c.border, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onRemoveQueueItem(item.id) }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = tr(lang, "حذف", "Remove"), tint = c.accentCoralText, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                // Chapters jump grid
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tr(lang, "فصل‌ها", "Chapters"), style = MaterialTheme.typography.titleMedium, color = c.text)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        for (idx in 0 until chapterCount) {
                            val startSec = idx * chapterLen
                            val endSec = minOf(episode.durationSec, (idx + 1) * chapterLen)
                            val isCurrent = currentTimeSec in startSec until endSec
                            Column(
                                modifier = Modifier
                                    .width(96.dp)
                                    .heightIn(min = 56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isCurrent) c.accentBlueSoft else c.surfaceElevated)
                                    .border(1.dp, if (isCurrent) c.rgbB else c.border, RoundedCornerShape(12.dp))
                                    .clickable { onSeek(startSec) }
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "${tr(lang, "فصل", "Ch")} ${localizeNumber(idx + 1, lang)}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isCurrent) c.accentBlueText else c.text,
                                )
                                Text(
                                    text = formatClock(startSec, lang),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = IbmPlexMonoFamily),
                                    color = c.textMuted,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrivingModeView(
    episode: Episode,
    series: AudioSeries,
    isPlaying: Boolean,
    currentTimeSec: Int,
    lang: LanguageCode,
    onTogglePlay: () -> Unit,
    onSkip: (Int) -> Unit,
    onExit: () -> Unit,
) {
    val c = RgbTheme.colors
    Surface(modifier = Modifier.fillMaxSize(), color = c.bg) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = tr(lang, "حالت رانندگی", "Driving Mode"),
                    style = MaterialTheme.typography.titleMedium,
                    color = c.accentBlueText,
                )
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(c.surface)
                        .border(1.dp, c.border, RoundedCornerShape(14.dp))
                        .clickable { onExit() }
                        .padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = tr(lang, "خروج", "Exit"),
                        style = MaterialTheme.typography.labelLarge,
                        color = c.text,
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = episode.title.get(lang),
                    style = MaterialTheme.typography.headlineLarge,
                    color = c.text,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = series.title.get(lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textMuted,
                    textAlign = TextAlign.Center,
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = formatClock(currentTimeSec, lang),
                        style = MaterialTheme.typography.displayLarge.copy(fontFamily = IbmPlexMonoFamily),
                        color = c.accentMintText,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(116.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(c.surface)
                        .border(1.5.dp, c.border, RoundedCornerShape(26.dp))
                        .clickable { onSkip(-15) }
                        .testTag("driving_back_15"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.FastRewind, contentDescription = null, tint = c.text, modifier = Modifier.size(34.dp))
                        Text("-${localizeNumber(15, lang)}s", style = MaterialTheme.typography.titleMedium, color = c.text)
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(116.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(c.accentBlue)
                        .clickable { onTogglePlay() }
                        .testTag("driving_play_pause"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) tr(lang, "توقف", "Pause") else tr(lang, "پخش", "Play"),
                        tint = c.accentBlueInk,
                        modifier = Modifier.size(52.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(116.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(c.surface)
                        .border(1.5.dp, c.border, RoundedCornerShape(26.dp))
                        .clickable { onSkip(15) }
                        .testTag("driving_fwd_15"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.FastForward, contentDescription = null, tint = c.text, modifier = Modifier.size(34.dp))
                        Text("+${localizeNumber(15, lang)}s", style = MaterialTheme.typography.titleMedium, color = c.text)
                    }
                }
            }
        }
    }
}
