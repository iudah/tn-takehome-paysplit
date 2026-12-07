package ng.tnbuild.takehome.paysplit.utils

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import co.touchlab.kermit.Logger
import kotlinx.coroutines.launch

@Composable
fun rememberNotAvailableHandler(snackbarHostState: SnackbarHostState): (String) -> Unit {
    val scope = rememberCoroutineScope()

    return remember(snackbarHostState, scope) {
        { actionName ->
            val message = "$actionName not available"

            Logger.i { "$message" }

            scope.launch {
                snackbarHostState.showSnackbar(
                    message = message,
                    withDismissAction = true,
                )
            }
        }
    }
}
