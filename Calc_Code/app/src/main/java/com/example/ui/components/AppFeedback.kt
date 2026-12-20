package com.example.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * The app's one voice for "what just happened". Every screen reports through the same host,
 * so feedback always sits in the same place, in the same tone, with the same way back:
 * Undo for a delete, Swap for two dates out of order, Open settings for a blocked permission.
 */
class AppMessenger(
    private val scope: CoroutineScope,
    val host: SnackbarHostState,
) {
    fun tell(
        message: String,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null,
    ) {
        scope.launch {
            // The newest state wins: a message still on screen gives way to the new one.
            host.currentSnackbarData?.dismiss()
            val result = host.showSnackbar(
                message = message,
                actionLabel = actionLabel,
                withDismissAction = actionLabel == null,
                duration = if (actionLabel != null) SnackbarDuration.Long else SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) onAction?.invoke()
        }
    }
}

/** A silent messenger for previews; the running app provides the real one from MainActivity. */
val LocalAppMessenger = staticCompositionLocalOf {
    AppMessenger(CoroutineScope(SupervisorJob()), SnackbarHostState())
}

@Composable
fun rememberAppMessenger(): AppMessenger {
    val scope = rememberCoroutineScope()
    val host = remember { SnackbarHostState() }
    return remember(scope, host) { AppMessenger(scope, host) }
}

/** The snackbar itself: the design's 16dp card, with the action in the accent colour. */
@Composable
fun AppSnackbarHost(messenger: AppMessenger, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    SnackbarHost(hostState = messenger.host, modifier = modifier) { data ->
        Snackbar(
            snackbarData = data,
            modifier = Modifier.padding(horizontal = 4.dp),
            shape = RoundedCornerShape(16.dp),
            containerColor = scheme.inverseSurface,
            contentColor = scheme.inverseOnSurface,
            actionColor = scheme.inversePrimary,
            actionContentColor = scheme.inversePrimary,
            dismissActionContentColor = scheme.inverseOnSurface,
        )
    }
}
