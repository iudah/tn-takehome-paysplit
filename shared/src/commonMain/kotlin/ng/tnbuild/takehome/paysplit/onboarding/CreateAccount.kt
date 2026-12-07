package ng.tnbuild.takehome.paysplit.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import org.jetbrains.compose.resources.painterResource
import paysplit.shared.generated.resources.Res
import paysplit.shared.generated.resources.back

@Composable
fun CreateAccountPage(
    onBack: () -> Unit = {},
    onLoginClick: () -> Unit = { },
    onSignUp: suspend (firstName: String, lastName: String, email: String) -> Result<Unit> = { _, _, _ -> Result.success(Unit) },
    onAccountCreated: (String) -> Unit = {},
    onNotAvailable: (String) -> Unit = {},
) {
    val typography = rememberAppTypography()
    val scope = rememberCoroutineScope()
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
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
        Box(modifier = Modifier.fillMaxWidth()) {
            IconButton(
                onClick = onBack,
                modifier =
                    Modifier
                        .align(Alignment.CenterStart)
                        .size(44.dp),
            ) {
                Image(
                    painter = painterResource(Res.drawable.back),
                    contentDescription = "Back",
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                    Text(
                        text = "Already have an account? ",
                        style =
                            typography.CardSubtitle.copy(
                                textAlign = TextAlign.Center,
                                fontSize = 14.sp,
                                color = Colors.TextPrimary,
                            ),
                    )
                    Text(
                        text =
                            "Login",
                        style =
                            typography.CardSubtitle.copy(
                                color = Colors.Blue500,
                                fontWeight = FontWeight.Medium,
                            ),
                        modifier = Modifier.clickable { onLoginClick() },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "Create Account",
            style = typography.CardTitle.copy(fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Enter your details, to create your account",
            style = typography.CardSubtitle.copy(color = Colors.Gray600),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(40.dp))

        PaySplitInputField(value = firstName, onValueChange = { firstName = it }, placeholder = "e.g John", label = "First Name")
        Spacer(modifier = Modifier.height(16.dp))
        PaySplitInputField(value = lastName, onValueChange = { lastName = it }, placeholder = "e.g John", label = "Last Name")
        Spacer(modifier = Modifier.height(16.dp))
        PaySplitInputField(value = email, onValueChange = {
            email = it
        }, placeholder = "e.g John@gmail.com", label = "Email Address", keyboardType = KeyboardType.Email)

        if (error != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = error.orEmpty(),
                color = Color(0xFFD93025),
                style = typography.CardSubtitle.copy(fontSize = 13.sp),
            )
        }

        Spacer(modifier = Modifier.weight(1f))
        PrimaryButton(
            text = if (isLoading) "Creating account..." else "Sign Up",
            onClick = {
                if (isLoading) return@PrimaryButton
                if (firstName.isBlank() || lastName.isBlank() || email.isBlank()) {
                    error = "Enter your first name, last name and email"
                    return@PrimaryButton
                }
                if (!email.contains("@")) {
                    error = "Enter a valid email address"
                    return@PrimaryButton
                }
                scope.launch {
                    isLoading = true
                    error = null
                    onSignUp(firstName.trim(), lastName.trim(), email.trim())
                        .onSuccess {
                            isLoading = false
                            onAccountCreated(email.trim())
                        }.onFailure {
                            isLoading = false
                            error = it.message ?: "Unable to create your account"
                        }
                }
            },
        )
        Spacer(modifier = Modifier.height(32.dp))
    }
}
