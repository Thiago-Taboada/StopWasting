package io.github.thiagotaboada.stopwasting.ui.theme

import android.graphics.Color.TRANSPARENT
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import io.github.thiagotaboada.stopwasting.R

// Paleta de DESIGN.md, sacada del icono. Los pares texto/fondo cumplen WCAG AA en los dos esquemas.
// Sin Dynamic Color a propósito: la identidad de marca manda sobre el fondo de pantalla.
private val LightColors = lightColorScheme(
    primary = Color(0xFF1B6B3A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB4F2C1),
    onPrimaryContainer = Color(0xFF00210F),
    inversePrimary = Color(0xFF4CD478),
    secondary = Color(0xFF4F6353),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD1E8D3),
    onSecondaryContainer = Color(0xFF0C1F12),
    tertiary = Color(0xFF3A6470),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFBEEAF7),
    onTertiaryContainer = Color(0xFF001F27),
    background = Color(0xFFF6FBF5),
    onBackground = Color(0xFF142019),
    surface = Color(0xFFF6FBF5),
    onSurface = Color(0xFF142019),
    surfaceVariant = Color(0xFFDDE7DE),
    onSurfaceVariant = Color(0xFF3F4D43),
    surfaceTint = Color(0xFF1B6B3A),
    inverseSurface = Color(0xFF142019),
    inverseOnSurface = Color(0xFFF6FBF5),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF6F7E73),
    outlineVariant = Color(0xFFBFCCC2),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFF6FBF5),
    surfaceDim = Color(0xFFD6DDD6),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFE9F1E9),
    surfaceContainer = Color(0xFFE9F1E9),
    surfaceContainerHigh = Color(0xFFE3ECE4),
    surfaceContainerHighest = Color(0xFFDDE7DE),
)

// El oscuro parte del fondo del icono, no es una inversión del claro.
private val DarkColors = darkColorScheme(
    primary = Color(0xFF4CD478),
    onPrimary = Color(0xFF00391B),
    primaryContainer = Color(0xFF00532A),
    onPrimaryContainer = Color(0xFFD0FDD7),
    inversePrimary = Color(0xFF1B6B3A),
    secondary = Color(0xFFB5CCB8),
    onSecondary = Color(0xFF213527),
    secondaryContainer = Color(0xFF374B3C),
    onSecondaryContainer = Color(0xFFD1E8D3),
    tertiary = Color(0xFFA2CEDB),
    onTertiary = Color(0xFF023640),
    tertiaryContainer = Color(0xFF214C57),
    onTertiaryContainer = Color(0xFFBEEAF7),
    background = Color(0xFF032311),
    onBackground = Color(0xFFDCEFE0),
    surface = Color(0xFF032311),
    onSurface = Color(0xFFDCEFE0),
    surfaceVariant = Color(0xFF1C452D),
    onSurfaceVariant = Color(0xFFA9C3AF),
    surfaceTint = Color(0xFF4CD478),
    inverseSurface = Color(0xFFDCEFE0),
    inverseOnSurface = Color(0xFF032311),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF73907A),
    outlineVariant = Color(0xFF2C4A35),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF1F4A30),
    surfaceDim = Color(0xFF032311),
    surfaceContainerLowest = Color(0xFF021A0C),
    surfaceContainerLow = Color(0xFF0B301B),
    surfaceContainer = Color(0xFF0B301B),
    surfaceContainerHigh = Color(0xFF133A23),
    surfaceContainerHighest = Color(0xFF1C452D),
)

/** Bars that aren't selected: a quieter green with 3:1 contrast against the background. */
val ColorScheme.chartRest: Color
    get() = if (surface.luminance() > 0.5f) Color(0xFF58946E) else Color(0xFF2F7A4A)

private val BrandFont = FontFamily(Font(R.font.schibsted_grotesk_semibold, FontWeight.SemiBold))

private fun TextStyle.brand(tracking: Float = 0f) =
    copy(fontFamily = BrandFont, fontWeight = FontWeight.SemiBold, letterSpacing = tracking.em)

// La fuente de marca solo entra en títulos y cifras grandes; el resto sigue en la del sistema.
private val AppTypography = Typography().run {
    copy(
        displayMedium = displayMedium.brand(-0.01f),
        headlineLarge = headlineLarge.brand(-0.01f),
        headlineMedium = headlineMedium.brand(-0.005f),
        headlineSmall = headlineSmall.brand(),
    )
}

/** The app theme, in the mode chosen in Settings. Also keeps the system bar icons readable. */
@Composable
fun StopWastingTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val mode by remember { ThemeStore(context).mode }.collectAsState(initial = null)
    val dark = when (mode ?: return) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val activity = LocalActivity.current as? ComponentActivity
    LaunchedEffect(dark) {
        val style = SystemBarStyle.auto(TRANSPARENT, TRANSPARENT) { dark }
        activity?.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
