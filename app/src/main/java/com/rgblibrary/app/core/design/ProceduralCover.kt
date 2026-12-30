package com.rgblibrary.app.core.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rgblibrary.app.core.theme.IbmPlexMonoFamily
import com.rgblibrary.app.domain.model.CoverMotif
import com.rgblibrary.app.domain.model.CoverPaletteKey

data class CoverPaletteSpec(
    val from: Color,
    val to: Color,
    val ink: Color,
    val accent: Color,
    val secondary: Color,
    val subtle: Color,
)

fun paletteSpec(key: CoverPaletteKey): CoverPaletteSpec = when (key) {
    CoverPaletteKey.INDIGO_AMBER -> CoverPaletteSpec(
        from = Color(0xFF161B38),
        to = Color(0xFF0B0D1B),
        ink = Color(0xFFF5F0E6),
        accent = Color(0xFFF2A93B),
        secondary = Color(0xFF3CC8B4),
        subtle = Color(0x38F2A93B),
    )
    CoverPaletteKey.MIDNIGHT_TEAL -> CoverPaletteSpec(
        from = Color(0xFF102833),
        to = Color(0xFF0A161D),
        ink = Color(0xFFEEF7F5),
        accent = Color(0xFF3CC8B4),
        secondary = Color(0xFFF2A93B),
        subtle = Color(0x383CC8B4),
    )
    CoverPaletteKey.CEDAR_GOLD -> CoverPaletteSpec(
        from = Color(0xFF38251C),
        to = Color(0xFF1C130E),
        ink = Color(0xFFFAF3E7),
        accent = Color(0xFFE9B45A),
        secondary = Color(0xFF3CC8B4),
        subtle = Color(0x38E9B45A),
    )
    CoverPaletteKey.PLUM_CORAL -> CoverPaletteSpec(
        from = Color(0xFF311B33),
        to = Color(0xFF170E1A),
        ink = Color(0xFFFBF1F3),
        accent = Color(0xFFE8705F),
        secondary = Color(0xFFF2A93B),
        subtle = Color(0x3DE8705F),
    )
    CoverPaletteKey.SLATE_JADE -> CoverPaletteSpec(
        from = Color(0xFF1F2A38),
        to = Color(0xFF101620),
        ink = Color(0xFFF0F3F7),
        accent = Color(0xFF6BD4C1),
        secondary = Color(0xFFE8705F),
        subtle = Color(0x336BD4C1),
    )
    CoverPaletteKey.COBALT_SAND -> CoverPaletteSpec(
        from = Color(0xFF16284F),
        to = Color(0xFF0B142B),
        ink = Color(0xFFF4F1E8),
        accent = Color(0xFFEAC286),
        secondary = Color(0xFF6EA8FE),
        subtle = Color(0x38EAC286),
    )
    CoverPaletteKey.ESPRESSO_OCHRE -> CoverPaletteSpec(
        from = Color(0xFF2E231D),
        to = Color(0xFF14100E),
        ink = Color(0xFFF7EFE3),
        accent = Color(0xFFDFA044),
        secondary = Color(0xFFE8705F),
        subtle = Color(0x38DFA044),
    )
    CoverPaletteKey.FOREST_PEARL -> CoverPaletteSpec(
        from = Color(0xFF17302A),
        to = Color(0xFF0B1A16),
        ink = Color(0xFFF2F5F0),
        accent = Color(0xFF7CD3AE),
        secondary = Color(0xFFF2A93B),
        subtle = Color(0x387CD3AE),
    )
}

enum class CoverSize { SM, MD, LG, WIDE }

