package com.rgblibrary.app.core.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rgblibrary.app.core.i18n.tierLabel
import com.rgblibrary.app.core.i18n.tr
import com.rgblibrary.app.core.theme.RgbTheme
import com.rgblibrary.app.domain.model.AccessTier
import com.rgblibrary.app.domain.model.CoverPaletteKey
import com.rgblibrary.app.domain.model.LanguageCode

@Composable
fun RgbHairline(
    height: Dp = 2.5.dp,
    modifier: Modifier = Modifier,
) {
    val c = RgbTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(c.rgbR, c.rgbG, c.rgbB),
                ),
            ),
    )
}

@Composable
fun PrismBrandMark(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val c = RgbTheme.colors
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(c.surfaceElevated)
            .border(1.dp, c.border, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 0.62f)) {
            val w = this.size.width
            val h = this.size.height
            val prism = Path().apply {
                moveTo(w * 0.5f, h * 0.08f)
                lineTo(w * 0.92f, h * 0.86f)
                lineTo(w * 0.08f, h * 0.86f)
                close()
            }
            drawPath(
                path = prism,
                brush = Brush.linearGradient(
                    colors = listOf(c.rgbR, c.rgbG, c.rgbB),
                    start = Offset(0f, h),
                    end = Offset(w, 0f),
                ),
                style = Stroke(width = 2.6.dp.toPx(), join = StrokeJoin.Round),
            )
            val wave = Path().apply {
                moveTo(w * 0.28f, h * 0.68f)
                quadraticTo(w * 0.5f, h * 0.45f, w * 0.72f, h * 0.68f)
            }
            drawPath(
                path = wave,
                color = c.text,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
        }
    }
}

@Composable
fun GoogleColorBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val stroke = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Butt)
            drawArc(Color(0xFF4285F4), -35f, 95f, false, style = stroke)
            drawArc(Color(0xFF34A853), 60f, 100f, false, style = stroke)
            drawArc(Color(0xFFFBBC05), 160f, 75f, false, style = stroke)
            drawArc(Color(0xFFEA4335), 235f, 90f, false, style = stroke)
            drawLine(
                color = Color(0xFF4285F4),
                start = Offset(size.width * 0.5f, size.height * 0.5f),
                end = Offset(size.width * 0.92f, size.height * 0.5f),
                strokeWidth = 2.8.dp.toPx(),
            )
        }
    }
}

@Composable
fun AccessLabel(
    tier: AccessTier,
    lang: LanguageCode,
    modifier: Modifier = Modifier,
) {
    val c = RgbTheme.colors
    val isPublic = tier == AccessTier.FREE_INTRO || tier == AccessTier.SAMPLE || tier == AccessTier.FREE_CHAPTER
    val bgColor = if (isPublic) c.accentMintSoft else c.accentBlueSoft
    val fgColor = if (isPublic) c.accentMintText else c.accentBlueText
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = tierLabel(tier, lang),
            color = fgColor,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
        )
    }
}

@Composable
fun AvatarMonogram(
    initials: String,
    palette: CoverPaletteKey,
    accentColor: Color? = null,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier,
) {
    val spec = paletteSpec(palette)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(spec.from, spec.to)))
            .border(1.5.dp, accentColor ?: spec.accent, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials.take(2),
            color = spec.ink,
            fontWeight = FontWeight.Bold,
            style = if (size >= 48.dp) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
fun OfflineNotice(lang: LanguageCode, modifier: Modifier = Modifier) {
    val c = RgbTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.accentCoralSoft)
            .border(1.dp, c.rgbR.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = c.accentCoralText, modifier = Modifier.size(18.dp))
        Text(
            text = tr(
                lang,
                "حالت آفلاین فعال است؛ داده‌ها از حافظهٔ محلی خوانده می‌شوند.",
                "Offline mode active; reading from local repository storage.",
            ),
            style = MaterialTheme.typography.bodySmall,
            color = c.text,
        )
    }
}

@Composable
fun LoadingState(label: String, modifier: Modifier = Modifier) {
    val c = RgbTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CircularProgressIndicator(color = c.accentBlue, strokeWidth = 3.dp, modifier = Modifier.size(32.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = c.textMuted)
    }
}

@Composable
fun EmptyState(
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val c = RgbTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(16.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Outlined.Inbox, contentDescription = null, tint = c.textSubtle, modifier = Modifier.size(32.dp))
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = c.text, textAlign = TextAlign.Center)
        Text(text = description, style = MaterialTheme.typography.bodySmall, color = c.textMuted, textAlign = TextAlign.Center)
        if (actionLabel != null && onAction != null) {
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = c.accentBlue, contentColor = c.accentBlueInk),
                modifier = Modifier.padding(top = 6.dp),
            ) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun ErrorState(
    title: String,
    description: String,
    retryLabel: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = RgbTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(c.surface)
            .border(1.dp, c.rgbR.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = c.accentCoralText, modifier = Modifier.size(32.dp))
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = c.text, textAlign = TextAlign.Center)
        Text(text = description, style = MaterialTheme.typography.bodySmall, color = c.textMuted, textAlign = TextAlign.Center)
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = c.accentBlue, contentColor = c.accentBlueInk),
            modifier = Modifier.padding(top = 6.dp),
        ) {
            Text(retryLabel)
        }
    }
}
