package io.github.thiagotaboada.stopwasting.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.thiagotaboada.stopwasting.R

enum class Destination(@StringRes val label: Int, @DrawableRes val icon: Int) {
    APPS(R.string.nav_apps, R.drawable.ic_apps),
    TAGS(R.string.nav_tags, R.drawable.ic_tags),
    USAGE(R.string.nav_usage, R.drawable.ic_usage),
    SETTINGS(R.string.nav_settings, R.drawable.ic_settings),
}

/** Floating pill with icons only; the selected destination also shows its name and an accent dot. */
@Composable
fun FloatingNavBar(selected: Destination, onSelect: (Destination) -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 12.dp).fillMaxWidth(),
        shape = CircleShape,
        color = colors.surfaceContainer,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.selectableGroup().heightIn(min = 60.dp).padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Destination.entries.forEach { NavItem(it, it == selected) { onSelect(it) } }
        }
    }
}

@Composable
private fun RowScope.NavItem(destination: Destination, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(destination.label)
    Column(
        modifier = Modifier
            // The active item takes the width its name needs, so it never wraps with large fonts.
            .then(if (selected) Modifier.widthIn(min = 80.dp) else Modifier.weight(1f))
            .clip(CircleShape)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = if (selected) 12.dp else 0.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        Icon(
            painterResource(destination.icon),
            contentDescription = if (selected) null else label,
            tint = if (selected) colors.primary else colors.onSurfaceVariant,
        )
        if (selected) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = colors.primary, maxLines = 1)
            Box(Modifier.size(4.dp).background(colors.primary, CircleShape))
        }
    }
}
