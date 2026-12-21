package io.github.thiagotaboada.stopwasting.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import io.github.thiagotaboada.stopwasting.R

/** The brand's scan frame with the crossed ring inside. Decorative: the text next to it says the state. */
@Composable
fun ScanFrame(lit: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(modifier.aspectRatio(48f / 45f)) {
        Icon(
            painterResource(R.drawable.ic_scan_brackets),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            tint = if (lit) colors.primary else colors.outlineVariant,
        )
        Icon(
            painterResource(R.drawable.ic_scan_ring),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            tint = colors.outlineVariant,
        )
    }
}
