package ng.tnbuild.takehome.paysplit.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.*
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Text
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
import ng.tnbuild.takehome.paysplit.Colors
import ng.tnbuild.takehome.paysplit.rememberAppTypography
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.painterResource
import paysplit.shared.generated.resources.Res
import paysplit.shared.generated.resources.eye_outline
import paysplit.shared.generated.resources.eye_slash
import paysplit.shared.generated.resources.scan_linear

@Composable
fun PaySplitInputField(
    value: String,
    onValueChange: (String) -> Unit = {},
    placeholder: String,
    label: String? = null,
    isPassword: Boolean = false,
    passwordState: TextFieldState? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    val typography = rememberAppTypography()
    var isVisible by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (label != null) {
            Text(
                text = label,
                style =
                    typography.CardSubtitle.copy(
                        color = Colors.TextPrimary,
                        fontWeight = FontWeight.Medium,
                    ),
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        if (!isPassword) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    if (placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            color = Colors.Gray400,
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                // visualTransformation = VisualTransformation.None,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                colors =
                    OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Colors.SurfaceWhite,
                        unfocusedContainerColor = Colors.SurfaceWhite,
                        focusedBorderColor = Colors.Blue500,
                        unfocusedBorderColor = Colors.Gray150,
                        focusedTextColor = Colors.TextPrimary,
                        unfocusedTextColor = Colors.TextPrimary,
                    ),
                singleLine = true,
            )
        } else {
            requireNotNull(passwordState) { "passwordState can not be null when isPassword==true" }
            OutlinedSecureTextField(
                state = passwordState,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    if (placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            color = Colors.Gray400,
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                textObfuscationMode = if (isVisible) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped,
                trailingIcon =
                    if (isPassword) {
                        {
                            Icon(
                                painter =
                                    if (isVisible) {
                                        painterResource(
                                            Res.drawable.eye_slash,
                                        )
                                    } else {
                                        painterResource(Res.drawable.eye_outline)
                                    },
                                contentDescription =
                                    if (isVisible) {
                                        "Hide Password"
                                    } else {
                                        "Show Password"
                                    },
                                tint = Colors.Gray800,
                                modifier =
                                    Modifier
                                        .padding(end = 16.dp)
                                        .clickable { isVisible = !isVisible }
                                        .size(24.dp),
                            )
                        }
                    } else {
                        null
                    },
                colors =
                    OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Colors.SurfaceWhite,
                        unfocusedContainerColor = Colors.SurfaceWhite,
                        focusedBorderColor = Colors.Blue500,
                        unfocusedBorderColor = Colors.Gray150,
                        focusedTextColor = Colors.TextPrimary,
                        unfocusedTextColor = Colors.TextPrimary,
                    ),
            )
        }
    }
}
