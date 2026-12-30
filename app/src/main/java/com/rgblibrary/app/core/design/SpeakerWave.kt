package com.rgblibrary.app.core.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.rgblibrary.app.core.i18n.formatClock
import com.rgblibrary.app.core.theme.IbmPlexMonoFamily
import com.rgblibrary.app.core.theme.RgbTheme
import com.rgblibrary.app.domain.model.LanguageCode
import com.rgblibrary.app.domain.model.Person
import com.rgblibrary.app.domain.model.TranscriptSegment
import kotlin.math.max
import kotlin.math.roundToInt

private val WAVE_BAR_HEIGHTS = floatArrayOf(
    0.26f, 0.48f, 0.72f, 0.42f, 0.86f, 0.62f, 0.38f, 0.78f,
    0.52f, 0.92f, 0.44f, 0.68f, 0.34f, 0.74f, 0.58f, 0.40f,
)

/**
 * RGB Library visual signature: «موج گوینده‌ها» (Speaker Wave).
 * Timeline ALWAYS runs Left-To-Right even inside RTL Persian views.
 */
@Composable
fun SpeakerWave(
    segments: List<TranscriptSegment>,
    peopleById: Map<String, Person>,
    totalDurationSec: Int,
    lang: LanguageCode,
    activeSpeakerId: String?,
    onSelectSpeaker: (String?) -> Unit,
    allLabel: String,
    compact: Boolean = false,
    currentTimeSec: Int? = null,
    onSeekSec: ((Int) -> Unit)? = null,
    showLegend: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val colors = RgbTheme.colors
    val safeTotal = max(1, if (totalDurationSec > 0) totalDurationSec else (segments.maxOfOrNull { it.endSec } ?: 1))
    val uniqueSpeakers = segments.map { it.speakerId }.distinct().mapNotNull { peopleById[it] }
    val waveHeight = if (compact) 60.dp else 88.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Always LTR timeline per RGB Library specification
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(waveHeight)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                        .pointerInput(segments, safeTotal, onSeekSec, activeSpeakerId) {
                            detectTapGestures { offset ->
                                val ratio = (offset.x / max(1f, size.width.toFloat())).coerceIn(0f, 1f)
                                val sec = (ratio * safeTotal).roundToInt()
                                if (onSeekSec != null) {
                                    onSeekSec(sec)
                                } else {
                                    val hit = segments.firstOrNull { sec in it.startSec..it.endSec }
                                    if (hit != null) {
                                        onSelectSpeaker(if (activeSpeakerId == hit.speakerId) null else hit.speakerId)
                                    }
                                }
                            }
                        },
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(waveHeight)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        val w = size.width
                        val h = size.height

                        // Played wash
                        if (currentTimeSec != null) {
                            val progress = (currentTimeSec.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
                            drawRect(
                                color = colors.rgbB.copy(alpha = 0.14f),
                                topLeft = Offset.Zero,
                                size = Size(w * progress, h),
                            )
                        }

                        // Speaker waveform bars
                        segments.forEachIndexed { segIdx, seg ->
                            val speakerColor = peopleById[seg.speakerId]?.accentColor ?: colors.rgbG
                            val startFrac = (seg.startSec.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
                            val endFrac = (seg.endSec.toFloat() / safeTotal.toFloat()).coerceIn(startFrac, 1f)
                            val xStart = startFrac * w
                            val segW = max(6f, (endFrac - startFrac) * w - 4f)
                            val barSlot = 7.dp.toPx()
                            val count = max(3, (segW / barSlot).toInt())
                            val actualStep = segW / count
                            val barW = max(2.2f, actualStep * 0.56f)
                            val isMuted = activeSpeakerId != null && activeSpeakerId != seg.speakerId
                            val drawColor = if (isMuted) speakerColor.copy(alpha = 0.24f) else speakerColor

                            for (b in 0 until count) {
                                val amp = WAVE_BAR_HEIGHTS[(segIdx * 5 + b) % WAVE_BAR_HEIGHTS.size]
                                val bh = (h * amp).coerceIn(h * 0.18f, h * 0.94f)
                                val bx = xStart + b * actualStep + (actualStep - barW) / 2f
                                val by = (h - bh) / 2f
                                drawRoundRect(
                                    color = drawColor,
                                    topLeft = Offset(bx, by),
                                    size = Size(barW, bh),
                                    cornerRadius = CornerRadius(barW / 2f, barW / 2f),
                                )
                            }
                        }

                        // Active playhead
                        if (currentTimeSec != null) {
                            val progress = (currentTimeSec.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
                            val px = w * progress
                            drawRoundRect(
                                color = colors.text,
                                topLeft = Offset(px - 1.5f, 0f),
                                size = Size(3f, h),
                                cornerRadius = CornerRadius(2f, 2f),
                            )
                        }
                    }
                }

                // Always LTR time markers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formatClock(currentTimeSec ?: 0, lang),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = IbmPlexMonoFamily),
                        color = colors.textMuted,
                    )
                    Text(
                        text = formatClock(safeTotal / 2, lang),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = IbmPlexMonoFamily),
                        color = colors.textMuted,
                    )
                    Text(
                        text = formatClock(safeTotal, lang),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = IbmPlexMonoFamily),
                        color = colors.textMuted,
                    )
                }
            }
        }

        if (showLegend && uniqueSpeakers.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val allActive = activeSpeakerId == null
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (allActive) colors.accentBlue else colors.surface)
                        .border(1.dp, if (allActive) Color.Transparent else colors.border, RoundedCornerShape(10.dp))
                        .clickable { onSelectSpeaker(null) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = allLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (allActive) colors.accentBlueInk else colors.textMuted,
                    )
                }

                uniqueSpeakers.forEach { sp ->
                    val active = activeSpeakerId == sp.id
                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) colors.surfaceElevated else colors.surface)
                            .border(
                                1.dp,
                                if (active) colors.text else colors.border,
                                RoundedCornerShape(10.dp),
                            )
                            .clickable { onSelectSpeaker(if (active) null else sp.id) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(sp.accentColor),
                        )
                        Text(
                            text = sp.name.get(lang),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) colors.text else colors.textMuted,
                        )
                    }
                }
            }
        }
    }
}
