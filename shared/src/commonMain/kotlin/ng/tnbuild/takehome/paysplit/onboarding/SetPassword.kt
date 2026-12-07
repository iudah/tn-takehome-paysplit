package ng.tnbuild.takehome.paysplit.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import ng.tnbuild.takehome.paysplit.Colors
import ng.tnbuild.takehome.paysplit.rememberAppTypography

@Composable
fun SetPasswordPage(
    onBack: () -> Unit = {},
    onSuccess: () -> Unit = {},
    onSetPassword: suspend (password: String, confirmPassword: String) -> Result<Unit> = { _, _ -> Result.success(Unit) },
    onNotAvailable: (String) -> Unit = {},
) {
    val typography = rememberAppTypography()
    val scope = rememberCoroutineScope()
    val passwordState = rememberTextFieldState()
    val confirmPasswordState = rememberTextFieldState()
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Colors.Background)
                .padding(24.dp)
                .systemBarsPadding(),
    ) {
        OnboardingHeader(
            title = "Create Password",
            subtitle = "Your email is verified. Create a password to finish signing up",
            onBackClick = onBack,
        )
        Spacer(modifier = Modifier.height(40.dp))

        PaySplitInputField(
            value = "",
            onValueChange = {},
            placeholder = "At least 8 characters",
            label = "Password",
            isPassword = true,
            passwordState = passwordState,
        )
        Spacer(modifier = Modifier.height(20.dp))
        PaySplitInputField(
            value = "",
            onValueChange = {},
            placeholder = "Re-enter your password",
            label = "Confirm Password",
            isPassword = true,
            passwordState = confirmPasswordState,
        )

        if (error != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = error.orEmpty(),
                color = Color(0xFFD93025),
                style = typography.CardSubtitle.copy(fontSize = 13.sp),
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
        PrimaryButton(
            text = if (isLoading) "Saving..." else "Continue",
            onClick = {
                if (isLoading) return@PrimaryButton
                val password = passwordState.text.toString()
                val confirmPassword = confirmPasswordState.text.toString()
                val hasUppercase = password.any { it.isUpperCase() }
                val hasLowercase = password.any { it.isLowerCase() }
                val hasDigit = password.any { it.isDigit() }
                val hasSpecial = password.any { !it.isLetterOrDigit() }
                when {
                    password.length < 8 -> {
                        error = "Password must be at least 8 characters"
                    }

                    !hasUppercase || !hasLowercase || !hasDigit || !hasSpecial -> {
                        error = "Use uppercase, lowercase, a number and a special character"
                    }

                    password != confirmPassword -> {
                        error = "Passwords do not match"
                    }

                    else -> {
                        scope.launch {
                            isLoading = true
                            error = null
                            onSetPassword(password, confirmPassword)
                                .onSuccess {
                                    isLoading = false
                                    onSuccess()
                                }.onFailure {
                                    isLoading = false
                                    error = it.message ?: "Unable to set your password"
                                }
                        }
                    }
                }
            },
        )
    }
}
