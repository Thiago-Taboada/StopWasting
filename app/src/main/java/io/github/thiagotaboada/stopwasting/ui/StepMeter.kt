package io.github.thiagotaboada.stopwasting.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.thiagotaboada.stopwasting.R

/** Pills filled up to [filled]. Always next to a text that says the same, so it doesn't depend on color. */
@Composable
fun SegmentMeter(filled: Int, total: Int, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(if (total > 10) 3.dp else 6.dp)) {
        repeat(total) { Segment(it < filled) }
    }
}

@Composable
private fun RowScope.Segment(on: Boolean) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.weight(1f).height(6.dp).background(if (on) colors.primary else colors.surfaceContainerHighest, CircleShape))
}

/** Position in a short sequence: "Step 1 of 2". */
@Composable
fun StepMeter(step: Int, total: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SegmentMeter(step, total, Modifier.width((total * 32).dp))
        Text(
            stringResource(R.string.step, step, total),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
