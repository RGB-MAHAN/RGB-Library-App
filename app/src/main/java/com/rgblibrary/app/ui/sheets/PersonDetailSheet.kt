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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import com.rgblibrary.app.core.i18n.localizeNumber
import com.rgblibrary.app.core.i18n.roleLabel
import com.rgblibrary.app.core.i18n.tr
import com.rgblibrary.app.core.theme.RgbTheme
import com.rgblibrary.app.domain.model.AudioSeries
import com.rgblibrary.app.domain.model.Book
import com.rgblibrary.app.domain.model.LanguageCode
import com.rgblibrary.app.domain.model.Person

@Composable
fun PersonDetailSheet(
    person: Person,
    allBooks: List<Book>,
    allSeries: List<AudioSeries>,
    lang: LanguageCode,
    onSelectBook: (Book) -> Unit,
    onSelectSeries: (AudioSeries) -> Unit,
    onClose: () -> Unit,
) {
    val c = RgbTheme.colors
    val linkedBooks = remember(allBooks, person.id, person.featuredBookIds) {
        allBooks.filter {
            it.id in person.featuredBookIds ||
                it.authorId == person.id ||
                it.translatorId == person.id ||
                it.narratorId == person.id
        }
    }
    val linkedSeries = remember(allSeries, person.id, person.featuredSeriesIds) {
        allSeries.filter {
            it.id in person.featuredSeriesIds ||
                it.hostId == person.id ||
                it.narratorId == person.id ||
                person.id in it.guestIds
        }
    }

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
                IconButton(onClick = onClose, modifier = Modifier.testTag("person_detail_close_btn")) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = tr(lang, "بازگشت", "Back"),
                        tint = c.text,
                    )
                }
                Text(
                    text = tr(lang, "پروفایل پدیدآورنده", "Creator profile"),
                    style = MaterialTheme.typography.titleMedium,
                    color = c.text,
                )
            }
            HorizontalDivider(color = c.border)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Header card
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(c.surface)
                            .border(1.dp, c.border, RoundedCornerShape(20.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AvatarMonogram(
                            initials = person.initials.get(lang),
                            palette = person.avatarPalette,
                            accentColor = person.accentColor,
                            size = 76.dp,
                        )
                        Text(
                            text = person.name.get(lang),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = c.text,
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            person.roles.forEach { role ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(c.accentBlueSoft)
                                        .border(1.dp, person.accentColor.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                ) {
                                    Text(
                                        text = roleLabel(role, lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = c.accentBlueText,
                                    )
                                }
                            }
                        }
                        Text(
                            text = person.bio.get(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textMuted,
                        )
                    }
                }

                // Linked Books
                if (linkedBooks.isNotEmpty()) {
                    item {
                        Text(
                            text = "${tr(lang, "کتاب‌های مرتبط", "Linked books")} · ${localizeNumber(linkedBooks.size, lang)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = c.text,
                        )
                    }
                    items(linkedBooks, key = { "pb-${it.id}" }) { book ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(c.surface)
                                .border(1.dp, c.border, RoundedCornerShape(14.dp))
                                .clickable { onSelectBook(book) }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ProceduralCover(
                                title = book.title.get(lang),
                                motif = book.coverMotif,
                                palette = book.coverPalette,
                                size = CoverSize.SM,
                                modifier = Modifier.width(56.dp),
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(book.title.get(lang), style = MaterialTheme.typography.titleSmall, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(book.genreLabel.get(lang), style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                                AccessLabel(tier = book.accessTier, lang = lang)
                            }
                        }
                    }
                }

                // Linked Audio Series
                if (linkedSeries.isNotEmpty()) {
                    item {
                        Text(
                            text = "${tr(lang, "مجموعه‌های صوتی", "Audio series")} · ${localizeNumber(linkedSeries.size, lang)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = c.text,
                        )
                    }
                    items(linkedSeries, key = { "ps-${it.id}" }) { ser ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(c.surface)
                                .border(1.dp, c.border, RoundedCornerShape(14.dp))
                                .clickable { onSelectSeries(ser) }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ProceduralCover(
                                title = ser.title.get(lang),
                                motif = ser.coverMotif,
                                palette = ser.coverPalette,
                                size = CoverSize.SM,
                                modifier = Modifier.width(56.dp),
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(ser.title.get(lang), style = MaterialTheme.typography.titleSmall, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = "${localizeNumber(ser.episodeCount, lang)} ${tr(lang, "قسمت", "episodes")} · ${formatDuration(ser.totalDurationSec, lang)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.textMuted,
                                )
                                AccessLabel(tier = ser.accessTier, lang = lang)
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}
