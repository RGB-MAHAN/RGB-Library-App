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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rgblibrary.app.core.design.AccessLabel
import com.rgblibrary.app.core.design.CoverSize
import com.rgblibrary.app.core.design.ProceduralCover
import com.rgblibrary.app.core.design.RgbHairline
import com.rgblibrary.app.core.design.SpeakerWave
import com.rgblibrary.app.core.i18n.formatClock
import com.rgblibrary.app.core.i18n.formatDecimal
import com.rgblibrary.app.core.i18n.formatDuration
import com.rgblibrary.app.core.i18n.localizeNumber
import com.rgblibrary.app.core.i18n.tr
import com.rgblibrary.app.core.theme.IbmPlexMonoFamily
import com.rgblibrary.app.core.theme.RgbTheme
import com.rgblibrary.app.data.mock.SeedCatalog
import com.rgblibrary.app.domain.model.AccessTier
import com.rgblibrary.app.domain.model.AudioSeries
import com.rgblibrary.app.domain.model.Book
import com.rgblibrary.app.domain.model.Collection
import com.rgblibrary.app.domain.model.Episode
import com.rgblibrary.app.domain.model.GenreSummary
import com.rgblibrary.app.domain.model.LanguageCode
import com.rgblibrary.app.domain.model.Person
import com.rgblibrary.app.domain.model.Progress

