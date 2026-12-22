package io.github.thiagotaboada.stopwasting.ui

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import io.github.thiagotaboada.stopwasting.R
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The language the texts are shown in. The phone's one may not be translated: then the texts are
 * in English and the dates must be too.
 */
@Composable
fun appLocale(): Locale {
    val device = LocalConfiguration.current.locales[0]
    val texts = stringResource(R.string.app_locale)
    return if (device.language == texts) device else Locale.forLanguageTag(texts)
}

/** Day and month, in the order of the language: "14 dic", "Dec 14". */
@Composable
fun rememberShortDate(): DateTimeFormatter {
    val locale = appLocale()
    return remember(locale) { DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "dMMM"), locale) }
}
