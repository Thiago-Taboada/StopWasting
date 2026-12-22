package io.github.thiagotaboada.stopwasting.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/** Text with controls at its side. At large font sizes they move below instead of squeezing the text. */
@Composable
fun WrapRow(
    modifier: Modifier = Modifier,
    minTextWidth: TextUnit = 144.sp,
    controls: @Composable () -> Unit,
    text: @Composable ColumnScope.() -> Unit,
) {
    FlowRow(modifier.fillMaxWidth(), itemVerticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).widthIn(min = with(LocalDensity.current) { minTextWidth.toDp() }), content = text)
        Row(verticalAlignment = Alignment.CenterVertically) { controls() }
    }
}