@Composable
fun HomeScreen(
    books: List<Book>,
    series: List<AudioSeries>,
    episodes: List<Episode>,
    collections: List<Collection>,
    genres: List<GenreSummary>,
    progressList: List<Progress>,
    favoriteIds: List<String>,
    peopleById: Map<String, Person>,
    lang: LanguageCode,
    onOpenSearch: () -> Unit,
    onSelectBook: (Book) -> Unit,
    onSelectSeries: (AudioSeries) -> Unit,
    onNavigateGenre: (String) -> Unit,
    onNavigateDiscover: () -> Unit,
) {
    val c = RgbTheme.colors
    var activeSpeakerId by remember { mutableStateOf<String?>(null) }

    val heroBook = books.firstOrNull()
    val heroAuthor = heroBook?.let { peopleById[it.authorId] }
    val heroSeries = series.firstOrNull()

    val continueReading = remember(progressList, books) {
        progressList.filter { it.contentType == "book" }.mapNotNull { prg ->
            books.firstOrNull { it.id == prg.contentId }?.let { prg to it }
        }
    }
    val continueListening = remember(progressList, episodes, series) {
        progressList.filter { it.contentType == "episode" }.mapNotNull { prg ->
            val ep = episodes.firstOrNull { it.id == prg.contentId } ?: return@mapNotNull null
            val ser = series.firstOrNull { it.id == ep.seriesId } ?: return@mapNotNull null
            Triple(prg, ep, ser)
        }
    }
    val featuredTranscript = SeedCatalog.transcriptsBySeries["ser-001"].orEmpty()
    val activeSegment = if (activeSpeakerId != null) {
        featuredTranscript.firstOrNull { it.speakerId == activeSpeakerId }
    } else featuredTranscript.firstOrNull()

    val popularBooks = remember(books) {
        books.filter { it.isPopular }.sortedBy { it.popularityRank ?: 99 }
    }
    val editorPicks = remember(books) { books.filter { it.isEditorPick } }
    val freeBooks = remember(books) {
        books.filter { it.accessTier == AccessTier.FREE_INTRO || it.accessTier == AccessTier.FREE_CHAPTER }.take(6)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        // Quick search trigger
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(c.surface)
                    .border(1.dp, c.border, RoundedCornerShape(16.dp))
                    .clickable { onOpenSearch() }
                    .padding(horizontal = 16.dp)
                    .testTag("home_search_trigger"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Outlined.Search, contentDescription = null, tint = c.accentBlueText, modifier = Modifier.size(20.dp))
                Text(
                    text = tr(lang, "جست‌وجو در کتاب‌ها، قسمت‌ها، گویندگان و متن…", "Search books, episodes, speakers, transcripts…"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.textSubtle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Hero Showcase
        if (heroBook != null) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(c.surface.copy(alpha = 0.92f))
                        .border(1.dp, c.border, RoundedCornerShape(24.dp)),
                ) {
                    RgbHairline()
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = tr(lang, "گزیدهٔ سردبیر", "Editor's Pick"),
                                style = MaterialTheme.typography.labelLarge,
                                color = c.accentCoralText,
                            )
                            Text("·", color = c.textSubtle)
                            Text(heroBook.genreLabel.get(lang), style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                            Text("·", color = c.textSubtle)
                            Text(formatDuration(heroBook.audioDurationSec, lang), style = MaterialTheme.typography.labelMedium, color = c.textMuted)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Top) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = heroBook.title.get(lang),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = c.text,
                                )
                                Text(
                                    text = heroBook.shortIntro.get(lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = c.textMuted,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(heroAuthor?.name?.get(lang).orEmpty(), style = MaterialTheme.typography.labelLarge, color = c.text)
                                    AccessLabel(heroBook.accessTier, lang)
                                }
                            }
                            Box(modifier = Modifier.width(102.dp)) {
                                ProceduralCover(
                                    title = heroBook.title.get(lang),
                                    motif = heroBook.coverMotif,
                                    palette = heroBook.coverPalette,
                                    size = CoverSize.MD,
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onSelectBook(heroBook) },
                                colors = ButtonDefaults.buttonColors(containerColor = c.accentBlue, contentColor = c.accentBlueInk),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 48.dp).testTag("hero_inspect_btn"),
                            ) {
                                Text(tr(lang, "بررسی اثر", "Inspect edition"))
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            if (heroSeries != null) {
                                OutlinedButton(
                                    onClick = { onSelectSeries(heroSeries) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, c.border),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = c.text),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text(tr(lang, "مجموعه صوتی", "Audio series"))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Catalog stats row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatChip(localizeNumber(books.size, lang), tr(lang, "کتاب", "Books"), c.rgbB, Modifier.weight(1f))
                StatChip(localizeNumber(series.size, lang), tr(lang, "سری صوتی", "Series"), c.rgbG, Modifier.weight(1f))
                StatChip(localizeNumber(episodes.size, lang), tr(lang, "اپیزود", "Episodes"), c.rgbR, Modifier.weight(1f))
                StatChip(localizeNumber(peopleById.size, lang), tr(lang, "گوینده", "Creators"), c.warningAmber, Modifier.weight(1f))
            }
        }

        // Continue Reading & Listening
        if (continueReading.isNotEmpty() || continueListening.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(tr(lang, "ادامهٔ مطالعه و شنیدن", "Continue Reading & Listening"), style = MaterialTheme.typography.headlineSmall, color = c.text)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(continueReading, key = { it.first.id }) { (prg, book) ->
                            ContinueCard(
                                title = book.title.get(lang),
                                subtitle = "${localizeNumber(prg.percentComplete, lang)}% ${tr(lang, "تکمیل‌شده", "done")}",
                                progress = prg.percentComplete / 100f,
                                motif = book.coverMotif,
                                palette = book.coverPalette,
                                accentColor = c.rgbB,
                                onClick = { onSelectBook(book) },
                            )
                        }
                        items(continueListening, key = { it.first.id }) { (prg, ep, ser) ->
                            ContinueCard(
                                title = ep.title.get(lang),
                                subtitle = "${formatClock(prg.positionSecOrPage, lang)} · ${localizeNumber(prg.percentComplete, lang)}%",
                                progress = prg.percentComplete / 100f,
                                motif = ser.coverMotif,
                                palette = ser.coverPalette,
                                accentColor = c.rgbG,
                                onClick = { onSelectSeries(ser) },
                            )
                        }
                    }
                }
            }
        }

        // Speaker Wave Preview Card
        if (featuredTranscript.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(c.surface.copy(alpha = 0.94f))
                        .border(1.dp, c.border, RoundedCornerShape(22.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(tr(lang, "موج گوینده‌ها", "Speaker Wave"), style = MaterialTheme.typography.titleLarge, color = c.text)
                        Text(
                            tr(lang, "نوار زمانی همیشه در هر دو زبان از چپ به راست است.", "Timeline always runs left-to-right in both languages."),
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted,
                        )
                    }
                    SpeakerWave(
                        segments = featuredTranscript,
                        peopleById = peopleById,
                        totalDurationSec = featuredTranscript.maxOfOrNull { it.endSec } ?: 720,
                        lang = lang,
                        activeSpeakerId = activeSpeakerId,
                        onSelectSpeaker = { activeSpeakerId = it },
                        allLabel = tr(lang, "همه", "All"),
                        compact = true,
                    )
                    if (activeSegment != null) {
                        val sp = peopleById[activeSegment.speakerId]
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.surfaceElevated)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "${sp?.name?.get(lang).orEmpty()} · ${formatClock(activeSegment.startSec, lang)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = sp?.accentColor ?: c.accentMintText,
                            )
                            Text(activeSegment.text.get(lang), style = MaterialTheme.typography.bodySmall, color = c.text)
                        }
                    }
                }
            }
        }

        // Genres
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(tr(lang, "دسته‌ها", "Categories"), style = MaterialTheme.typography.headlineSmall, color = c.text)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(genres, key = { it.key }) { g ->
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.surface)
                                .border(1.dp, c.border, RoundedCornerShape(12.dp))
                                .clickable { onNavigateGenre(g.key) }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(g.label.get(lang), style = MaterialTheme.typography.labelLarge, color = c.text)
                            Text(
                                text = localizeNumber(g.count, lang),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = IbmPlexMonoFamily),
                                color = c.accentBlueText,
                            )
                        }
                    }
                }
            }
        }

        // Editor Picks Shelf
        item {
            BookShelfSection(
                title = tr(lang, "انتخاب‌های سردبیر", "Editor's Selection"),
                books = editorPicks,
                peopleById = peopleById,
                lang = lang,
                onSelectBook = onSelectBook,
                actionLabel = tr(lang, "مشاهده همه", "See all"),
                onAction = onNavigateDiscover,
            )
        }

        // Popular Ranked Shelf
        item {
            BookShelfSection(
                title = tr(lang, "محبوب‌ترین‌ها", "Most Popular"),
                books = popularBooks,
                peopleById = peopleById,
                lang = lang,
                showRank = true,
                onSelectBook = onSelectBook,
            )
        }

        // Free Editions
        item {
            BookShelfSection(
                title = tr(lang, "رایگان‌ها", "Free Editions"),
                books = freeBooks,
                peopleById = peopleById,
                lang = lang,
                onSelectBook = onSelectBook,
            )
        }

        // Collections
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(tr(lang, "مجموعه‌های موضوعی", "Curated Collections"), style = MaterialTheme.typography.headlineSmall, color = c.text)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(collections, key = { it.id }) { col ->
                        Column(
                            modifier = Modifier
                                .width(230.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(c.surface)
                                .border(1.dp, c.border, RoundedCornerShape(18.dp))
                                .clickable {
                                    col.bookIds.firstOrNull()?.let { bid ->
                                        books.firstOrNull { it.id == bid }?.let(onSelectBook)
                                    }
                                }
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ProceduralCover(
                                title = col.title.get(lang),
                                author = col.curatorName.get(lang),
                                motif = col.coverMotif,
                                palette = col.coverPalette,
                                size = CoverSize.WIDE,
                            )
                            Text(col.title.get(lang), style = MaterialTheme.typography.titleSmall, color = c.text, maxLines = 1)
                            Text(col.subtitle.get(lang), style = MaterialTheme.typography.bodySmall, color = c.textMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun StatChip(value: String, label: String, accent: Color, modifier: Modifier = Modifier) {
    val c = RgbTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = accent)
        Text(label, style = MaterialTheme.typography.labelSmall, color = c.textMuted, maxLines = 1)
    }
}

@Composable
private fun ContinueCard(
    title: String,
    subtitle: String,
    progress: Float,
    motif: com.rgblibrary.app.domain.model.CoverMotif,
    palette: com.rgblibrary.app.domain.model.CoverPaletteKey,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val c = RgbTheme.colors
    Row(
        modifier = Modifier
            .width(248.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.width(56.dp)) {
            ProceduralCover(title = title, motif = motif, palette = palette, size = CoverSize.SM)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = c.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = c.textMuted, maxLines = 1)
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = accentColor,
                trackColor = c.border,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(99.dp)),
            )
        }
    }
}

