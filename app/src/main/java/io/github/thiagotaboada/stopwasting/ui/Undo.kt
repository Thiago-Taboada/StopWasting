package io.github.thiagotaboada.stopwasting.ui

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import io.github.thiagotaboada.stopwasting.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Offers "Undo" for 10 seconds after a change that applies at once and can't be taken back until
 * tomorrow. It lives with the screen, so leaving it closes the offer.
 */
class UndoState(private val scope: CoroutineScope, private val snackbar: SnackbarHostState, private val label: String) {
    private var key: String? = null
    private var action: (suspend () -> Unit)? = null
    private var job: Job? = null

    fun isOpenFor(key: String) = this.key == key

    fun show(key: String, message: String, undo: suspend () -> Unit) {
        close()
        this.key = key
        action = undo
        job = scope.launch {
            // Long is 10 seconds, and more when the accessibility settings ask for it.
            val result = snackbar.showSnackbar(message, label, duration = SnackbarDuration.Long)
            if (result == SnackbarResult.ActionPerformed) undo()
            close()
        }
    }

    /** Undoes the open offer without tapping its button. */
    fun run() {
        val undo = action ?: return
        close()
        scope.launch { undo() }
    }

    private fun close() {
        key = null
        action = null
        job?.cancel()
    }
}

@Composable
fun rememberUndo(snackbar: SnackbarHostState): UndoState {
    val scope = rememberCoroutineScope()
    val label = stringResource(R.string.undo)
    return remember(snackbar, label) { UndoState(scope, snackbar, label) }
}
