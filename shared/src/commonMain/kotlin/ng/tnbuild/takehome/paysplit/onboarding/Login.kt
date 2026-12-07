package ng.tnbuild.takehome.paysplit.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import paysplit.shared.generated.resources.Res
import paysplit.shared.generated.resources.eye_outline
import paysplit.shared.generated.resources.eye_slash
import paysplit.shared.generated.resources.scan_linear

@OptIn(ExperimentalResourceApi::class)
@Composable
fun LoginPage(
    onLoginSuccess: () -> Unit = { },
    onLogin: suspend (email: String, password: String) -> Result<Unit> = { _, _ -> Result.success(Unit) },
    onSignUpClick: () -> Unit = { },
    onForgotPasswordClick: () -> Unit = { },
    onSwitchAccountClick: () -> Unit = { /* Action Unavailable Snackbar/Toast*/ },
    onNotAvailable: (String) -> Unit = {},
) {
    val typography = rememberAppTypography()
    val scope = rememberCoroutineScope()

    // States for text fields
    var email by remember { mutableStateOf("") }
    val passwordState = rememberTextFieldState()
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    // Main layout container
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Colors.Background)
                .padding(horizontal = 24.dp)
                .systemBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        // Top Header: Don't have an account? Sign Up
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                Text(
                    text = "Don't have an account? ",
                    style =
                        typography.CardSubtitle.copy(
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp,
                            color = Colors.TextPrimary,
                        ),
                )
                Text(
                    text =
                        "Sign Up",
                    style =
                        typography.CardSubtitle.copy(
                            color = Colors.Blue500,
                            fontWeight = FontWeight.Medium,
                        ),
                    modifier = Modifier.clickable { onSignUpClick() },
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Welcome back title
        Text(
            text = "Welcome back!",
            style =
                typography.CardTitle.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Colors.TextPrimary,
                ),
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Subtitle
        Text(
            text = "Enter your details, to log in to your account",
            style =
                typography.CardSubtitle.copy(
                    fontSize = 14.sp,
                    color = Colors.Gray600,
                ),
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Email Input
        PaySplitInputField(
            value = email,
            onValueChange = { email = it },
            label = "Email",
            placeholder = "Enter your email",
            keyboardType = KeyboardType.Email,
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Password Input
        PaySplitInputField(
            value = "",
            label = "Password",
            placeholder = "",
            isPassword = true,
            passwordState = passwordState,
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Forgot Password
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Text(
                text = "Forgot password",
                style =
                    typography.CardSubtitle.copy(
                        color = Colors.Blue500,
                        fontWeight = FontWeight.Medium,
                    ),
                modifier = Modifier.clickable { onForgotPasswordClick() },
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (error != null) {
            Text(
                text = error.orEmpty(),
                color = Color(0xFFD93025),
                style = typography.CardSubtitle.copy(fontSize = 13.sp),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Login Button
        Button(
            onClick = {
                if (isLoading) return@Button
                val currentPassword = passwordState.text.toString()
                if (email.isBlank() || currentPassword.isBlank()) {
                    error = "Enter your email and password"
                    return@Button
                }
                scope.launch {
                    isLoading = true
                    error = null
                    onLogin(email.trim(), currentPassword)
                        .onSuccess {
                            isLoading = false
                            onLoginSuccess()
                        }.onFailure {
                            isLoading = false
                            error = it.message ?: "Unable to log in"
                        }
                }
            },
            enabled = !isLoading,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Colors.Blue500),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text(
                text = if (isLoading) "Logging in..." else "Login",
                style =
                    typography.LargeButton.copy(
                        color = Colors.White,
                        fontSize = 16.sp,
                    ),
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Biometric Login Icon
        IconButton(onClick = {
            // Handle Biometric Login
        }, modifier = Modifier.size(48.dp).background(Colors.Blue50, RoundedCornerShape(8.dp))) {
            Icon(
                painter = painterResource(Res.drawable.scan_linear),
                contentDescription = "Login with biometricsCustomInputField",
                tint = Colors.Blue500,
                modifier =
                    Modifier
                        .size(24.dp),
            )
        }

        Spacer(modifier = Modifier.weight(1f)) // Pushes footer to the bottom

        // Footer: Not Progress? Switch Account
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Not Progress? ",
                    style =
                        typography.CardSubtitle.copy(
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp,
                            color = Colors.TextPrimary,
                        ),
                )
                Text(
                    text = "Switch Account",
                    style =
                        typography.CardSubtitle.copy(
                            color = Colors.Blue500,
                            fontWeight = FontWeight.Medium,
                        ),
                    modifier =
                        Modifier.clickable {
                            // onSwitchAccountClick()

                            onNotAvailable("Switch Account")
                        },
                )
            }
        }
    }
}
