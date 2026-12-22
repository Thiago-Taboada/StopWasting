package io.github.thiagotaboada.stopwasting.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.thiagotaboada.stopwasting.ui.theme.chartRest
import kotlin.math.roundToInt

/** Dashed line across the bars, with its name at the end. */
data class ReferenceLine(val value: Float, val name: String)

/**
 * Bars picked by tapping or sliding a finger. For the screen reader it is a slider that says
 * [selectedText], so the value never depends on seeing the chart.
 */
@Composable
fun BarChart(
    values: List<Long>,
    selected: Int,
    onSelect: (Int) -> Unit,
    label: String,
    selectedText: String,
    height: Dp,
    modifier: Modifier = Modifier,
    reference: ReferenceLine? = null,
) {
    val colors = MaterialTheme.colorScheme
    val measurer = rememberTextMeasurer()
    val lineStyle = MaterialTheme.typography.labelSmall.copy(color = colors.onSurfaceVariant)
    val pick by rememberUpdatedState { x: Float, width: Int ->
        onSelect((x / width * values.size).toInt().coerceIn(values.indices))
    }
    Canvas(
        modifier
            .fillMaxWidth()
            .height(height)
            .pointerInput(Unit) { detectTapGestures(onPress = { pick(it.x, size.width) }) }
            .pointerInput(Unit) { detectHorizontalDragGestures { change, _ -> pick(change.position.x, size.width) } }
            .semantics {
                contentDescription = label
                stateDescription = selectedText
                progressBarRangeInfo = ProgressBarRangeInfo(
                    selected.toFloat(), 0f..values.lastIndex.toFloat(), (values.size - 2).coerceAtLeast(0),
                )
                setProgress { onSelect(it.roundToInt().coerceIn(values.indices)); true }
            },
    ) {
        val max = maxOf(values.max().toFloat(), reference?.value ?: 0f, 1f)
        val slot = size.width / values.size
        val barWidth = minOf(slot - 2.dp.toPx(), 24.dp.toPx())
        val corner = CornerRadius(if (values.size > SLIM_FROM) 2.dp.toPx() else 4.dp.toPx())
        values.forEachIndexed { i, value ->
            if (value == 0L) return@forEachIndexed
            val barHeight = maxOf(size.height * value / max, 3.dp.toPx())
            val left = i * slot + (slot - barWidth) / 2
            val bar = Rect(Offset(left, size.height - barHeight), Size(barWidth, barHeight))
            drawPath(
                Path().apply { addRoundRect(RoundRect(bar, topLeft = corner, topRight = corner)) },
                color = if (i == selected) colors.primary else colors.chartRest,
            )
        }
        drawLine(colors.outlineVariant, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
        if (reference != null && reference.value > 0f) {
            val y = size.height * (1 - reference.value / max)
            drawLine(
                colors.onSurfaceVariant, Offset(0f, y), Offset(size.width, y), 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
            )
            val text = measurer.measure(reference.name, lineStyle)
            val gap = 3.dp.toPx()
            // Above the line, or below it when there is no room at the top.
            val top = (y - gap - text.size.height).takeIf { it >= 0 } ?: (y + gap)
            val at = Offset(size.width - text.size.width - gap, top)
            drawRect(colors.surface, at.copy(x = at.x - gap), Size(text.size.width + 2 * gap, text.size.height.toFloat()))
            drawText(text, topLeft = at)
        }
    }
}

private const val SLIM_FROM = 12
