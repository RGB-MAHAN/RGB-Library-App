package com.rgblibrary.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rgblibrary.app.core.design.CoverSize
import com.rgblibrary.app.core.design.EmptyState
import com.rgblibrary.app.core.design.ProceduralCover
import com.rgblibrary.app.core.i18n.formatClock
import com.rgblibrary.app.core.i18n.formatIsoDate
import com.rgblibrary.app.core.i18n.localizeNumber
import com.rgblibrary.app.core.i18n.tierLabel
import com.rgblibrary.app.core.i18n.tr
import com.rgblibrary.app.core.theme.IbmPlexMonoFamily
import com.rgblibrary.app.core.theme.RgbTheme
import com.rgblibrary.app.domain.model.AccessTier
import com.rgblibrary.app.domain.model.Book
import com.rgblibrary.app.domain.model.Bookmark
import com.rgblibrary.app.domain.model.Entitlement
import com.rgblibrary.app.domain.model.EntitlementStatus
import com.rgblibrary.app.domain.model.LanguageCode
import com.rgblibrary.app.domain.model.Note
import com.rgblibrary.app.domain.model.Person
import com.rgblibrary.app.domain.model.Shelf
import com.rgblibrary.app.domain.policy.AccessPolicy

@Composable
fun LibraryScreen(
    books: List<Book>,
    shelves: List<Shelf>,
    favoriteIds: List<String>,
    bookmarks: List<Bookmark>,
    notes: List<Note>,
    peopleById: Map<String, Person>,
    entitlement: Entitlement,
    lang: LanguageCode,
    onSelectBook: (Book) -> Unit,
    onCreateShelf: (String) -> Unit,
    onActivateDemo: () -> Unit,
    onCancelDemo: () -> Unit,
) {
    val c = RgbTheme.colors
    var newShelfName by remember { mutableStateOf("") }
    val favorites = remember(books, favoriteIds) { books.filter { it.id in favoriteIds } }
    val isActive = entitlement.status == EntitlementStatus.ACTIVE

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(tr(lang, "کتابخانهٔ من", "My Library"), style = MaterialTheme.typography.headlineLarge, color = c.text)
                Text(
                    tr(lang, "قفسه‌ها، علاقه‌مندی‌ها و آزمایش زندهٔ سیاست دسترسی.", "Personal shelves, favorites, and live access policy evaluation."),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                )
            }
        }

        // Favorites
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${tr(lang, "علاقه‌مندی‌ها", "Favorites")} · ${localizeNumber(favorites.size, lang)}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = c.text,
                )
                if (favorites.isEmpty()) {
                    EmptyState(
                        title = tr(lang, "علاقه‌مندی‌ها", "Favorites"),
                        description = tr(lang, "هنوز کتابی به علاقه‌مندی‌ها اضافه نشده است.", "No favorite editions saved yet."),
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(favorites, key = { it.id }) { book ->
                            Column(
                                modifier = Modifier
                                    .width(128.dp)
                                    .clickable { onSelectBook(book) },
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                ProceduralCover(
                                    title = book.title.get(lang),
                                    author = peopleById[book.authorId]?.name?.get(lang),
                                    motif = book.coverMotif,
                                    palette = book.coverPalette,
                                    size = CoverSize.MD,
                                )
                                Text(book.title.get(lang), style = MaterialTheme.typography.titleSmall, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        // Create Shelf
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(tr(lang, "قفسه‌های شخصی", "Personal Shelves"), style = MaterialTheme.typography.headlineSmall, color = c.text)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = newShelfName,
                        onValueChange = { newShelfName = it },
                        placeholder = { Text(tr(lang, "نام قفسهٔ جدید…", "New shelf name…")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = c.rgbB,
                            unfocusedBorderColor = c.border,
                            focusedContainerColor = c.surface,
                            unfocusedContainerColor = c.surface,
                            focusedTextColor = c.text,
                            unfocusedTextColor = c.text,
                        ),
                        modifier = Modifier.weight(1f).testTag("create_shelf_input"),
                    )
                    Button(
                        onClick = {
                            if (newShelfName.isNotBlank()) {
                                onCreateShelf(newShelfName)
                                newShelfName = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = c.accentBlue, contentColor = c.accentBlueInk),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 52.dp).testTag("create_shelf_btn"),
                    ) {
                        Text(tr(lang, "ساخت قفسه", "Create"))
                    }
                }
            }
        }

        items(shelves, key = { it.id }) { shelf ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(c.surface)
                    .border(1.dp, c.border, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(shelf.name.get(lang), style = MaterialTheme.typography.titleMedium, color = c.text)
                    Text(
                        "${localizeNumber(shelf.bookIds.size, lang)} ${tr(lang, "کتاب", "books")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textMuted,
                    )
                }
                Text(shelf.description.get(lang), style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                if (shelf.bookIds.isNotEmpty()) {
                    val uniqueIds = shelf.bookIds.distinct()
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        items(uniqueIds.take(5), key = { "${shelf.id}-$it" }) { bid ->
                            val b = books.firstOrNull { it.id == bid }
                            if (b != null) {
                                Box(
                                    modifier = Modifier
                                        .width(56.dp)
                                        .clickable { onSelectBook(b) },
                                ) {
                                    ProceduralCover(b.title.get(lang), b.coverMotif, b.coverPalette, size = CoverSize.SM)
                                }
                            }
                        }
                        if (uniqueIds.size > 5) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(c.surfaceElevated)
                                        .padding(horizontal = 10.dp, vertical = 14.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "+${localizeNumber(uniqueIds.size - 5, lang)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = c.textMuted,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live AccessPolicy card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(c.surface)
                    .border(1.dp, c.border, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(tr(lang, "بررسی زندهٔ AccessPolicy", "Live AccessPolicy Check"), style = MaterialTheme.typography.titleLarge, color = c.text)
                Text(
                    text = if (isActive) {
                        "${tr(lang, "اشتراک نمایشی فعال", "Demo subscription active")}${entitlement.expiresAt?.let { " · ${formatIsoDate(it, lang)}" }.orEmpty()}"
                    } else {
                        tr(lang, "حالت رایگان — نمایشی؛ هیچ مبلغی کسر نمی‌شود.", "Free tier — Demo only; no payment is charged.")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted,
                )

                if (isActive) {
                    OutlinedButton(
                        onClick = onCancelDemo,
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, c.rgbR),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = c.accentCoralText),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("demo_pass_toggle_btn"),
                    ) {
                        Text(tr(lang, "بازگشت به حالت رایگان", "Return to free tier"))
                    }
                } else {
                    Button(
                        onClick = onActivateDemo,
                        colors = ButtonDefaults.buttonColors(containerColor = c.accentBlue, contentColor = c.accentBlueInk),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("demo_pass_toggle_btn"),
                    ) {
                        Text(tr(lang, "فعال‌سازی نمایشی (بدون پرداخت)", "Activate demo pass (free)"))
                    }
                }

                AccessTier.entries.forEach { tier ->
                    val dec = AccessPolicy.evaluate(tier, entitlement)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(c.surfaceElevated)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(tierLabel(tier, lang), style = MaterialTheme.typography.labelLarge, color = c.text)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(
                                imageVector = if (dec.allowed) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = if (dec.allowed) c.accentMintText else c.accentCoralText,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (dec.allowed) tr(lang, "مجاز", "Allowed") else tr(lang, "قفل‌شده", "Locked"),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (dec.allowed) c.accentMintText else c.accentCoralText,
                            )
                        }
                    }
                }
            }
        }

        // Bookmarks & Dialogue Clip Notes
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(tr(lang, "نشانک‌ها و یادداشت‌های گفت‌وگو", "Bookmarks & Dialogue Notes"), style = MaterialTheme.typography.headlineSmall, color = c.text)
                notes.forEach { note ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(c.surface)
                            .border(1.dp, c.border, RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(tr(lang, "نکتهٔ صوتی", "Clip note"), style = MaterialTheme.typography.labelSmall, color = c.accentMintText)
                            Text(
                                formatClock(note.positionSecOrPage, lang),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = IbmPlexMonoFamily),
                                color = c.accentBlueText,
                            )
                        }
                        Text("«${note.excerpt}»", style = MaterialTheme.typography.bodySmall, color = c.textMuted)
                        Text(note.body, style = MaterialTheme.typography.bodyMedium, color = c.text)
                    }
                }
                bookmarks.forEach { bm ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(c.surface)
                            .border(1.dp, c.border, RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(bm.label.get(lang), style = MaterialTheme.typography.bodyMedium, color = c.text, modifier = Modifier.weight(1f))
                        Text(
                            text = if (bm.contentType == "episode") formatClock(bm.positionSecOrPage, lang)
                            else "${tr(lang, "ص", "p.")} ${localizeNumber(bm.positionSecOrPage, lang)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = IbmPlexMonoFamily),
                            color = c.rgbR,
                        )
                    }
                }
            }
        }
    }
}
