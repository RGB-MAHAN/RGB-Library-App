package com.rgblibrary.app.ui.sheets

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rgblibrary.app.core.design.AccessLabel
import com.rgblibrary.app.core.design.CoverSize
import com.rgblibrary.app.core.design.ProceduralCover
import com.rgblibrary.app.core.design.RgbHairline
import com.rgblibrary.app.core.i18n.formatClock
import com.rgblibrary.app.core.i18n.formatDecimal
import com.rgblibrary.app.core.i18n.formatDuration
import com.rgblibrary.app.core.i18n.formatIsoDate
import com.rgblibrary.app.core.i18n.localizeNumber
import com.rgblibrary.app.core.i18n.tr
import com.rgblibrary.app.core.theme.IbmPlexMonoFamily
import com.rgblibrary.app.core.theme.RgbTheme
import com.rgblibrary.app.data.mock.SeedCatalog
import com.rgblibrary.app.domain.model.Book
import com.rgblibrary.app.domain.model.Entitlement
import com.rgblibrary.app.domain.model.LanguageCode
import com.rgblibrary.app.domain.model.Person
import com.rgblibrary.app.domain.model.Publisher
import com.rgblibrary.app.domain.model.Review
import com.rgblibrary.app.domain.model.Shelf
import com.rgblibrary.app.domain.policy.AccessDenyReason
import com.rgblibrary.app.domain.policy.AccessPolicy

