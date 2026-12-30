package com.rgblibrary.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rgblibrary.app.core.design.AccessLabel
import com.rgblibrary.app.core.design.AvatarMonogram
import com.rgblibrary.app.core.design.CoverSize
import com.rgblibrary.app.core.design.ProceduralCover
import com.rgblibrary.app.core.design.SpeakerWave
import com.rgblibrary.app.core.i18n.formatClock
import com.rgblibrary.app.core.i18n.formatDuration
import com.rgblibrary.app.core.i18n.localizeNumber
import com.rgblibrary.app.core.i18n.normalizePersianText
import com.rgblibrary.app.core.i18n.tr
import com.rgblibrary.app.core.theme.IbmPlexMonoFamily
import com.rgblibrary.app.core.theme.RgbTheme
import com.rgblibrary.app.data.mock.SeedCatalog
import com.rgblibrary.app.domain.model.AudioSeries
import com.rgblibrary.app.domain.model.Entitlement
import com.rgblibrary.app.domain.model.Episode
import com.rgblibrary.app.domain.model.LanguageCode
import com.rgblibrary.app.domain.model.Person
import com.rgblibrary.app.domain.policy.AccessPolicy

@Composable
fun PodcastsScreen(
    series: List<AudioSeries>,
    episodes: List<Episode>,
    peopleById: Map<String, Person>,
    entitlement: Entitlement,
    activeEpisodeId: String?,
    isPlaying: Boolean,
    currentTimeSec: Int,
    lang: LanguageCode,
    onSelectSeries: (AudioSeries) -> Unit,
    onSelectPerson: (Person) -> Unit,
    onPlayEpisode: (Episode, Int?) -> Unit,
    onTogglePlay: () -> Unit,
    onSaveClipNote: (episodeId: String, timestampSec: Int, excerpt: String, body: String) -> Unit,
) {
    val c = RgbTheme.colors
    val clipboard = LocalClipboardManager.current

    var selectedWaveSeriesId by remember { mutableStateOf(series.firstOrNull()?.id ?: "ser-001") }
    var activeSpeakerId by remember { mutableStateOf<String?>(null) }
    var transcriptQuery by remember { mutableStateOf("") }
    var clipSegmentId by remember { mutableStateOf<String?>(null) }
    var clipBody by remember { mutableStateOf("") }
    var clipSavedId by remember { mutableStateOf<String?>(null) }
    var copiedId by remember { mutableStateOf<String?>(null) }

    val waveSeries = series.firstOrNull { it.id == selectedWaveSeriesId } ?: series.firstOrNull()
    val waveEpisode = remember(episodes, selectedWaveSeriesId) {
        episodes.firstOrNull { it.seriesId == selectedWaveSeriesId && it.number == 1 }
            ?: episodes.firstOrNull { it.seriesId == selectedWaveSeriesId }
    }
    val waveSegments = SeedCatalog.transcriptsBySeries[selectedWaveSeriesId].orEmpty()
    val isWaveEpPlaying = waveEpisode != null && activeEpisodeId == waveEpisode.id
    val totalWaveSec = waveEpisode?.durationSec ?: (waveSegments.maxOfOrNull { it.endSec } ?: 720)

    val filteredSegments = remember(waveSegments, activeSpeakerId, transcriptQuery) {
        val q = normalizePersianText(transcriptQuery)
        waveSegments.filter { seg ->
            if (activeSpeakerId != null && seg.speakerId != activeSpeakerId) return@filter false
            if (q.isNotEmpty() && !normalizePersianText("${seg.text.fa} ${seg.text.en}").contains(q)) return@filter false
            true
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(tr(lang, "استودیو پادکست", "Podcast Studio"), style = MaterialTheme.typography.headlineLarge, color = c.text)
                Text(
                    tr(lang, "مجموعه‌های صوتی مرتبط با کتاب‌ها همراه با موج گفت‌وگو و متن همگام‌شده.", "Audio series linked to books with speaker waves and synced transcripts."),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                )
            }
        }

        items(series, key = { it.id }) { ser ->
            val host = peopleById[ser.hostId]
            val firstEp = episodes.firstOrNull { it.seriesId == ser.id && it.number == 1 }
            val isWaveActive = ser.id == selectedWaveSeriesId
            val isCurrent = firstEp != null && activeEpisodeId == firstEp.id
            val decision = firstEp?.let { AccessPolicy.evaluate(it.accessTier, entitlement) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(c.surface.copy(alpha = 0.95f))
                    .border(1.dp, if (isWaveActive) c.rgbG else c.border, RoundedCornerShape(20.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectSeries(ser) },
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(modifier = Modifier.width(74.dp)) {
                        ProceduralCover(title = ser.title.get(lang), motif = ser.coverMotif, palette = ser.coverPalette, size = CoverSize.SM)
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(ser.title.get(lang), style = MaterialTheme.typography.titleMedium, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(ser.description.get(lang), style = MaterialTheme.typography.bodySmall, color = c.textMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("${localizeNumber(ser.episodeCount, lang)} ${tr(lang, "قسمت", "episodes")}", style = MaterialTheme.typography.labelSmall, color = c.textSubtle)
                            Text("·", color = c.textSubtle)
                            Text(formatDuration(ser.totalDurationSec, lang), style = MaterialTheme.typography.labelSmall, color = c.textSubtle)
                        }
                    }
                }

                HorizontalDivider(color = c.border)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (host != null) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable { onSelectPerson(host) }
                                .padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AvatarMonogram(host.initials.get(lang), host.avatarPalette, host.accentColor, size = 30.dp)
                            Text(host.name.get(lang), style = MaterialTheme.typography.labelLarge, color = c.text)
                        }
                    }
                    AccessLabel(ser.accessTier, lang)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (firstEp != null) {
                        val allowed = decision?.allowed == true
                        Button(
                            onClick = {
                                if (!allowed) {
                                    onSelectSeries(ser)
                                } else if (isCurrent) {
                                    onTogglePlay()
                                } else {
                                    selectedWaveSeriesId = ser.id
                                    activeSpeakerId = null
                                    onPlayEpisode(firstEp, null)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (allowed) c.accentBlue else c.surfaceElevated,
                                contentColor = if (allowed) c.accentBlueInk else c.textMuted,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Icon(
                                imageVector = when {
                                    !allowed -> Icons.Outlined.Lock
                                    isCurrent && isPlaying -> Icons.Filled.Pause
                                    else -> Icons.Filled.PlayArrow
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (isCurrent && isPlaying) tr(lang, "توقف", "Pause") else tr(lang, "پخش قسمت", "Play"),
                                maxLines = 1,
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { onSelectSeries(ser) },
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, c.border),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = c.text),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(tr(lang, "قسمت‌ها", "Episodes"))
                    }

                    if (!SeedCatalog.transcriptsBySeries[ser.id].isNullOrEmpty()) {
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isWaveActive) c.accentMintSoft else c.surfaceElevated)
                                .border(1.dp, if (isWaveActive) c.rgbG else c.border, RoundedCornerShape(10.dp))
                                .clickable {
                                    selectedWaveSeriesId = ser.id
                                    activeSpeakerId = null
                                    clipSegmentId = null
                                    clipBody = ""
                                    clipSavedId = null
                                }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                tr(lang, "موج", "Wave"),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isWaveActive) c.accentMintText else c.textMuted,
                            )
                        }
                    }
                }
            }
        }

        // Synced Transcript Studio Card
        if (waveSegments.isNotEmpty() && waveSeries != null) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(c.surface.copy(alpha = 0.96f))
                        .border(1.dp, c.border, RoundedCornerShape(22.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${tr(lang, "Transcript همگام", "Synced Transcript")} — ${waveSeries.title.get(lang)}",
                            style = MaterialTheme.typography.titleLarge,
                            color = c.text,
                        )
                        Text(
                            tr(lang, "با لمس هر جمله یا موج، پخش به همان ثانیه می‌رود و می‌توانید نکتهٔ صوتی ذخیره کنید.", "Tap any line or wave bar to jump to that timestamp and clip dialogue notes."),
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted,
                        )
                    }

                    SpeakerWave(
                        segments = waveSegments,
                        peopleById = peopleById,
                        totalDurationSec = totalWaveSec,
                        lang = lang,
                        activeSpeakerId = activeSpeakerId,
                        onSelectSpeaker = { activeSpeakerId = it },
                        allLabel = tr(lang, "همهٔ گویندگان", "All speakers"),
                        currentTimeSec = if (isWaveEpPlaying) currentTimeSec else 0,
                        onSeekSec = waveEpisode?.let { ep -> { sec -> onPlayEpisode(ep, sec) } },
                    )

                    OutlinedTextField(
                        value = transcriptQuery,
                        onValueChange = { transcriptQuery = it },
                        placeholder = { Text(tr(lang, "جست‌وجو در متن Transcript…", "Search inside transcript…")) },
                        leadingIcon = { Icon(Icons.Outlined.Search, null, tint = c.textSubtle) },
                        trailingIcon = {
                            if (transcriptQuery.isNotEmpty()) {
                                IconButton(onClick = { transcriptQuery = "" }) {
                                    Icon(Icons.Outlined.Clear, tr(lang, "پاک کردن", "Clear"), tint = c.textMuted)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = c.rgbB,
                            unfocusedBorderColor = c.border,
                            focusedContainerColor = c.surfaceElevated,
                            unfocusedContainerColor = c.surfaceElevated,
                            focusedTextColor = c.text,
                            unfocusedTextColor = c.text,
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("transcript_search_input"),
                    )

                    filteredSegments.forEach { seg ->
                        val sp = peopleById[seg.speakerId]
                        val isSegActive = isWaveEpPlaying && currentTimeSec in seg.startSec until seg.endSec
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSegActive) c.accentBlueSoft else c.surfaceElevated.copy(alpha = 0.65f))
                                .border(1.dp, if (isSegActive) c.rgbB else c.borderSubtle, RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.clickable { sp?.let(onSelectPerson) },
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(sp?.accentColor ?: c.rgbG),
                                    )
                                    Text(sp?.name?.get(lang).orEmpty(), style = MaterialTheme.typography.labelLarge, color = c.text)
                                }
                                Text(
                                    text = "${formatClock(seg.startSec, lang)} – ${formatClock(seg.endSec, lang)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = IbmPlexMonoFamily),
                                    color = c.accentBlueText,
                                    modifier = Modifier.clickable { waveEpisode?.let { onPlayEpisode(it, seg.startSec) } },
                                )
                            }

                            Text(
                                text = seg.text.get(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.text,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { waveEpisode?.let { onPlayEpisode(it, seg.startSec) } },
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Row(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clickable {
                                            clipSegmentId = if (clipSegmentId == seg.id) null else seg.id
                                        },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Outlined.NoteAdd, null, tint = c.accentMintText, modifier = Modifier.size(16.dp))
                                    Text(tr(lang, "نکته‌برداری", "Clip note"), style = MaterialTheme.typography.labelMedium, color = c.accentMintText)
                                }

                                Row(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clickable {
                                            clipboard.setText(AnnotatedString(seg.text.get(lang)))
                                            copiedId = seg.id
                                        },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        if (copiedId == seg.id) Icons.Rounded.Check else Icons.Outlined.ContentCopy,
                                        null,
                                        tint = if (copiedId == seg.id) c.accentMintText else c.textMuted,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        if (copiedId == seg.id) tr(lang, "کپی شد", "Copied") else tr(lang, "کپی متن", "Copy"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (copiedId == seg.id) c.accentMintText else c.textMuted,
                                    )
                                }

                                if (clipSavedId == seg.id) {
                                    Text(tr(lang, "ذخیره شد!", "Saved!"), style = MaterialTheme.typography.labelMedium, color = c.accentMintText)
                                }
                            }

                            if (clipSegmentId == seg.id) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    OutlinedTextField(
                                        value = clipBody,
                                        onValueChange = { clipBody = it },
                                        placeholder = { Text(tr(lang, "یادداشت شما دربارهٔ این بخش…", "Your note for this timestamp…")) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = c.rgbG,
                                            unfocusedBorderColor = c.border,
                                            focusedContainerColor = c.surface,
                                            unfocusedContainerColor = c.surface,
                                            focusedTextColor = c.text,
                                            unfocusedTextColor = c.text,
                                        ),
                                        modifier = Modifier.weight(1f),
                                    )
                                    Button(
                                        onClick = {
                                            if (waveEpisode != null && clipBody.isNotBlank()) {
                                                onSaveClipNote(waveEpisode.id, seg.startSec, seg.text.get(lang), clipBody)
                                                clipBody = ""
                                                clipSegmentId = null
                                                clipSavedId = seg.id
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = c.accentMint, contentColor = c.accentMintInk),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    ) {
                                        Text(tr(lang, "ذخیره", "Save"))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
