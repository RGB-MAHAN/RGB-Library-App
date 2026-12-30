package com.rgblibrary.app.ui.sheets

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rgblibrary.app.core.design.AccessLabel
import com.rgblibrary.app.core.design.AvatarMonogram
import com.rgblibrary.app.core.design.CoverSize
import com.rgblibrary.app.core.design.ProceduralCover
import com.rgblibrary.app.core.design.RgbHairline
import com.rgblibrary.app.core.i18n.formatDuration
import com.rgblibrary.app.core.i18n.formatIsoDate
import com.rgblibrary.app.core.i18n.localizeNumber
import com.rgblibrary.app.core.i18n.tr
import com.rgblibrary.app.core.theme.RgbTheme
import com.rgblibrary.app.domain.model.AudioSeries
import com.rgblibrary.app.domain.model.Entitlement
import com.rgblibrary.app.domain.model.Episode
import com.rgblibrary.app.domain.model.LanguageCode
import com.rgblibrary.app.domain.model.Person
import com.rgblibrary.app.domain.policy.AccessPolicy

@Composable
fun SeriesDetailSheet(
    series: AudioSeries,
    episodes: List<Episode>,
    peopleById: Map<String, Person>,
    entitlement: Entitlement,
    activeEpisodeId: String?,
    isPlaying: Boolean,
    lang: LanguageCode,
    onPlayEpisode: (Episode) -> Unit,
    onTogglePlay: () -> Unit,
    onSelectPerson: (Person) -> Unit,
    onClose: () -> Unit,
) {
    val c = RgbTheme.colors
    val seriesEpisodes = remember(episodes, series.id) {
        episodes.filter { it.seriesId == series.id }.sortedBy { it.number }
    }
    val host = peopleById[series.hostId]
    val narrator = peopleById[series.narratorId]
    val guests = series.guestIds.mapNotNull { peopleById[it] }

    BackHandler { onClose() }

    Surface(modifier = Modifier.fillMaxSize(), color = c.bg) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            RgbHairline(height = 2.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.headerBg)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("series_detail_close_btn")) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = tr(lang, "بازگشت", "Back"),
                        tint = c.text,
                    )
                }
                Text(
                    text = tr(lang, "مجموعهٔ صوتی", "Audio series"),
                    style = MaterialTheme.typography.titleMedium,
                    color = c.text,
                )
            }
            HorizontalDivider(color = c.border)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Series hero card
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(c.surface)
                            .border(1.dp, c.border, RoundedCornerShape(20.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            ProceduralCover(
                                title = series.title.get(lang),
                                motif = series.coverMotif,
                                palette = series.coverPalette,
                                size = CoverSize.MD,
                                modifier = Modifier.width(96.dp),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                AccessLabel(tier = series.accessTier, lang = lang)
                                Text(
                                    text = series.title.get(lang),
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = c.text,
                                )
                                Text(
                                    text = "${localizeNumber(seriesEpisodes.size, lang)} ${tr(lang, "قسمت", "episodes")} · ${formatDuration(series.totalDurationSec, lang)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.textMuted,
                                )
                                Text(
                                    text = "${localizeNumber(series.followerCount, lang)} ${tr(lang, "دنبال‌کننده", "followers")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.accentMintText,
                                )
                            }
                        }

                        Text(series.description.get(lang), style = MaterialTheme.typography.bodyMedium, color = c.textMuted)

                        // Host / Narrator / Guests clickable chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOfNotNull(host, narrator).distinctBy { it.id }.plus(guests).distinctBy { it.id }.forEach { person ->
                                Row(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(c.surfaceElevated)
                                        .border(1.dp, c.border, RoundedCornerShape(14.dp))
                                        .clickable { onSelectPerson(person) }
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    AvatarMonogram(
                                        initials = person.initials.get(lang),
                                        palette = person.avatarPalette,
                                        accentColor = person.accentColor,
                                        size = 28.dp,
                                    )
                                    Text(
                                        text = person.name.get(lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = c.text,
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "${tr(lang, "فهرست اپیزودها", "Episodes")} · ${localizeNumber(seriesEpisodes.size, lang)}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = c.text,
                    )
                }

                items(seriesEpisodes, key = { it.id }) { ep ->
                    val decision = AccessPolicy.evaluate(ep.accessTier, entitlement)
                    val isCurrent = activeEpisodeId == ep.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isCurrent) c.accentBlueSoft else c.surface)
                            .border(1.dp, if (isCurrent) c.rgbB else c.border, RoundedCornerShape(16.dp))
                            .clickable {
                                if (isCurrent && decision.allowed) onTogglePlay()
                                else onPlayEpisode(ep)
                            }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        !decision.allowed -> c.accentCoralSoft
                                        isCurrent -> c.accentBlue
                                        else -> c.surfaceElevated
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = when {
                                    !decision.allowed -> Icons.Outlined.Lock
                                    isCurrent && isPlaying -> Icons.Filled.Pause
                                    else -> Icons.Filled.PlayArrow
                                },
                                contentDescription = if (isCurrent && isPlaying) tr(lang, "توقف", "Pause") else tr(lang, "پخش", "Play"),
                                tint = when {
                                    !decision.allowed -> c.accentCoralText
                                    isCurrent -> c.accentBlueInk
                                    else -> c.text
                                },
                            )
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${localizeNumber(ep.number, lang)}. ${ep.title.get(lang)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = c.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = ep.description.get(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AccessLabel(tier = ep.accessTier, lang = lang)
                                Text(
                                    text = "${formatDuration(ep.durationSec, lang)} · ${formatIsoDate(ep.publishedAt, lang)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.textSubtle,
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}