@Composable
fun BookDetailSheet(
    book: Book,
    allBooks: List<Book>,
    peopleById: Map<String, Person>,
    publishersById: Map<String, Publisher>,
    shelves: List<Shelf>,
    reviews: List<Review>,
    helpfulReviewIds: List<String>,
    isFavorite: Boolean,
    entitlement: Entitlement,
    lang: LanguageCode,
    onToggleFavorite: (String) -> Unit,
    onToggleBookInShelf: (shelfId: String, bookId: String) -> Unit,
    onCreateShelfAndAdd: (name: String, bookId: String) -> Unit,
    onStartReading: (Book) -> Unit,
    onStartListening: (Book) -> Unit,
    onAddReview: (bookId: String, rating: Int, body: String) -> Unit,
    onToggleHelpful: (String) -> Unit,
    onSelectPerson: (Person) -> Unit,
    onSelectBook: (Book) -> Unit,
    onClose: () -> Unit,
) {
    val c = RgbTheme.colors
    val author = peopleById[book.authorId]
    val translator = book.translatorId?.let { peopleById[it] }
    val narrator = book.narratorId?.let { peopleById[it] }
    val publisher = publishersById[book.publisherId]
    val accessDecision = remember(book.accessTier, entitlement) {
        AccessPolicy.evaluate(book.accessTier, entitlement)
    }
    val bookChapters = remember(book.id) { SeedCatalog.chapters.filter { it.parentId == book.id } }
    val bookReviews = remember(reviews, book.id) { reviews.filter { it.bookId == book.id } }
    val similarBooks = remember(allBooks, book.id, book.genre) {
        allBooks.filter { it.id != book.id && it.genre == book.genre }.ifEmpty {
            allBooks.filter { it.id != book.id }
        }.take(6)
    }

    var showShelfPicker by remember { mutableStateOf(false) }
    var newShelfName by remember { mutableStateOf("") }
    var draftRating by remember { mutableIntStateOf(5) }
    var draftReview by remember { mutableStateOf("") }

    BackHandler { onClose() }

    Surface(modifier = Modifier.fillMaxSize(), color = c.bg) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            RgbHairline(height = 2.dp)

            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.headerBg)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    IconButton(onClick = onClose, modifier = Modifier.testTag("book_detail_close_btn")) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = tr(lang, "بازگشت", "Back"),
                            tint = c.text,
                        )
                    }
                    Text(
                        text = tr(lang, "جزئیات اثر", "Book details"),
                        style = MaterialTheme.typography.titleMedium,
                        color = c.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = { onToggleFavorite(book.id) },
                    modifier = Modifier.testTag("book_favorite_btn"),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = tr(lang, "علاقه‌مندی", "Favorite"),
                        tint = if (isFavorite) c.rgbR else c.textMuted,
                    )
                }
            }
            HorizontalDivider(color = c.border)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Hero block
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
                                title = book.title.get(lang),
                                author = author?.name?.get(lang),
                                motif = book.coverMotif,
                                palette = book.coverPalette,
                                size = CoverSize.LG,
                                modifier = Modifier.width(120.dp),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                AccessLabel(tier = book.accessTier, lang = lang)
                                Text(
                                    text = book.title.get(lang),
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = c.text,
                                )
                                Text(
                                    text = book.subtitle.get(lang),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.textMuted,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = c.warningAmber, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "${formatDecimal(book.rating, lang)} (${localizeNumber(book.reviewCount, lang)})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = c.text,
                                    )
                                }
                            }
                        }

                        // Credits chips (clickable -> PersonDetailSheet)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            author?.let { p ->
                                CreditChip(
                                    label = "${tr(lang, "نویسنده", "Author")}: ${p.name.get(lang)}",
                                    onClick = { onSelectPerson(p) },
                                )
                            }
                            translator?.let { p ->
                                CreditChip(
                                    label = "${tr(lang, "مترجم", "Translator")}: ${p.name.get(lang)}",
                                    onClick = { onSelectPerson(p) },
                                )
                            }
                            narrator?.let { p ->
                                CreditChip(
                                    label = "${tr(lang, "راوی", "Narrator")}: ${p.name.get(lang)}",
                                    onClick = { onSelectPerson(p) },
                                )
                            }
                            publisher?.let { pub ->
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(c.surfaceElevated)
                                        .border(1.dp, c.borderSubtle, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${tr(lang, "ناشر", "Publisher")}: ${pub.name.get(lang)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = c.textMuted,
                                    )
                                }
                            }
                        }

                        // Metadata grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MetaCell(tr(lang, "سال", "Year"), localizeNumber(book.publishYear, lang), Modifier.weight(1f))
                            MetaCell(tr(lang, "صفحات", "Pages"), localizeNumber(book.pageCount, lang), Modifier.weight(1f))
                            MetaCell(tr(lang, "فصل‌ها", "Chapters"), localizeNumber(book.chapterCount, lang), Modifier.weight(1f))
                            MetaCell(tr(lang, "صوت", "Audio"), formatDuration(book.audioDurationSec, lang), Modifier.weight(1.3f))
                        }

                        // AccessPolicy live decision banner
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (accessDecision.allowed) c.accentMintSoft else c.accentCoralSoft)
                                .border(
                                    1.dp,
                                    (if (accessDecision.allowed) c.rgbG else c.rgbR).copy(alpha = 0.4f),
                                    RoundedCornerShape(12.dp),
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = if (accessDecision.allowed) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = if (accessDecision.allowed) c.accentMintText else c.accentCoralText,
                                modifier = Modifier.size(18.dp),
                            )
                            val reasonText = when (accessDecision.reason) {
                                AccessDenyReason.OK -> if (accessDecision.isPublicTier) {
                                    tr(lang, "در دسترس همگان (مقدمه یا فصل رایگان).", "Open to all readers (public tier).")
                                } else {
                                    tr(lang, "دسترسی کامل با اشتراک فعال.", "Full access unlocked with active pass.")
                                }
                                AccessDenyReason.REQUIRES_SUBSCRIPTION -> tr(
                                    lang,
                                    "برای دسترسی کامل، اشتراک نمایشی را در تب کتابخانه فعال کنید.",
                                    "Requires an active pass (activate demo pass in Library).",
                                )
                                AccessDenyReason.SUBSCRIPTION_EXPIRED -> tr(
                                    lang,
                                    "اشتراک شما منقضی یا لغو شده است.",
                                    "Subscription expired or cancelled.",
                                )
                            }
                            Text(
                                text = reasonText,
                                style = MaterialTheme.typography.bodySmall,
                                color = c.text,
                            )
                        }

                        // Primary CTAs
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = { onStartReading(book) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("book_read_btn"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = c.accentBlue, contentColor = c.accentBlueInk),
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr(lang, "شروع مطالعه", "Start reading"), maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { onStartListening(book) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("book_listen_btn"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, c.rgbB.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = c.accentBlueText),
                            ) {
                                Icon(Icons.Outlined.Headphones, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr(lang, "شنیدن", "Listen"), maxLines = 1)
                            }
                        }

                        // Shelf picker toggle
                        OutlinedButton(
                            onClick = { showShelfPicker = !showShelfPicker },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("book_shelf_toggle_btn"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, c.border),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = c.text),
                        ) {
                            Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(tr(lang, "افزودن به قفسهٔ کتابخانه", "Add to library shelf"))
                        }

                        if (showShelfPicker) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(c.surfaceElevated)
                                    .border(1.dp, c.border, RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                shelves.forEach { shelf ->
                                    val inShelf = book.id in shelf.bookIds
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (inShelf) c.accentMintSoft else c.surface)
                                            .clickable { onToggleBookInShelf(shelf.id, book.id) }
                                            .padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(shelf.name.get(lang), style = MaterialTheme.typography.bodyMedium, color = c.text)
                                        if (inShelf) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = c.accentMintText, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    OutlinedTextField(
                                        value = newShelfName,
                                        onValueChange = { newShelfName = it },
                                        placeholder = { Text(tr(lang, "نام قفسهٔ جدید", "New shelf name")) },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = c.rgbB,
                                            unfocusedBorderColor = c.border,
                                            focusedTextColor = c.text,
                                            unfocusedTextColor = c.text,
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f),
                                    )
                                    Button(
                                        onClick = {
                                            if (newShelfName.isNotBlank()) {
                                                onCreateShelfAndAdd(newShelfName, book.id)
                                                newShelfName = ""
                                            }
                                        },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = c.accentMint, contentColor = c.accentMintInk),
                                    ) {
                                        Text(tr(lang, "ساخت", "Add"))
                                    }
                                }
                            }
                        }
                    }
                }

                // Description
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(tr(lang, "دربارهٔ کتاب", "About this edition"), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.text)
                        Text(book.description.get(lang), style = MaterialTheme.typography.bodyMedium, color = c.textMuted)
                    }
                }

                // Sample chapters
                if (bookChapters.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(tr(lang, "فصل‌های نمونه", "Sample chapters"), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.text)
                            bookChapters.forEach { ch ->
                                val chDecision = AccessPolicy.evaluate(ch.accessTier, entitlement)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(c.surface)
                                        .border(1.dp, c.border, RoundedCornerShape(14.dp))
                                        .clickable { onStartReading(book) }
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(ch.title.get(lang), style = MaterialTheme.typography.titleSmall, color = c.text)
                                        Text(
                                            text = "${formatClock(ch.startSec, lang)} – ${formatClock(ch.endSec, lang)}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = IbmPlexMonoFamily),
                                            color = c.textSubtle,
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        AccessLabel(tier = ch.accessTier, lang = lang)
                                        Icon(
                                            imageVector = if (chDecision.allowed) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
                                            contentDescription = null,
                                            tint = if (chDecision.allowed) c.accentMintText else c.textSubtle,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Reviews & Form
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "${tr(lang, "دیدگاه خوانندگان", "Reader reviews")} · ${localizeNumber(bookReviews.size, lang)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = c.text,
                        )

                        // Add review box
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(c.surface)
                                .border(1.dp, c.border, RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(tr(lang, "ثبت امتیاز و یادداشت", "Write a review"), style = MaterialTheme.typography.titleSmall, color = c.text)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                (1..5).forEach { star ->
                                    IconButton(onClick = { draftRating = star }) {
                                        Icon(
                                            imageVector = if (star <= draftRating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                            contentDescription = "${localizeNumber(star, lang)} stars",
                                            tint = if (star <= draftRating) c.warningAmber else c.textSubtle,
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = draftReview,
                                onValueChange = { draftReview = it },
                                placeholder = { Text(tr(lang, "تجربهٔ مطالعه یا شنیدن این اثر...", "Share your thoughts on this book...")) },
                                maxLines = 3,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = c.rgbB,
                                    unfocusedBorderColor = c.border,
                                    focusedTextColor = c.text,
                                    unfocusedTextColor = c.text,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Button(
                                onClick = {
                                    if (draftReview.isNotBlank()) {
                                        onAddReview(book.id, draftRating, draftReview)
                                        draftReview = ""
                                    }
                                },
                                enabled = draftReview.isNotBlank(),
                                modifier = Modifier.heightIn(min = 48.dp).testTag("submit_review_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = c.accentBlue, contentColor = c.accentBlueInk),
                            ) {
                                Text(tr(lang, "ارسال دیدگاه", "Post review"))
                            }
                        }

                        bookReviews.forEach { rev ->
                            val isHelpful = rev.id in helpfulReviewIds
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(c.surface)
                                    .border(1.dp, c.borderSubtle, RoundedCornerShape(14.dp))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(rev.userName.get(lang), style = MaterialTheme.typography.titleSmall, color = c.text)
                                    Text(formatIsoDate(rev.createdAt, lang), style = MaterialTheme.typography.labelSmall, color = c.textSubtle)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    repeat(5) { idx ->
                                        Icon(
                                            imageVector = if (idx < rev.rating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                            contentDescription = null,
                                            tint = if (idx < rev.rating) c.warningAmber else c.textSubtle,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                                Text(rev.body.get(lang), style = MaterialTheme.typography.bodyMedium, color = c.textMuted)
                                Row(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onToggleHelpful(rev.id) }
                                        .padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isHelpful) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                                        contentDescription = tr(lang, "مفید بود", "Helpful"),
                                        tint = if (isHelpful) c.accentBlueText else c.textSubtle,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "${tr(lang, "مفید", "Helpful")} (${localizeNumber(rev.helpfulCount, lang)})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isHelpful) c.accentBlueText else c.textMuted,
                                    )
                                }
                            }
                        }
                    }
                }

                // Similar books
                if (similarBooks.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(tr(lang, "آثار مشابه", "Similar editions"), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = c.text)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(similarBooks, key = { "sim-${it.id}" }) { sim ->
                                    Column(
                                        modifier = Modifier
                                            .width(126.dp)
                                            .clickable { onSelectBook(sim) },
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        ProceduralCover(
                                            title = sim.title.get(lang),
                                            author = peopleById[sim.authorId]?.name?.get(lang),
                                            motif = sim.coverMotif,
                                            palette = sim.coverPalette,
                                            size = CoverSize.MD,
                                        )
                                        Text(
                                            text = sim.title.get(lang),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = c.text,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun CreditChip(label: String, onClick: () -> Unit) {
    val c = RgbTheme.colors
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(c.accentBlueSoft)
            .border(1.dp, c.rgbB.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = c.accentBlueText, maxLines = 1)
    }
}

@Composable
private fun MetaCell(label: String, value: String, modifier: Modifier = Modifier) {
    val c = RgbTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceElevated)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = c.textSubtle, maxLines = 1)
        Text(value, style = MaterialTheme.typography.labelLarge, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