@Composable
fun ProceduralCover(
    title: String,
    motif: CoverMotif,
    palette: CoverPaletteKey,
    author: String? = null,
    size: CoverSize = CoverSize.MD,
    modifier: Modifier = Modifier,
) {
    val p = paletteSpec(palette)
    val aspect = if (size == CoverSize.WIDE) 16f / 9f else 3f / 4f
    val corner = if (size == CoverSize.SM) 10.dp else 14.dp

    Box(
        modifier = modifier
            .aspectRatio(aspect)
            .clip(RoundedCornerShape(corner))
            .background(
                Brush.linearGradient(
                    colors = listOf(p.from, p.to),
                ),
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawMotif(motif, p)
            // Spine shadow along left edge
            drawRect(
                brush = Brush.horizontalGradient(
                    0f to Color.Black.copy(alpha = 0.34f),
                    0.06f to Color.White.copy(alpha = 0.06f),
                    0.14f to Color.Transparent,
                ),
            )
            // Top and bottom legibility gradient
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 0.28f),
                    0.45f to Color.Transparent,
                    1f to Color.Black.copy(alpha = 0.50f),
                ),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (size == CoverSize.SM) 8.dp else 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .width(if (size == CoverSize.SM) 16.dp else 22.dp)
                        .height(if (size == CoverSize.SM) 3.dp else 4.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(p.accent),
                )
                Text(
                    text = "RGB",
                    fontFamily = IbmPlexMonoFamily,
                    fontSize = if (size == CoverSize.SM) 7.5.sp else 9.sp,
                    letterSpacing = 1.4.sp,
                    color = p.ink.copy(alpha = 0.78f),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    color = p.ink,
                    maxLines = if (size == CoverSize.LG) 3 else 2,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Bold,
                    style = when (size) {
                        CoverSize.LG -> MaterialTheme.typography.titleLarge
                        CoverSize.SM -> MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            fontFamily = MaterialTheme.typography.bodyMedium.fontFamily,
                        )
                        else -> MaterialTheme.typography.titleSmall
                    },
                )
                if (!author.isNullOrBlank() && size != CoverSize.SM) {
                    Text(
                        text = author,
                        color = p.ink.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.5.sp),
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawMotif(motif: CoverMotif, p: CoverPaletteSpec) {
    val sx = size.width / 200f
    val sy = size.height / 260f
    val minS = minOf(sx, sy)

    fun pt(x: Float, y: Float) = Offset(x * sx, y * sy)

    when (motif) {
        CoverMotif.WAVES -> {
            val path1 = Path().apply {
                moveTo(-10f * sx, 170f * sy)
                quadraticTo(45f * sx, 120f * sy, 100f * sx, 165f * sy)
                quadraticTo(155f * sx, 210f * sy, 210f * sx, 160f * sy)
            }
            val path2 = Path().apply {
                moveTo(-10f * sx, 192f * sy)
                quadraticTo(45f * sx, 142f * sy, 100f * sx, 187f * sy)
                quadraticTo(155f * sx, 232f * sy, 210f * sx, 182f * sy)
            }
            val path3 = Path().apply {
                moveTo(-10f * sx, 214f * sy)
                quadraticTo(45f * sx, 164f * sy, 100f * sx, 209f * sy)
                quadraticTo(155f * sx, 254f * sy, 210f * sx, 204f * sy)
            }
            drawPath(path1, p.accent.copy(alpha = 0.85f), style = Stroke(width = 2.2f * minS))
            drawPath(path2, p.secondary.copy(alpha = 0.72f), style = Stroke(width = 1.8f * minS))
            drawPath(path3, p.ink.copy(alpha = 0.28f), style = Stroke(width = 1.2f * minS))
            drawCircle(p.subtle, radius = 34f * minS, center = pt(152f, 64f))
            drawCircle(p.accent.copy(alpha = 0.6f), radius = 16f * minS, center = pt(152f, 64f), style = Stroke(1.4f * minS))
        }
        CoverMotif.ASTROLABE -> {
            val c = pt(100f, 138f)
            drawCircle(p.accent.copy(alpha = 0.5f), radius = 74f * minS, center = c, style = Stroke(1.5f * minS))
            drawCircle(
                p.ink.copy(alpha = 0.3f),
                radius = 52f * minS,
                center = c,
                style = Stroke(1.2f * minS, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f))),
            )
            drawCircle(p.subtle, radius = 28f * minS, center = c)
            drawLine(p.secondary.copy(alpha = 0.55f), pt(22f, 138f), pt(178f, 138f), strokeWidth = 1.3f * minS)
            drawLine(p.accent.copy(alpha = 0.48f), pt(100f, 54f), pt(100f, 222f), strokeWidth = 1.3f * minS)
            drawCircle(p.accent, radius = 5f * minS, center = pt(136f, 100f))
        }
        CoverMotif.ARCHES -> {
            listOf(Triple(64f, 146f, p.accent.copy(alpha = 0.72f)), Triple(42f, 152f, p.secondary.copy(alpha = 0.6f)), Triple(22f, 158f, p.ink.copy(alpha = 0.32f))).forEachIndexed { idx, (r, topY, col) ->
                val left = (100f - r) * sx
                val right = (100f + r) * sx
                val arch = Path().apply {
                    moveTo(left, size.height)
                    lineTo(left, topY * sy)
                    quadraticTo(100f * sx, (topY - r * 1.15f) * sy, right, topY * sy)
                    lineTo(right, size.height)
                }
                if (idx == 1) drawPath(arch, p.subtle)
                drawPath(arch, col, style = Stroke(width = (1.8f - idx * 0.3f) * minS))
            }
        }
        CoverMotif.FOLIOS -> {
            rotate(degrees = -10f, pivot = pt(76f, 155f)) {
                drawRoundRect(
                    color = p.subtle,
                    topLeft = pt(34f, 96f),
                    size = Size(84f * sx, 118f * sy),
                    cornerRadius = CornerRadius(6f * minS, 6f * minS),
                )
            }
            rotate(degrees = 8f, pivot = pt(112f, 149f)) {
                drawRoundRect(
                    color = p.accent.copy(alpha = 0.75f),
                    topLeft = pt(70f, 90f),
                    size = Size(84f * sx, 118f * sy),
                    cornerRadius = CornerRadius(6f * minS, 6f * minS),
                    style = Stroke(width = 1.8f * minS),
                )
                drawLine(p.secondary.copy(alpha = 0.75f), pt(90f, 126f), pt(136f, 126f), strokeWidth = 2f * minS)
                drawLine(p.ink.copy(alpha = 0.4f), pt(90f, 144f), pt(126f, 144f), strokeWidth = 1.4f * minS)
            }
        }
        CoverMotif.MERIDIAN -> {
            drawOval(p.subtle, topLeft = pt(30f, 75f), size = Size(140f * sx, 140f * sy))
            drawOval(p.accent.copy(alpha = 0.65f), topLeft = pt(30f, 75f), size = Size(140f * sx, 140f * sy), style = Stroke(1.6f * minS))
            drawOval(p.ink.copy(alpha = 0.3f), topLeft = pt(56f, 75f), size = Size(88f * sx, 140f * sy), style = Stroke(1.2f * minS))
            drawOval(p.secondary.copy(alpha = 0.52f), topLeft = pt(80f, 75f), size = Size(40f * sx, 140f * sy), style = Stroke(1.3f * minS))
            drawOval(p.ink.copy(alpha = 0.3f), topLeft = pt(30f, 123f), size = Size(140f * sx, 44f * sy), style = Stroke(1.2f * minS))
        }
        CoverMotif.HORIZON -> {
            drawRect(p.subtle, topLeft = pt(0f, 168f), size = Size(size.width, 92f * sy))
            drawCircle(p.accent.copy(alpha = 0.85f), radius = 44f * minS, center = pt(100f, 168f))
            drawLine(p.ink.copy(alpha = 0.7f), pt(16f, 168f), pt(184f, 168f), strokeWidth = 1.8f * minS)
            drawLine(p.secondary.copy(alpha = 0.65f), pt(36f, 186f), pt(164f, 186f), strokeWidth = 1.4f * minS)
            drawLine(p.ink.copy(alpha = 0.35f), pt(56f, 204f), pt(144f, 204f), strokeWidth = 1.1f * minS)
        }
        CoverMotif.PLEATS -> {
            val t1 = Path().apply { moveTo(10f * sx, 250f * sy); lineTo(58f * sx, 92f * sy); lineTo(106f * sx, 250f * sy); close() }
            val t2 = Path().apply { moveTo(62f * sx, 250f * sy); lineTo(112f * sx, 78f * sy); lineTo(162f * sx, 250f * sy); close() }
            val t3 = Path().apply { moveTo(108f * sx, 250f * sy); lineTo(156f * sx, 112f * sy); lineTo(204f * sx, 250f * sy); close() }
            drawPath(t1, p.subtle)
            drawPath(t1, p.accent.copy(alpha = 0.48f), style = Stroke(1.3f * minS))
            drawPath(t2, p.secondary.copy(alpha = 0.65f), style = Stroke(1.7f * minS))
            drawPath(t3, p.subtle)
            drawPath(t3, p.ink.copy(alpha = 0.28f), style = Stroke(1.2f * minS))
        }
        CoverMotif.CONSTELLATION -> {
            val pts1 = listOf(pt(34f, 116f), pt(78f, 94f), pt(128f, 136f), pt(164f, 88f))
            val pts2 = listOf(pt(78f, 94f), pt(98f, 176f), pt(154f, 196f))
            for (i in 0 until pts1.lastIndex) {
                drawLine(p.accent.copy(alpha = 0.65f), pts1[i], pts1[i + 1], strokeWidth = 1.4f * minS)
            }
            for (i in 0 until pts2.lastIndex) {
                drawLine(p.secondary.copy(alpha = 0.55f), pts2[i], pts2[i + 1], strokeWidth = 1.3f * minS)
            }
            drawCircle(p.ink, radius = 4f * minS, center = pts1[0])
            drawCircle(p.accent, radius = 5.5f * minS, center = pts1[1])
            drawCircle(p.secondary, radius = 4.5f * minS, center = pts1[2])
            drawCircle(p.ink, radius = 4f * minS, center = pts1[3])
            drawCircle(p.accent.copy(alpha = 0.85f), radius = 4.5f * minS, center = pts2[1])
            drawCircle(p.ink.copy(alpha = 0.75f), radius = 3.5f * minS, center = pts2[2])
        }
    }
}