@Composable
private fun BookShelfSection(
    title: String,
    books: List<Book>,
    peopleById: Map<String, Person>,
    lang: LanguageCode,
    showRank: Boolean = false,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onSelectBook: (Book) -> Unit,
) {
    val c = RgbTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = c.text)
            if (actionLabel != null && onAction != null) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = c.accentBlueText,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onAction() }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                )
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(books, key = { it.id }) { book ->
                val author = peopleById[book.authorId]?.name?.get(lang).orEmpty()
                Column(
                    modifier = Modifier
                        .width(136.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectBook(book) },
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box {
                        ProceduralCover(
                            title = book.title.get(lang),
                            author = author,
                            motif = book.coverMotif,
                            palette = book.coverPalette,
                            size = CoverSize.MD,
                        )
                        if (showRank && book.popularityRank != null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(6.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.bg.copy(alpha = 0.85f))
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = "#${localizeNumber(book.popularityRank, lang)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = c.warningAmber,
                                )
                            }
                        }
                    }
                    Text(book.title.get(lang), style = MaterialTheme.typography.titleSmall, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Star, null, tint = c.warningAmber, modifier = Modifier.size(13.dp))
                        Text(formatDecimal(book.rating, lang), style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                        Text("·", color = c.textSubtle)
                        Text(book.genreLabel.get(lang), style = MaterialTheme.typography.labelSmall, color = c.textSubtle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
