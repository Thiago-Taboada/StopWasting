package io.github.thiagotaboada.stopwasting.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import io.github.thiagotaboada.stopwasting.R

enum class FrameContent { NONE, RING, TAG }

/** The brand's scan frame, usually with the crossed ring inside. Decorative: the text next to it says the state. */
@Composable
fun ScanFrame(lit: Boolean, modifier: Modifier = Modifier, content: FrameContent = FrameContent.RING) {
    val colors = MaterialTheme.colorScheme
    Box(modifier.aspectRatio(48f / 45f)) {
        Icon(
            painterResource(R.drawable.ic_scan_brackets),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            tint = if (lit) colors.primary else colors.outlineVariant,
        )
        if (content != FrameContent.NONE) {
            Icon(
                painterResource(if (content == FrameContent.TAG) R.drawable.ic_scan_tag else R.drawable.ic_scan_ring),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                tint = if (content == FrameContent.TAG) colors.primary else colors.outlineVariant,
            )
        }
    }
}

/** The frame as the main element of a screen. It shrinks with large fonts, because the text matters more. */
@Composable
fun HeroScanFrame(lit: Boolean, modifier: Modifier = Modifier, content: FrameContent = FrameContent.RING) {
    val width = (232 / LocalDensity.current.fontScale).coerceIn(136f, 232f)
    ScanFrame(lit, modifier.width(width.dp), content)
}

/** A countdown inside the frame, which keeps its size so the time always fits. Lit when it is over. */
@Composable
fun CountdownFrame(
    time: String,
    modifier: Modifier = Modifier,
    lit: Boolean = false,
    style: TextStyle = MaterialTheme.typography.displayMedium,
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        ScanFrame(lit, Modifier.width(232.dp), FrameContent.NONE)
        Text(time, style = style.copy(fontFeatureSettings = "tnum"), maxLines = 1)
    }
}
