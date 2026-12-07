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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ng.tnbuild.takehome.paysplit.Colors
import ng.tnbuild.takehome.paysplit.rememberAppTypography

fun onResendClick() {}

@Composable
fun CheckEmailPage(
    onBack: () -> Unit = {},
    onVerify: suspend (code: String) -> Result<Unit> = { Result.success(Unit) },
    onResend: suspend () -> Result<Int> = { Result.success(60) },
    onVerified: () -> Unit = {},
    email: String = "progress@gmail",
    onNotAvailable: (String) -> Unit = {},
) {
    val typography = rememberAppTypography()
    val scope = rememberCoroutineScope()
    // State for 6 digit OTP
    var otpValues by remember { mutableStateOf(List(6) { "" }) }
    var isVerifying by remember { mutableStateOf(false) }
    var isResending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<String?>(null) }
    var cooldown by remember { mutableStateOf(0) }

    LaunchedEffect(cooldown) {
        if (cooldown > 0) {
            delay(1_000)
            cooldown -= 1
        }
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Colors.Background)
                .padding(24.dp)
                .systemBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        OnboardingHeader(
            title = "Check Your Email",
            subtitle = "",
            onBackClick = onBack,
        )
        // Appending email manually for the specific colored text
        Text(
            text =
                buildAnnotatedString {
                    append("We have sent 6 digits code to ")
                    withStyle(style = SpanStyle(color = Colors.Blue500)) { append(email) }
                },
            style = typography.CardSubtitle.copy(color = Colors.Gray600),
            modifier = Modifier.offset(y = (-24).dp), // Adjust position since we overrode header subtitle
        )

        Spacer(modifier = Modifier.height(48.dp))

        // OTP Inputs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for (i in 0 until 6) {
                OutlinedTextField(
                    value = otpValues[i],
                    onValueChange = { input ->
                        if (input.length <= 1) {
                            val newList = otpValues.toMutableList()
                            newList[i] = input
                            otpValues = newList
                        }
                    },
                    modifier = Modifier.weight(1f).aspectRatio(1f),
                    textStyle = typography.CardTitle.copy(textAlign = TextAlign.Center),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(8.dp),
                    colors =
                        OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Colors.Blue500,
                            unfocusedBorderColor = Colors.Gray150,
                            focusedContainerColor = Colors.SurfaceWhite,
                            unfocusedContainerColor = Colors.SurfaceWhite,
                        ),
                    singleLine = true,
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Didn't get a code? ",
                    style =
                        typography.CardSubtitle.copy(
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp,
                            color = Colors.TextPrimary,
                        ),
                )
                Text(
                    text =
                        when {
                            isResending -> "Sending..."
                            cooldown > 0 -> "Resend in ${cooldown}s."
                            else -> "Click to resend."
                        },
                    style =
                        typography.CardSubtitle.copy(
                            color = Colors.Blue500,
                            fontWeight = FontWeight.Medium,
                        ),
                    modifier =
                        Modifier.clickable(enabled = !isResending && cooldown == 0) {
                            if (isResending || cooldown > 0) return@clickable
                            scope.launch {
                                isResending = true
                                error = null
                                info = null
                                onResend()
                                    .onSuccess {
                                        isResending = false
                                        cooldown = it
                                        info = "A new code is on its way."
                                    }.onFailure {
                                        isResending = false
                                        error = it.message ?: "Unable to resend the code"
                                    }
                            }
                        },
                )
            }
        }

        if (error != null || info != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = error ?: info.orEmpty(),
                color = if (error != null) Color(0xFFD93025) else Colors.Gray700,
                style = typography.CardSubtitle.copy(fontSize = 13.sp),
                textAlign = TextAlign.Center,
            )
        }
        Spacer(modifier = Modifier.weight(1f))

        PrimaryButton(
            text = if (isVerifying) "Verifying..." else "Verify Email",
            onClick = {
                if (isVerifying) return@PrimaryButton
                val code = otpValues.joinToString("")
                if (code.length != 6) {
                    error = "Enter the 6-digit code from your email"
                    return@PrimaryButton
                }
                scope.launch {
                    isVerifying = true
                    error = null
                    info = null
                    onVerify(code)
                        .onSuccess {
                            isVerifying = false
                            onVerified()
                        }.onFailure {
                            isVerifying = false
                            error = it.message ?: "Invalid or expired code"
                        }
                }
            },
        )
        Spacer(modifier = Modifier.height(32.dp))
    }
}
