package io.github.thiagotaboada.stopwasting.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Full screen with the context at the top, the main thing in the middle and the ways out at the
 * bottom, within reach of the thumb. It scrolls when large fonts don't fit.
 */
@Composable
fun FocusScreen(
    top: @Composable ColumnScope.() -> Unit,
    bottom: @Composable ColumnScope.() -> Unit,
    middle: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp), content = top)
            Column(
                Modifier.fillMaxWidth().padding(vertical = 24.dp),
                Arrangement.spacedBy(20.dp),
                Alignment.CenterHorizontally,
                middle,
            )
            Column(
                Modifier.fillMaxWidth(),
                Arrangement.spacedBy(8.dp),
                Alignment.CenterHorizontally,
                bottom,
            )
        }
    }
}

/** The main message of a [FocusScreen]. */
@Composable
fun FocusHeadline(@StringRes title: Int, @StringRes detail: Int? = null, isError: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            stringResource(title),
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        if (detail != null) {
            Text(
                stringResource(detail),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.run { if (isError) error else onSurfaceVariant },
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}
