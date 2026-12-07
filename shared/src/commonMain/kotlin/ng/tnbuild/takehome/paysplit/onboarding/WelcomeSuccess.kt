package ng.tnbuild.takehome.paysplit.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ng.tnbuild.takehome.paysplit.AppTypography
import ng.tnbuild.takehome.paysplit.Colors
import ng.tnbuild.takehome.paysplit.rememberAppTypography
import org.jetbrains.compose.resources.painterResource
import paysplit.shared.generated.resources.Res
import paysplit.shared.generated.resources.star
import paysplit.shared.generated.resources.success_bg

@Composable
fun WelcomeSuccessPage(
    onDashboard: () -> Unit = {},
    onContinueKyc: () -> Unit = {},
    firstName: String = "",
    onNotAvailable: (String) -> Unit = {},
) {
    val typography = rememberAppTypography()
    val name = firstName.ifBlank { "there" }

    Box(modifier = Modifier.fillMaxSize()) {
        
        Image(
            painter = painterResource(Res.drawable.success_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop, 
            alignment = Alignment.Center
        )

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .systemBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(32.dp)) 

            Text(
                text = "Welcome to PaySplit, $name",
                style =
                    typography.CardTitle.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Your account has been created successfully.\nLet's personalise your profile and set up your\nsalary partitions in under 3 minutes.",
                style =
                    typography.CardSubtitle.copy(
                        color = Colors.Gray600,
                        lineHeight = 20.sp,
                    ),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Step 1 Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                // Make sure this isn't fully opaque if you want the background to show through!
                color = Colors.Background, 
                border = androidx.compose.foundation.BorderStroke(1.dp, Colors.Blue200),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    StepBadge(
                        text = "Step 1",
                        background = Colors.Blue500,
                        contentColor = Color.White,
                        typography = typography,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Profile & Identity Verification", style = typography.CardTitle)
                    Text("Biometric liveness", style = typography.CardSubtitle.copy(color = Colors.Gray600))
                }
            }

            // Dotted line connection
            Box(
                modifier =
                    Modifier
                        .height(24.dp)
                        .width(1.dp)
                        .background(Colors.Gray200)
                        .drawBehind {
                            drawLine(
                                color = Colors.Gray200,
                                start = Offset(size.width / 2, 0f),
                                end = Offset(size.width / 2, size.height),
                                strokeWidth = size.width,
                                pathEffect =
                                    PathEffect.dashPathEffect(
                                        intervals = floatArrayOf(4f, 4f),
                                        phase = 0f,
                                    ),
                            )
                        },
            )

            // Step 2 Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Colors.Background,
                border = androidx.compose.foundation.BorderStroke(1.dp, Colors.Gray150),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    StepBadge(
                        text = "Step 2",
                        background = Colors.Gray150,
                        contentColor = Colors.Gray600,
                        typography = typography,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Setup Checklist", style = typography.CardTitle)
                    Text("Income, vaults & rules", style = typography.CardSubtitle.copy(color = Colors.Gray600))
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Bottom Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                OutlinedButton(
                    onClick = onDashboard,
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Colors.Blue500),
                ) {
                    Text("Go to Dashboard", color = Colors.Blue500, style = typography.SmallButton)
                }
                Button(
                    onClick = onContinueKyc,
                    modifier = Modifier.weight(1f).height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Colors.Blue500),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Continue to KYC", color = Colors.White, style = typography.SmallButton)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun StepBadge(
    text: String,
    background: Color,
    contentColor: Color,
    typography: AppTypography,
) {
    Row(
        modifier =
            Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(background)
                .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Image(
            painter = painterResource(Res.drawable.star),
            contentDescription = null,
            modifier = Modifier.size(10.dp),
            colorFilter = ColorFilter.tint(contentColor),
        )
        Text(text, color = contentColor, style = typography.NavText.copy(fontSize = 10.sp))
    }
}
