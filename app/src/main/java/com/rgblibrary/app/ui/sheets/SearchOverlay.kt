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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rgblibrary.app.core.design.AccessLabel
import com.rgblibrary.app.core.design.AvatarMonogram
import com.rgblibrary.app.core.design.CoverSize
import com.rgblibrary.app.core.design.EmptyState
import com.rgblibrary.app.core.design.ProceduralCover
import com.rgblibrary.app.core.design.RgbHairline
import com.rgblibrary.app.core.i18n.formatClock
import com.rgblibrary.app.core.i18n.formatDuration
import com.rgblibrary.app.core.i18n.localizeNumber
import com.rgblibrary.app.core.i18n.roleLabel
import com.rgblibrary.app.core.i18n.tr
import com.rgblibrary.app.core.theme.IbmPlexMonoFamily
import com.rgblibrary.app.core.theme.RgbTheme
import com.rgblibrary.app.domain.model.AudioSeries
import com.rgblibrary.app.domain.model.Book
import com.rgblibrary.app.domain.model.Episode
import com.rgblibrary.app.domain.model.LanguageCode
import com.rgblibrary.app.domain.model.Person
import com.rgblibrary.app.domain.model.SearchResults

private val SUGGESTIONS_FA = listOf("نور", "کتابخانه", "معماری", "صدا", "آرش", "علم", "زمان")
private val SUGGESTIONS_EN = listOf("light", "library", "architecture", "sound", "Arash", "science", "time")

