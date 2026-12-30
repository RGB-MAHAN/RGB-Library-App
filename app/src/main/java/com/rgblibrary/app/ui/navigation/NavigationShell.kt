package com.rgblibrary.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rgblibrary.app.core.design.AmbientBackdrop
import com.rgblibrary.app.core.design.PrismBrandMark
import com.rgblibrary.app.core.design.RgbHairline
import com.rgblibrary.app.core.i18n.tr
import com.rgblibrary.app.core.theme.RgbTheme
import com.rgblibrary.app.domain.model.LanguageCode
import com.rgblibrary.app.ui.viewmodel.AppTab

private data class NavItemSpec(
    val tab: AppTab,
    val labelFa: String,
    val labelEn: String,
    val iconActive: ImageVector,
    val iconInactive: ImageVector,
    val tag: String,
)

private val NAV_ITEMS = listOf(
    NavItemSpec(AppTab.HOME, "خانه", "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    NavItemSpec(AppTab.DISCOVER, "کشف", "Discover", Icons.Filled.Explore, Icons.Outlined.Explore, "nav_discover"),
    NavItemSpec(AppTab.PODCASTS, "پادکست", "Podcasts", Icons.Filled.Headphones, Icons.Outlined.Headphones, "nav_podcasts"),
    NavItemSpec(AppTab.LIBRARY, "کتابخانه", "Library", Icons.Filled.Bookmarks, Icons.Outlined.Bookmarks, "nav_library"),
    NavItemSpec(AppTab.PROFILE, "پروفایل", "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile"),
)

@Composable
fun NavigationShell(
    currentTab: AppTab,
    lang: LanguageCode,
    isPlaying: Boolean,
    reducedMotion: Boolean,
    onSelectTab: (AppTab) -> Unit,
    onOpenSearch: () -> Unit,
    miniPlayer: @Composable (() -> Unit)?,
    content: @Composable () -> Unit,
) {
    val c = RgbTheme.colors

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        AmbientBackdrop(isPlaying = isPlaying, reducedMotion = reducedMotion)

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    modifier = Modifier
                        .fillMaxHeight()
                        .background(c.headerBg)
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    containerColor = Color.Transparent,
                    header = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 12.dp),
                        ) {
                            PrismBrandMark(size = 40.dp)
                        }
                    },
                ) {
                    NAV_ITEMS.forEach { item ->
                        val selected = item.tab == currentTab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { onSelectTab(item.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.iconActive else item.iconInactive,
                                    contentDescription = if (lang == LanguageCode.FA) item.labelFa else item.labelEn,
                                )
                            },
                            label = {
                                Text(
                                    text = if (lang == LanguageCode.FA) item.labelFa else item.labelEn,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = c.accentBlueText,
                                selectedTextColor = c.accentBlueText,
                                indicatorColor = c.accentBlueSoft,
                                unselectedIconColor = c.textMuted,
                                unselectedTextColor = c.textMuted,
                            ),
                            modifier = Modifier.testTag(item.tag),
                        )
                    }
                }
                VerticalDivider(color = c.border)
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    TopAppHeader(lang = lang, onOpenSearch = onOpenSearch)
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        content()
                    }
                    if (miniPlayer != null) {
                        Box(modifier = Modifier.navigationBarsPadding()) {
                            miniPlayer()
                        }
                    } else {
                        Spacer(Modifier.navigationBarsPadding())
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                TopAppHeader(lang = lang, onOpenSearch = onOpenSearch)
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    content()
                }
                if (miniPlayer != null) {
                    miniPlayer()
                }
                HorizontalDivider(color = c.border)
                NavigationBar(
                    containerColor = c.headerBg,
                    windowInsets = WindowInsets.navigationBars,
                    tonalElevation = 0.dp,
                ) {
                    NAV_ITEMS.forEach { item ->
                        val selected = item.tab == currentTab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { onSelectTab(item.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.iconActive else item.iconInactive,
                                    contentDescription = if (lang == LanguageCode.FA) item.labelFa else item.labelEn,
                                )
                            },
                            label = {
                                Text(
                                    text = if (lang == LanguageCode.FA) item.labelFa else item.labelEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = c.accentBlueText,
                                selectedTextColor = c.accentBlueText,
                                indicatorColor = c.accentBlueSoft,
                                unselectedIconColor = c.textMuted,
                                unselectedTextColor = c.textMuted,
                            ),
                            modifier = Modifier.testTag(item.tag),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopAppHeader(
    lang: LanguageCode,
    onOpenSearch: () -> Unit,
) {
    val c = RgbTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.headerBg)
            .statusBarsPadding(),
    ) {
        RgbHairline(height = 2.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PrismBrandMark(size = 36.dp)
                Column {
                    Text(
                        text = "RGB Library",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = c.text,
                    )
                    Text(
                        text = tr(lang, "کتابخانهٔ شبانه و استودیوی گفت‌وگو", "Nocturnal Library & Studio"),
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textMuted,
                    )
                }
            }

            IconButton(
                onClick = onOpenSearch,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("header_search_btn"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = tr(lang, "جست‌وجوی جامع", "Universal search"),
                    tint = c.text,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        HorizontalDivider(color = c.border)
    }
}
