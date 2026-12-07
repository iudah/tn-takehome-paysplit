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
import ng.tnbuild.takehome.paysplit.Colors
import ng.tnbuild.takehome.paysplit.rememberAppTypography
import org.jetbrains.compose.resources.painterResource
import paysplit.shared.generated.resources.Res
import paysplit.shared.generated.resources.back
import paysplit.shared.generated.resources.eye_outline

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingHeader(
    title: String,
    subtitle: String,
    showBackButton: Boolean = true,
    onBackClick: () -> Unit = {},
) {
    val typography = rememberAppTypography()
    Box(modifier = Modifier.fillMaxWidth()) {
        if (showBackButton) {
            IconButton(
                onClick = onBackClick,
                modifier =
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 4.dp)
                        .size(44.dp),
            ) {
                Image(
                    painter = painterResource(Res.drawable.back),
                    contentDescription = "Back",
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = if (showBackButton) 64.dp else 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style =
                    typography.CardTitle.copy(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Colors.TextPrimary,
                    ),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subtitle,
                style =
                    typography.CardSubtitle.copy(
                        fontSize = 14.sp,
                        color = Colors.Gray600,
                        textAlign = TextAlign.Center,
                    ),
            )
        }
    }
}
