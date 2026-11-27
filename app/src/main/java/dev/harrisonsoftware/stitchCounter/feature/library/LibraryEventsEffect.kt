package dev.harrisonsoftware.stitchCounter.feature.library

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.res.stringResource
import dev.harrisonsoftware.stitchCounter.R
import kotlinx.coroutines.flow.Flow

@Composable
internal fun LibraryEventsEffect(
    events: Flow<LibraryEvent>,
    snackbarHostState: SnackbarHostState,
    onUndoSwitchToCustomOrder: () -> Unit
) {
    val switchedToCustomOrderMessage = stringResource(R.string.snackbar_switched_to_custom_order)
    val undoLabel = stringResource(R.string.action_undo)
    val currentOnUndo by rememberUpdatedState(onUndoSwitchToCustomOrder)

    LaunchedEffect(events) {
        events.collect { event ->
            when (event) {
                LibraryEvent.SwitchedToCustomOrder -> {
                    val result = snackbarHostState.showSnackbar(
                        message = switchedToCustomOrderMessage,
                        actionLabel = undoLabel,
                        duration = SnackbarDuration.Long
                    )
                    if (result == SnackbarResult.ActionPerformed) currentOnUndo()
                }
            }
        }
    }
}
