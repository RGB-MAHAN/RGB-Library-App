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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.rgblibrary.app.core.design.EmptyState
import com.rgblibrary.app.core.design.ProceduralCover
import com.rgblibrary.app.core.i18n.formatDecimal
import com.rgblibrary.app.core.i18n.formatDuration
import com.rgblibrary.app.core.i18n.localizeNumber
import com.rgblibrary.app.core.i18n.normalizePersianText
import com.rgblibrary.app.core.i18n.tierLabel
import com.rgblibrary.app.core.i18n.tr
import com.rgblibrary.app.core.theme.RgbTheme
import com.rgblibrary.app.domain.model.AccessTier
import com.rgblibrary.app.domain.model.Book
import com.rgblibrary.app.domain.model.GenreSummary
import com.rgblibrary.app.domain.model.LanguageCode
import com.rgblibrary.app.domain.model.Person
import com.rgblibrary.app.domain.model.SortOption

@Composable
fun DiscoverScreen(
    books: List<Book>,
    genres: List<GenreSummary>,
    peopleById: Map<String, Person>,
    initialGenre: String,
    lang: LanguageCode,
    onSelectBook: (Book) -> Unit,
) {
    val c = RgbTheme.colors
    var query by remember { mutableStateOf("") }
    var selectedGenre by remember { mutableStateOf(initialGenre.ifBlank { "all" }) }
    var selectedTier by remember { mutableStateOf<AccessTier?>(null) }
    var audiobooksOnly by remember { mutableStateOf(false) }
    var sortBy by remember { mutableStateOf(SortOption.POPULAR) }

    LaunchedEffect(initialGenre) {
        selectedGenre = initialGenre.ifBlank { "all" }
    }

    val filtered = remember(books, query, selectedGenre, selectedTier, audiobooksOnly, sortBy, peopleById, lang) {
        val q = normalizePersianText(query)
        val matches = books.filter { b ->
            if (audiobooksOnly && b.audioSeriesId == null && b.audioDurationSec < 18000) return@filter false
            if (selectedGenre != "all" && b.genre != selectedGenre) return@filter false
            if (selectedTier != null && b.accessTier != selectedTier) return@filter false
            if (q.isNotEmpty()) {
                val author = peopleById[b.authorId]?.name
                val hay = normalizePersianText("${b.title.fa} ${b.title.en} ${b.subtitle.fa} ${b.subtitle.en} ${b.genreLabel.fa} ${b.genreLabel.en} ${author?.fa.orEmpty()} ${author?.en.orEmpty()}")
                if (!hay.contains(q)) return@filter false
            }
            true
        }
        when (sortBy) {
            SortOption.RATING -> matches.sortedByDescending { it.rating }
            SortOption.NEWEST -> matches.sortedByDescending { it.publishYear }
            SortOption.DURATION_ASC -> matches.sortedBy { it.audioDurationSec }
            SortOption.DURATION_DESC -> matches.sortedByDescending { it.audioDurationSec }
            SortOption.TITLE -> matches.sortedBy { it.title.get(lang) }
            SortOption.POPULAR -> matches.sortedBy { it.popularityRank ?: 999 }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(tr(lang, "کشف کاتالوگ", "Discover Catalog"), style = MaterialTheme.typography.headlineLarge, color = c.text)
                Text(
                    tr(lang, "تمام آثار دوزبانه با فیلتر چندگانه و مرتب‌سازی.", "All bilingual editions with multi-filters and sorting."),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                )
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(tr(lang, "جست‌وجوی عنوان، نویسنده یا ژانر…", "Search title, author, or genre…")) },
                leadingIcon = { Icon(Icons.Outlined.Search, null, tint = c.accentBlueText) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Outlined.Clear, tr(lang, "پاک کردن", "Clear"), tint = c.textMuted)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = c.rgbB,
                    unfocusedBorderColor = c.border,
                    focusedContainerColor = c.surface,
                    unfocusedContainerColor = c.surface,
                    focusedTextColor = c.text,
                    unfocusedTextColor = c.text,
                ),
                modifier = Modifier.fillMaxWidth().testTag("discover_search_input"),
            )
        }

        // Genre filter chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterPill(
                    label = tr(lang, "همهٔ ژانرها", "All genres"),
                    selected = selectedGenre == "all",
                    onClick = { selectedGenre = "all" },
                )
                genres.forEach { g ->
                    FilterPill(
                        label = "${g.label.get(lang)} (${localizeNumber(g.count, lang)})",
                        selected = selectedGenre == g.key,
                        onClick = { selectedGenre = g.key },
                    )
                }
            }
        }

        // Tier + Sort chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterPill(
                    label = tr(lang, "کتاب‌های صوتی", "Audiobooks"),
                    selected = audiobooksOnly,
                    accent = c.rgbG,
                    onClick = { audiobooksOnly = !audiobooksOnly },
                )
                listOf(AccessTier.FREE_INTRO, AccessTier.FREE_CHAPTER, AccessTier.PREMIUM_CHAPTER, AccessTier.SUBSCRIPTION_FULL).forEach { tier ->
                    FilterPill(
                        label = tierLabel(tier, lang),
                        selected = selectedTier == tier,
                        onClick = { selectedTier = if (selectedTier == tier) null else tier },
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${localizeNumber(filtered.size, lang)} ${tr(lang, "اثر یافت شد", "editions found")}",
                    style = MaterialTheme.typography.labelLarge,
                    color = c.textMuted,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(
                        SortOption.POPULAR to tr(lang, "محبوب‌ترین", "Popular"),
                        SortOption.RATING to tr(lang, "امتیاز", "Rating"),
                        SortOption.NEWEST to tr(lang, "جدیدترین", "Newest"),
                        SortOption.DURATION_ASC to tr(lang, "کوتاه‌ترین", "Shortest"),
                    ).forEach { (opt, lbl) ->
                        FilterPill(label = lbl, selected = sortBy == opt, onClick = { sortBy = opt })
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyState(
                    title = tr(lang, "اثری با این فیلتر یافت نشد", "No editions match these filters"),
                    description = tr(lang, "فیلترها را تغییر دهید یا عبارت جست‌وجو را پاک کنید.", "Try adjusting your filters or clearing the query."),
                    actionLabel = tr(lang, "بازنشانی فیلترها", "Reset filters"),
                    onAction = {
                        query = ""
                        selectedGenre = "all"
                        selectedTier = null
                        audiobooksOnly = false
                        sortBy = SortOption.POPULAR
                    },
                )
            }
        } else {
            items(filtered, key = { it.id }) { book ->
                val author = peopleById[book.authorId]?.name?.get(lang).orEmpty()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(c.surface)
                        .border(1.dp, c.border, RoundedCornerShape(16.dp))
                        .clickable { onSelectBook(book) }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.width(68.dp)) {
                        ProceduralCover(
                            title = book.title.get(lang),
                            motif = book.coverMotif,
                            palette = book.coverPalette,
                            size = CoverSize.SM,
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(book.title.get(lang), style = MaterialTheme.typography.titleMedium, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(author, style = MaterialTheme.typography.bodySmall, color = c.textMuted, maxLines = 1)
                        Text(book.shortIntro.get(lang), style = MaterialTheme.typography.bodySmall, color = c.textSubtle, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 2.dp),
                        ) {
                            AccessLabel(book.accessTier, lang)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Rounded.Star, null, tint = c.warningAmber, modifier = Modifier.size(14.dp))
                                Text(formatDecimal(book.rating, lang), style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                            }
                            Text(formatDuration(book.audioDurationSec, lang), style = MaterialTheme.typography.labelSmall, color = c.textSubtle)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    accent: Color? = null,
    onClick: () -> Unit,
) {
    val c = RgbTheme.colors
    val activeBg = if (accent != null) accent.copy(alpha = 0.18f) else c.accentBlueSoft
    val activeBorder = accent ?: c.rgbB
    val activeText = if (accent == c.rgbG) c.accentMintText else c.accentBlueText
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) activeBg else c.surface)
            .border(1.dp, if (selected) activeBorder else c.border, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
            color = if (selected) activeText else c.textMuted,
            maxLines = 1,
        )
    }
}
