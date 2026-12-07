package ng.tnbuild.takehome.paysplit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import co.touchlab.kermit.platformLogWriter
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import ng.tnbuild.takehome.paysplit.onboarding.ForgotPasswordPage
import ng.tnbuild.takehome.paysplit.onboarding.LoginPage
import org.jetbrains.compose.resources.painterResource
import paysplit.shared.generated.resources.Res
import paysplit.shared.generated.resources.paysplit_logo

@Composable
@Preview
fun App(onReady: () -> Unit = {}) {
    MaterialTheme {
        var showSplash by remember { mutableStateOf(true) }

        LaunchedEffect(Unit) {
            Logger.setLogWriters(platformLogWriter())
            Logger.setTag("PaySplit")
            Logger.setMinSeverity(Severity.Warn)

            showSplash = false
            onReady()
        }

        Column(
            modifier =
                Modifier
                    .background(Colors.SurfaceWhite)
                    .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Crossfade(
                targetState = showSplash,
                animationSpec = tween(400),
                label = "splash",
            ) { isSplash ->
                if (isSplash) {
                    SplashScreen()
                } else {
                    MainContent()
                }
            }
        }
    }
}

@Composable
private fun SplashScreen() {
    Column(
        modifier = Modifier.fillMaxSize().background(Colors.Blue500),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(Res.drawable.paysplit_logo),
            contentDescription = "PaySplit",
            modifier = Modifier.fillMaxWidth(0.5f),
        )
    }
}
