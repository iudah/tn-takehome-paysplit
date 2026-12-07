package ng.tnbuild.takehome.paysplit.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import ng.tnbuild.takehome.paysplit.Colors
import ng.tnbuild.takehome.paysplit.rememberAppTypography

@Composable
fun ResetPasswordPage(
    onBack: () -> Unit = {},
    onContinue: () -> Unit = {},
    email: String = "",
    onReset: suspend (email: String, password: String) -> Result<Unit> = { _, _ -> Result.success(Unit) },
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
            title = "Reset Password",
            subtitle = "Kindly Enter your new Password",
            onBackClick = onBack,
        )
        Spacer(modifier = Modifier.height(40.dp))

        PaySplitInputField(
            value = "",
            onValueChange = {},
            placeholder = "",
            label = "Password",
            isPassword = true,
            passwordState = passwordState,
        )
        Spacer(modifier = Modifier.height(20.dp))
        PaySplitInputField(
            value = "",
            onValueChange = {},
            placeholder = "",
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
                when {
                    password.length < 8 -> {
                        error = "Password must be at least 8 characters"
                    }

                    password != confirmPassword -> {
                        error = "Passwords do not match"
                    }

                    else -> {
                        scope.launch {
                            isLoading = true
                            error = null
                            onReset(email, password)
                                .onSuccess {
                                    isLoading = false
                                    onContinue()
                                }.onFailure {
                                    isLoading = false
                                    error = it.message ?: "Unable to reset your password"
                                }
                        }
                    }
                }
            },
        )
    }
}