@Composable
fun SearchOverlay(
    lang: LanguageCode,
    history: List<String>,
    peopleById: Map<String, Person>,
    seriesById: Map<String, AudioSeries>,
    onSearch: (String) -> SearchResults,
    onCommitHistory: (String) -> Unit,
    onRemoveHistory: (String) -> Unit,
    onClearHistory: () -> Unit,
    onSelectBook: (Book) -> Unit,
    onSelectEpisode: (Episode, Int?) -> Unit,
    onSelectPerson: (Person) -> Unit,
    onClose: () -> Unit,
) {
    val c = RgbTheme.colors
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val results = remember(query) { onSearch(query) }
    val hasResults = results.books.isNotEmpty() ||
        results.episodes.isNotEmpty() ||
        results.people.isNotEmpty() ||
        results.transcripts.isNotEmpty()
    val suggestions = if (lang == LanguageCode.FA) SUGGESTIONS_FA else SUGGESTIONS_EN

    BackHandler { onClose() }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = c.bg,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            RgbHairline(height = 2.dp)

            // Search bar header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.headerBg)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("search_close_btn"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = tr(lang, "بستن جست‌وجو", "Close search"),
                        tint = c.text,
                    )
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(
                            text = tr(lang, "کتاب، پادکست، گوینده یا متن گفت‌وگو...", "Books, episodes, people, or transcripts..."),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = c.textSubtle) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    Icons.Outlined.Clear,
                                    contentDescription = tr(lang, "پاک کردن", "Clear"),
                                    tint = c.textMuted,
                                )
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onCommitHistory(query) }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = c.rgbB,
                        unfocusedBorderColor = c.border,
                        focusedTextColor = c.text,
                        unfocusedTextColor = c.text,
                        focusedContainerColor = c.surfaceElevated,
                        unfocusedContainerColor = c.surfaceElevated,
                        cursorColor = c.rgbB,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester)
                        .testTag("search_overlay_input"),
                )
            }
            HorizontalDivider(color = c.border)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                if (query.trim().isEmpty()) {
                    // Suggestions
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = tr(lang, "پیشنهادهای جست‌وجو", "Suggested searches"),
                                style = MaterialTheme.typography.titleSmall,
                                color = c.textMuted,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                suggestions.forEach { term ->
                                    Box(
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(c.surface)
                                            .border(1.dp, c.border, RoundedCornerShape(12.dp))
                                            .clickable {
                                                query = term
                                                onCommitHistory(term)
                                            }
                                            .padding(horizontal = 16.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = term,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = c.text,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // History
                    if (history.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = tr(lang, "جست‌وجوهای اخیر", "Recent searches"),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = c.textMuted,
                                    )
                                    TextButton(
                                        onClick = onClearHistory,
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    ) {
                                        Text(
                                            text = tr(lang, "پاک‌سازی همه", "Clear all"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = c.accentCoralText,
                                        )
                                    }
                                }

                                history.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(c.surface)
                                            .border(1.dp, c.borderSubtle, RoundedCornerShape(12.dp))
                                            .clickable {
                                                query = item
                                                onCommitHistory(item)
                                            }
                                            .padding(start = 14.dp, end = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Icon(Icons.Outlined.History, contentDescription = null, tint = c.textSubtle, modifier = Modifier.size(18.dp))
                                            Text(item, style = MaterialTheme.typography.bodyMedium, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        IconButton(onClick = { onRemoveHistory(item) }) {
                                            Icon(
                                                Icons.Outlined.DeleteOutline,
                                                contentDescription = tr(lang, "حذف", "Remove"),
                                                tint = c.textSubtle,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            EmptyState(
                                title = tr(lang, "در کتابخانه و متن پادکست‌ها جست‌وجو کنید", "Search the library & transcripts"),
                                description = tr(
                                    lang,
                                    "جست‌وجوی فارسی با نرمال‌سازی حروف (ی/ک/نیم‌فاصله) انجام می‌شود.",
                                    "Search spans books, episodes, authors, hosts, and synced transcripts.",
                                ),
                            )
                        }
                    }
                } else if (!hasResults) {
                    item {
                        EmptyState(
                            title = tr(lang, "نتیجه‌ای یافت نشد", "No matches found"),
                            description = tr(
                                lang,
                                "برای «$query» موردی در کتاب‌ها، اپیزودها یا متن گفت‌وگوها پیدا نشد.",
                                "No books, episodes, people, or transcript segments match \"$query\".",
                            ),
                            actionLabel = tr(lang, "پاک کردن جست‌وجو", "Clear query"),
                            onAction = { query = "" },
                        )
                    }
                } else {
                    // Books
                    if (results.books.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = tr(lang, "کتاب‌ها", "Books"),
                                count = results.books.size,
                                lang = lang,
                            )
                        }
                        items(results.books, key = { "sb-${it.id}" }) { book ->
                            val author = peopleById[book.authorId]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(c.surface)
                                    .border(1.dp, c.border, RoundedCornerShape(14.dp))
                                    .clickable {
                                        onCommitHistory(query)
                                        onSelectBook(book)
                                    }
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
                                    Text(
                                        text = book.title.get(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = c.text,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = listOfNotNull(author?.name?.get(lang), book.genreLabel.get(lang)).joinToString(" · "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.textMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    AccessLabel(tier = book.accessTier, lang = lang)
                                }
                            }
                        }
                    }

                    // Episodes
                    if (results.episodes.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = tr(lang, "اپیزودهای صوتی", "Podcast episodes"),
                                count = results.episodes.size,
                                lang = lang,
                            )
                        }
                        items(results.episodes, key = { "se-${it.id}" }) { ep ->
                            val ser = seriesById[ep.seriesId]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(c.surface)
                                    .border(1.dp, c.border, RoundedCornerShape(14.dp))
                                    .clickable {
                                        onCommitHistory(query)
                                        onSelectEpisode(ep, null)
                                    }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(c.accentBlueSoft),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Outlined.Headphones, contentDescription = null, tint = c.accentBlueText)
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(ep.title.get(lang), style = MaterialTheme.typography.titleSmall, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = listOfNotNull(ser?.title?.get(lang), formatDuration(ep.durationSec, lang)).joinToString(" · "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.textMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                AccessLabel(tier = ep.accessTier, lang = lang)
                            }
                        }
                    }

                    // People
                    if (results.people.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = tr(lang, "نویسندگان و گویندگان", "Authors & speakers"),
                                count = results.people.size,
                                lang = lang,
                            )
                        }
                        items(results.people, key = { "sp-${it.id}" }) { person ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(c.surface)
                                    .border(1.dp, c.border, RoundedCornerShape(14.dp))
                                    .clickable {
                                        onCommitHistory(query)
                                        onSelectPerson(person)
                                    }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AvatarMonogram(
                                    initials = person.initials.get(lang),
                                    palette = person.avatarPalette,
                                    accentColor = person.accentColor,
                                    size = 44.dp,
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(person.name.get(lang), style = MaterialTheme.typography.titleSmall, color = c.text)
                                    Text(
                                        text = person.roles.joinToString(" · ") { roleLabel(it, lang) },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.textMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }

                    // Transcripts
                    if (results.transcripts.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = tr(lang, "بریده‌های متن گفت‌وگو", "Transcript excerpts"),
                                count = results.transcripts.size,
                                lang = lang,
                            )
                        }
                        items(results.transcripts, key = { "st-${it.segment.id}" }) { hit ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(c.surface)
                                    .border(1.dp, c.border, RoundedCornerShape(14.dp))
                                    .clickable {
                                        onCommitHistory(query)
                                        onSelectEpisode(hit.episode, hit.segment.startSec)
                                    }
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(Icons.Outlined.GraphicEq, contentDescription = null, tint = c.accentMintText, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = hit.speaker?.name?.get(lang) ?: hit.series.title.get(lang),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = c.accentMintText,
                                        )
                                    }
                                    Text(
                                        text = formatClock(hit.segment.startSec, lang),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = IbmPlexMonoFamily),
                                        color = c.accentBlueText,
                                    )
                                }
                                Text(
                                    text = hit.segment.text.get(lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = c.text,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${hit.series.title.get(lang)} · ${hit.episode.title.get(lang)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.textSubtle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, count: Int, lang: LanguageCode) {
    val c = RgbTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.text)
        Text(
            text = localizeNumber(count, lang),
            style = MaterialTheme.typography.labelMedium,
            color = c.textSubtle,
        )
    }
}
