package io.github.thiagotaboada.stopwasting.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.thiagotaboada.stopwasting.R
import io.github.thiagotaboada.stopwasting.apps.AppRow
import io.github.thiagotaboada.stopwasting.apps.BlockedAppsStore
import io.github.thiagotaboada.stopwasting.apps.Loading
import io.github.thiagotaboada.stopwasting.apps.Note
import io.github.thiagotaboada.stopwasting.apps.SearchField
import io.github.thiagotaboada.stopwasting.apps.matching
import io.github.thiagotaboada.stopwasting.apps.rememberLaunchableApps
import io.github.thiagotaboada.stopwasting.nfc.NfcScanEffect
import io.github.thiagotaboada.stopwasting.nfc.TagStore
import io.github.thiagotaboada.stopwasting.nfc.openNfcSettings
import io.github.thiagotaboada.stopwasting.nfc.rememberNfcEnabled
import io.github.thiagotaboada.stopwasting.rules.TagRules
import io.github.thiagotaboada.stopwasting.ui.FocusHeadline
import io.github.thiagotaboada.stopwasting.ui.FocusScreen
import io.github.thiagotaboada.stopwasting.ui.FrameContent
import io.github.thiagotaboada.stopwasting.ui.HeroScanFrame
import io.github.thiagotaboada.stopwasting.ui.ScreenTitle
import io.github.thiagotaboada.stopwasting.ui.StepMeter
import kotlinx.coroutines.launch

private enum class Step { WELCOME, PERMISSIONS, TAG, APPS, DONE }

private const val STEPS = 3

/** Sets the app up for real, step by step: permissions, tag and apps. Tag and apps can be left for later. */
@Composable
fun FirstRunScreen(status: PermissionStatus, onPermissionChanged: () -> Unit, onFinish: () -> Unit) {
    val context = LocalContext.current
    val tagStore = remember { TagStore(context) }
    val paired by tagStore.paired.collectAsState(initial = null)
    val hasTag = paired?.isNotEmpty() == true
    var step by rememberSaveable { mutableStateOf(Step.WELCOME) }
    val scope = rememberCoroutineScope()

    BackHandler(enabled = step != Step.WELCOME) {
        step = when (step) {
            Step.WELCOME, Step.PERMISSIONS -> Step.WELCOME
            Step.TAG -> Step.PERMISSIONS
            // A paired tag has nothing left to do in its step.
            Step.APPS -> if (hasTag) Step.PERMISSIONS else Step.TAG
            Step.DONE -> Step.APPS
        }
    }

    when (step) {
        Step.WELCOME -> WelcomeStep(onStart = { step = Step.PERMISSIONS })
        Step.PERMISSIONS -> OnboardingScreen(
            status = status,
            onPermissionChanged = onPermissionChanged,
            onContinue = { step = Step.TAG },
            step = { StepMeter(1, STEPS) },
        )
        Step.TAG -> {
            LaunchedEffect(hasTag) { if (hasTag) step = Step.APPS }
            TagStep(
                onTag = { uid ->
                    val current = paired.orEmpty()
                    val result = TagRules.onScan(TagRules.startAdd(current), uid, current)
                    if (result.paired != current) scope.launch { tagStore.save(result.paired) }
                },
                onSkip = { step = Step.APPS },
            )
        }
        // Without a tag nothing is blocked yet, so the advice about keeping it away makes no sense.
        Step.APPS -> AppsStep(onNext = { if (hasTag) step = Step.DONE else onFinish() })
        Step.DONE -> DoneStep(onFinish)
    }
}

@Composable
private fun WelcomeStep(onStart: () -> Unit) {
    FocusScreen(top = {}, bottom = { WideButton(stringResource(R.string.welcome_start), onStart) }) {
        HeroScanFrame(lit = true)
        FocusHeadline(R.string.welcome_title, R.string.welcome_body)
    }
}

@Composable
private fun TagStep(onTag: (String) -> Unit, onSkip: () -> Unit) {
    val context = LocalContext.current
    val nfcEnabled = rememberNfcEnabled()
    NfcScanEffect(enabled = true, onTag = onTag)
    FocusScreen(
        top = {
            StepMeter(2, STEPS)
            ScreenTitle(stringResource(R.string.first_tag_title))
        },
        bottom = { TextButton(onClick = onSkip) { Text(stringResource(R.string.not_now)) } },
    ) {
        HeroScanFrame(lit = nfcEnabled, content = if (nfcEnabled) FrameContent.TAG else FrameContent.NONE)
        Text(
            stringResource(if (nfcEnabled) R.string.tags_prompt_first else R.string.tags_nfc_off),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        if (!nfcEnabled) {
            Button(onClick = { openNfcSettings(context) }) { Text(stringResource(R.string.nfc_open_settings)) }
        }
    }
}

/** Nothing is blocked until the button is pressed, so a wrong tap here costs nothing. */
@Composable
private fun AppsStep(onNext: () -> Unit) {
    val context = LocalContext.current
    val store = remember { BlockedAppsStore(context) }
    val apps = rememberLaunchableApps()
    var chosen by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var query by rememberSaveable { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        LazyColumn(Modifier.weight(1f)) {
            item(key = "title") {
                Column(
                    Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    StepMeter(3, STEPS)
                    ScreenTitle(stringResource(R.string.first_apps_title))
                }
            }
            item(key = "search") { SearchField(query, onChange = { query = it }) }
            val found = apps?.matching(query)
            if (found == null) {
                item(key = "loading") { Loading() }
            } else if (found.isEmpty()) {
                item(key = "none") { Note(stringResource(R.string.apps_no_results)) }
            } else {
                items(found, key = { it.packageName }) { app ->
                    AppRow(app, blocked = app.packageName in chosen, leaving = false) { on ->
                        chosen = if (on) chosen + app.packageName else chosen - app.packageName
                    }
                }
            }
        }
        Column(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (chosen.isEmpty()) {
                TextButton(onClick = onNext) { Text(stringResource(R.string.not_now)) }
            } else {
                WideButton(pluralStringResource(R.plurals.first_apps_confirm, chosen.size, chosen.size)) {
                    scope.launch {
                        chosen.forEach { store.block(it) }
                        onNext()
                    }
                }
            }
        }
    }
}

@Composable
private fun DoneStep(onFinish: () -> Unit) {
    FocusScreen(top = {}, bottom = { WideButton(stringResource(R.string.done), onFinish) }) {
        HeroScanFrame(lit = true, content = FrameContent.TAG)
        FocusHeadline(R.string.first_done_title, R.string.first_done_body)
    }
}

@Composable
private fun WideButton(text: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text(text, textAlign = TextAlign.Center)
    }
}
