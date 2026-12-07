package ng.tnbuild.takehome.paysplit.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
fun ForgotPasswordPage(
    onBack: () -> Unit = {},
    onContinue: (String) -> Unit = {},
    onSendCode: suspend (email: String) -> Result<Unit> = { Result.success(Unit) },
    onNotAvailable: (String) -> Unit = {},
) {
    val typography = rememberAppTypography()
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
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
            title = "Forgot Password",
            subtitle = "Enter your registered email to reset password",
            onBackClick = onBack,
        )
        Spacer(modifier = Modifier.height(40.dp))
        PaySplitInputField(
            value = email,
            onValueChange = { email = it },
            placeholder = "Enter your email",
            label = "Email",
            keyboardType = KeyboardType.Email,
        )
        Spacer(modifier = Modifier.height(32.dp))
        if (error != null) {
            Text(
                text = error.orEmpty(),
                color = Color(0xFFD93025),
                style = typography.CardSubtitle.copy(fontSize = 13.sp),
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
        PrimaryButton(
            text = if (isLoading) "Sending..." else "Continue",
            onClick = {
                if (isLoading) return@PrimaryButton
                if (email.isBlank()) {
                    error = "Enter the email on your account"
                    return@PrimaryButton
                }
                scope.launch {
                    isLoading = true
                    error = null
                    onSendCode(email.trim())
                        .onSuccess {
                            isLoading = false
                            onContinue(email.trim())
                        }.onFailure {
                            isLoading = false
                            error = it.message ?: "Unable to send the reset code"
                        }
                }
            },
        )
    }
}
