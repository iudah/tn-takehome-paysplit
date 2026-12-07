package ng.tnbuild.takehome.paysplit.homepage

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ng.tnbuild.takehome.paysplit.Colors
import ng.tnbuild.takehome.paysplit.currentDateLabel
import ng.tnbuild.takehome.paysplit.data.ApiException
import ng.tnbuild.takehome.paysplit.data.AppNotification
import ng.tnbuild.takehome.paysplit.data.DashboardSummary
import ng.tnbuild.takehome.paysplit.data.FakeBackend
import ng.tnbuild.takehome.paysplit.data.SalaryPartition
import ng.tnbuild.takehome.paysplit.data.SplitRuleSummary
import ng.tnbuild.takehome.paysplit.data.formatNairaCompact
import paysplit.shared.generated.resources.scan_linear
import androidx.compose.material3.Icon
import ng.tnbuild.takehome.paysplit.rememberAppTypography
import org.jetbrains.compose.resources.painterResource
import paysplit.shared.generated.resources.Res
import paysplit.shared.generated.resources.radial_blur

private val PageBackground = Colors.Background
private val HeroTop = Colors.Gray850
private val HeroMid = Colors.Blue800
private val HeroBottom = Colors.Blue850
private val Ink = Colors.TextPrimary
private val Muted = Colors.Gray600
private val CardWhite = Colors.White
private val Hairline = Colors.Gray100
private val BeneficiaryAccent = Color(0xFF171918)

@Composable
fun HomeScreen(
    onSessionExpired: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onViewAccountClick: () -> Unit = {},
    onCompleteOnboardingClick: () -> Unit = {},
    onSeeRulesClick: () -> Unit = {},
    onWalletsClick: () -> Unit = {},
    onBeneficiariesClick: () -> Unit = {},
    onNotAvailable: (String) -> Unit = {},
) {
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var dashboard by remember { mutableStateOf<DashboardSummary?>(null) }
    var ruleSummary by remember { mutableStateOf<SplitRuleSummary?>(null) }
    var latestNotification by remember { mutableStateOf<AppNotification?>(null) }
    var reloadKey by remember { mutableStateOf(0) }

    LaunchedEffect(reloadKey) {
        isLoading = true
        error = null

        val dashboardResult = FakeBackend.dashboardSummary()
        val dashboardError = dashboardResult.exceptionOrNull()
        if (dashboardError is ApiException && dashboardError.status == 401) {
            onSessionExpired()
            return@LaunchedEffect
        }
        if (dashboardError != null || dashboardResult.getOrNull() == null) {
            error = dashboardError?.message ?: "Unable to load your dashboard"
            isLoading = false
            return@LaunchedEffect
        }
        dashboard = dashboardResult.getOrNull()

        ruleSummary = FakeBackend.splitRuleSummary().getOrNull()
        latestNotification =
            FakeBackend
                .notifications(limit = 1)
                .getOrNull()
                ?.data
                ?.firstOrNull()

        isLoading = false
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(PageBackground),
    ) {
        if (isLoading && dashboard == null) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Colors.Blue500)
            }
        } else if (dashboard == null) {
            HomeErrorState(
                modifier = Modifier.weight(1f),
                message = error ?: "Unable to load your dashboard",
                onRetry = { reloadKey += 1 },
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                item {
                    HeroSection(
                        summary = dashboard!!,
                        notification = latestNotification,
                        onNotificationClick = onNotificationClick,
                        onProfileClick = onProfileClick,
                        onViewAccountClick = onViewAccountClick,
                    )
                }
                val onboarding = dashboard!!.onboarding
                if (onboarding == null || onboarding.progress?.setupCompleted != true) {
                    item {
                        OnboardingCard(
                            percent = onboarding?.progress?.percent ?: 0.0,
                            nextStep = onboarding?.nextStep,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
                            onClick = onCompleteOnboardingClick,
                        )
                    }
                }
                item {
                    SalaryPartitionCard(
                        partition = dashboard!!.partition,
                        modifier = Modifier.padding(horizontal = 16.dp),
                        onSeeRulesClick = onSeeRulesClick,
                        onWalletsClick = onWalletsClick,
                        onBeneficiariesClick = onBeneficiariesClick,
                    )
                }
                item {
                    SplitCashFlowCard(
                        summary = ruleSummary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    )
                }
            }
        }
        BottomNavigation()
    }
}

@Composable
private fun HomeErrorState(
    modifier: Modifier = Modifier,
    message: String,
    onRetry: () -> Unit,
) {
    val typography = rememberAppTypography()
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = message,
            color = Muted,
            style = typography.CardSubtitle.copy(fontSize = 14.sp),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(containerColor = Colors.Blue500),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text(text = "Try again", color = Colors.White)
        }
    }
}

@Composable
private fun HeroSection(
    summary: DashboardSummary,
    notification: AppNotification?,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit,
    onViewAccountClick: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth().height(436.dp)) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(378.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(HeroTop, HeroMid, HeroBottom),
                        ),
                    ),
        ) {
            // Squashed / skewed radial blur asset used as the hero glow.
            Image(
                painter = painterResource(Res.drawable.radial_blur),
                contentDescription = null,
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(1.7f)
                        .height(300.dp)
                        .offset(y = 60.dp)
                        .alpha(0.12f),
                contentScale = ContentScale.FillBounds,
            )

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 18.dp),
            ) {
                Spacer(Modifier.height(29.dp))
                HeroHeader(
                    firstName = summary.firstName.orEmpty(),
                    unreadCount = summary.unreadNotifications,
                    onNotificationClick = onNotificationClick,
                    onProfileClick = onProfileClick,
                )
                Spacer(Modifier.height(47.dp))
                NotificationCard(
                    notification = notification,
                    unreadCount = summary.unreadNotifications,
                    onClick = onNotificationClick,
                )
            }
        }

        SalaryAccountCard(
            summary = summary,
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 24.dp)
                    .padding(top = 300.dp)
                    .fillMaxWidth()
                    .height(132.dp),
            onViewAccountClick = onViewAccountClick,
        )
    }
}

@Composable
private fun HeroHeader(
    firstName: String,
    unreadCount: Int,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit,
) {
    val typography = rememberAppTypography()

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(modifier = Modifier.size(44.dp).clickable { onProfileClick() })
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = "Hello, ${firstName.ifBlank { "there" }}!",
                color = Color.White,
                style = typography.CardTitle.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = currentDateLabel(),
                color = Color(0xFF9EA6AD),
                style = typography.CardSubtitle.copy(fontSize = 11.sp),
            )
        }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier.size(24.dp).clickable { onNotificationClick() },
            contentAlignment = Alignment.Center,
        ) {
            BellIcon(modifier = Modifier.size(24.dp))
            if (unreadCount > 0) {
                Box(
                    modifier =
                        Modifier
                            .align(Alignment.TopEnd)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Colors.RedAccent),
                )
            }
        }
    }
}

@Composable
private fun Avatar(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.clip(CircleShape)) {
        drawCircle(
            brush =
                Brush.linearGradient(
                    colors = listOf(Color(0xFF8CC7FF), Color(0xFF5B9AFE)),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height),
                ),
        )
        drawOval(
            color = Color(0xFFFFCB55),
            topLeft = Offset(size.width * 0.18f, size.height * 0.62f),
            size = Size(size.width * 0.64f, size.height * 0.55f),
        )
        drawCircle(
            color = Color(0xFFFFA79B),
            radius = size.width * 0.17f,
            center = Offset(size.width * 0.5f, size.height * 0.43f),
        )
        drawArc(
            color = Color(0xFF3B2418),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(size.width * 0.31f, size.height * 0.22f),
            size = Size(size.width * 0.38f, size.height * 0.30f),
        )
    }
}

@Composable
private fun BellIcon(modifier: Modifier = Modifier) {
    Box(modifier = Modifier.size(48.dp).background(Colors.Gray700, CircleShape)) {
        Icon(
            painter = painterResource(Res.drawable.scan_linear),
            contentDescription = "Login with biometricsCustomInputField",
            tint = Colors.White,
            modifier =
                Modifier
                    .size(24.dp),
        )
    }
}

@Composable
private fun NotificationCard(
    notification: AppNotification?,
    unreadCount: Int,
    onClick: () -> Unit,
) {
    val typography = rememberAppTypography()

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF050607))
                .clickable { onClick() },
    ) {
        Image(
            painter = painterResource(Res.drawable.radial_blur),
            contentDescription = null,
            modifier =
                Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxWidth(1.2f)
                    .height(190.dp)
                    .offset(x = 40.dp, y = 10.dp)
                    .alpha(0.12f),
            contentScale = ContentScale.FillBounds,
        )
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier =
                        Modifier
                            .size(5.dp)
                            .background(if (unreadCount > 0) Colors.RedAccent else Colors.Blue400, CircleShape),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "Notification",
                    color = Color(0xFFE8EDF1),
                    style = typography.CardSubtitle.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                )
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "View",
                        color = Colors.Blue300,
                        style = typography.CardSubtitle.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                    )
                    Spacer(Modifier.width(4.dp))
                    Chevron(color = Colors.Blue300, modifier = Modifier.size(12.dp))
                }
            }
            Column {
                Text(
                    text =
                        notification?.title
                            ?: "Your salary split summary will appear here.",
                    color = Color(0xFFF1F4F6),
                    style = typography.CardSubtitle.copy(fontSize = 13.sp),
                    maxLines = 1,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text =
                        notification
                            ?.displayBody
                            ?.takeIf { it.isNotBlank() }
                            ?: "Set up your split rules to start automating your salary.",
                    color = Color(0xFF8B98A1),
                    style = typography.CardSubtitle.copy(fontSize = 11.sp),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun SalaryAccountCard(
    summary: DashboardSummary,
    modifier: Modifier = Modifier,
    onViewAccountClick: () -> Unit,
) {
    val typography = rememberAppTypography()
    val account = summary.salaryAccount

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = CardWhite,
        shadowElevation = 10.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Text(
                text = "Salary Account Balance",
                color = Muted,
                style = typography.CardSubtitle.copy(fontSize = 11.sp),
            )
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatNairaCompact(account?.balance),
                    color = Ink,
                    style = typography.CardTitle.copy(fontSize = 25.sp, fontWeight = FontWeight.SemiBold),
                )
                Spacer(Modifier.width(8.dp))
                EyeIcon(modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text =
                        account?.maskedAccountNumber?.let { "$it  ${account?.accountName.orEmpty()}" }
                            ?: account?.actionRequired
                            ?: "Account not issued yet",
                    color = Muted,
                    style = typography.CardSubtitle.copy(fontSize = 10.sp),
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "View Account Details",
                    color = Colors.Blue500,
                    style = typography.CardSubtitle.copy(fontSize = 10.sp, fontWeight = FontWeight.Medium),
                    modifier = Modifier.clickable { onViewAccountClick() },
                )
            }
        }
    }
}

@Composable
private fun EyeIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val color = Color(0xFF8C8C8C)
        val stroke = 1.4.dp.toPx()
        val eye =
            Path().apply {
                moveTo(w * 0.08f, h * 0.50f)
                quadraticTo(w * 0.50f, h * 0.10f, w * 0.92f, h * 0.50f)
                quadraticTo(w * 0.50f, h * 0.90f, w * 0.08f, h * 0.50f)
            }
        drawPath(eye, color, style = Stroke(width = stroke))
        drawCircle(color = color, radius = w * 0.13f, center = Offset(w * 0.5f, h * 0.5f))
    }
}

@Composable
private fun OnboardingCard(
    percent: Double,
    nextStep: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val typography = rememberAppTypography()
    val stepLabel =
        when (nextStep) {
            "kyc" -> "Verify your identity"
            "income" -> "Add your salary details"
            "wallet" -> "Create your first wallet"
            "beneficiary" -> "Add a beneficiary"
            "split_rule" -> "Set up a split rule"
            else -> "Verify your account"
        }

    Surface(
        modifier = modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF5FAFE),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFE4F2FD)),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(22.dp)) {
                    val w = size.width
                    val h = size.height
                    val color = Colors.Blue500
                    val stroke = 1.5.dp.toPx()
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(w * 0.18f, h * 0.10f),
                        size = Size(w * 0.52f, h * 0.78f),
                        cornerRadius =
                            androidx.compose.ui.geometry
                                .CornerRadius(w * 0.10f),
                        style = Stroke(width = stroke),
                    )
                    drawLine(
                        color = color,
                        start = Offset(w * 0.32f, h * 0.34f),
                        end = Offset(w * 0.56f, h * 0.34f),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = color,
                        start = Offset(w * 0.32f, h * 0.52f),
                        end = Offset(w * 0.56f, h * 0.52f),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = color,
                        start = Offset(w * 0.62f, h * 0.88f),
                        end = Offset(w * 0.88f, h * 0.56f),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Complete Onboarding",
                    color = Colors.Blue600,
                    style = typography.CardTitle.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text =
                        "$stepLabel to unlock splitting and\n" +
                            "get a dedicated account number.",
                    color = Colors.Gray600,
                    style = typography.CardSubtitle.copy(fontSize = 11.sp, lineHeight = 15.sp),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${percent.toInt()}% complete",
                    color = Colors.Blue500,
                    style = typography.CardSubtitle.copy(fontSize = 10.sp, fontWeight = FontWeight.Medium),
                )
            }
            Spacer(Modifier.width(8.dp))
            Chevron(color = Color(0xFFB6C2CB), modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun SalaryPartitionCard(
    partition: SalaryPartition?,
    modifier: Modifier = Modifier,
    onSeeRulesClick: () -> Unit,
    onWalletsClick: () -> Unit,
    onBeneficiariesClick: () -> Unit,
) {
    val typography = rememberAppTypography()
    val toWallets = partition?.toWallets ?: 0
    val toBeneficiaries = partition?.toBeneficiaries ?: 0
    val remaining = partition?.remaining ?: 0

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = CardWhite,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Salary Partition",
                    color = Ink,
                    style = typography.CardTitle.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "See Rules",
                    color = Colors.Blue500,
                    style = typography.CardSubtitle.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                    modifier = Modifier.clickable { onSeeRulesClick() },
                )
            }
            Spacer(Modifier.height(14.dp))
            DonutChart(
                toWallets = toWallets,
                toBeneficiaries = toBeneficiaries,
                remaining = remaining,
                modifier = Modifier.fillMaxWidth().height(220.dp),
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                PartitionStat(
                    color = Colors.Blue500,
                    value = formatNairaCompact(toWallets),
                    label = "Wallets",
                    modifier = Modifier.weight(1f),
                    onClick = onWalletsClick,
                )
                PartitionStat(
                    color = BeneficiaryAccent,
                    value = formatNairaCompact(toBeneficiaries),
                    label = "Beneficiaries",
                    modifier = Modifier.weight(1f),
                    onClick = onBeneficiariesClick,
                )
            }
        }
    }
}

@Composable
private fun DonutChart(
    toWallets: Long,
    toBeneficiaries: Long,
    remaining: Long,
    modifier: Modifier = Modifier,
) {
    val typography = rememberAppTypography()
    val total = (toWallets + toBeneficiaries + remaining).coerceAtLeast(0)
    val walletSweep = if (total > 0) (toWallets.toFloat() / total) * 360f else 0f
    val beneficiarySweep = if (total > 0) (toBeneficiaries.toFloat() / total) * 360f else 0f

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 30.dp.toPx()
            val diameter = minOf(size.width, size.height) - strokeWidth - 8.dp.toPx()
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)

            drawArc(
                color = Color(0xFFF0F0F0),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth),
            )
            if (walletSweep > 0f) {
                drawArc(
                    color = Colors.Blue500,
                    startAngle = 0f,
                    sweepAngle = walletSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
            }
            if (beneficiarySweep > 0f) {
                drawArc(
                    color = BeneficiaryAccent,
                    startAngle = walletSweep,
                    sweepAngle = beneficiarySweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Spend Account",
                color = Colors.Gray600,
                style = typography.CardSubtitle.copy(fontSize = 10.sp),
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "Remainder",
                color = Colors.Gray600,
                style = typography.CardSubtitle.copy(fontSize = 10.sp),
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = formatNairaCompact(remaining),
                color = Ink,
                style = typography.CardTitle.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
            )
        }
    }
}

@Composable
private fun PartitionStat(
    color: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val typography = rememberAppTypography()

    Row(
        modifier = modifier.clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .width(4.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color),
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = value,
                color = Ink,
                style = typography.CardTitle.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                color = Colors.Gray600,
                style = typography.CardSubtitle.copy(fontSize = 10.sp),
            )
        }
        Spacer(Modifier.weight(1f))
        Chevron(color = Color(0xFFB6C2CB), modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun SplitCashFlowCard(
    summary: SplitRuleSummary?,
    modifier: Modifier = Modifier,
) {
    val typography = rememberAppTypography()
    val toWallets = summary?.toWallets ?: 0
    val toBeneficiaries = summary?.toBeneficiaries ?: 0
    val remainder = summary?.remainder ?: 0
    val total = (toWallets + toBeneficiaries + remainder).coerceAtLeast(0)
    val walletFraction = if (total > 0) toWallets.toFloat() / total else 0f
    val beneficiaryFraction = if (total > 0) toBeneficiaries.toFloat() / total else 0f

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = CardWhite,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 18.dp),
        ) {
            Text(
                text = "Salary Allocation & Split Cash Flow",
                color = Ink,
                style = typography.CardTitle.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
            )
            Spacer(Modifier.height(18.dp))
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth().height(122.dp),
            ) {
                val markerX = maxWidth * 0.48f

                Surface(
                    modifier =
                        Modifier
                            .offset(x = markerX - 34.dp)
                            .width(98.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = CardWhite,
                    shadowElevation = 3.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(12.dp)
                                    .background(BeneficiaryAccent, CircleShape),
                        )
                        Spacer(Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "Allocated",
                                color = Colors.Gray600,
                                style = typography.CardSubtitle.copy(fontSize = 8.sp),
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = formatNairaCompact(toWallets + toBeneficiaries),
                                color = Ink,
                                style = typography.CardSubtitle.copy(fontSize = 9.sp, fontWeight = FontWeight.Medium),
                            )
                        }
                    }
                }

                Box(
                    modifier =
                        Modifier
                            .offset(x = markerX, y = 38.dp)
                            .width(1.dp)
                            .height(40.dp)
                            .background(Hairline),
                )

                // Stacked allocation bar: wallets, beneficiaries, remainder.
                Row(
                    modifier =
                        Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFE6E6E6)),
                ) {
                    if (walletFraction > 0f) {
                        Box(
                            modifier =
                                Modifier
                                    .weight(walletFraction)
                                    .fillMaxHeight()
                                    .background(Colors.Blue500),
                        )
                    }
                    if (beneficiaryFraction > 0f) {
                        Box(
                            modifier =
                                Modifier
                                    .weight(beneficiaryFraction)
                                    .fillMaxHeight()
                                    .background(BeneficiaryAccent),
                        )
                    }
                    val remainingFraction = (1f - walletFraction - beneficiaryFraction).coerceAtLeast(0f)
                    if (remainingFraction > 0f) {
                        Box(
                            modifier =
                                Modifier
                                    .weight(remainingFraction)
                                    .fillMaxHeight()
                                    .background(Color(0xFFE6E6E6)),
                        )
                    }
                }

                Row(
                    modifier =
                        Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(bottom = 28.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    FlowLegend(
                        color = Colors.Blue500,
                        label = "Wallets",
                        value = formatNairaCompact(toWallets),
                    )
                    FlowLegend(
                        color = BeneficiaryAccent,
                        label = "Beneficiaries",
                        value = formatNairaCompact(toBeneficiaries),
                    )
                    FlowLegend(
                        color = Color(0xFFB6C2CB),
                        label = "Remainder",
                        value = formatNairaCompact(remainder),
                    )
                }
            }
        }
    }
}

@Composable
private fun FlowLegend(
    color: Color,
    label: String,
    value: String,
) {
    val typography = rememberAppTypography()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier =
                Modifier
                    .size(8.dp)
                    .background(color, CircleShape),
        )
        Spacer(Modifier.width(5.dp))
        Column {
            Text(
                text = value,
                color = Ink,
                style = typography.CardSubtitle.copy(fontSize = 9.sp, fontWeight = FontWeight.Medium),
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                color = Colors.Gray600,
                style = typography.CardSubtitle.copy(fontSize = 8.sp),
            )
        }
    }
}

@Composable
private fun BottomNavigation() {
    val typography = rememberAppTypography()

    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(bottom = 8.dp)
                .navigationBarsPadding(),
        shape = RoundedCornerShape(24.dp),
        color = CardWhite,
        shadowElevation = 10.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(76.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavItem(NavIcon.Home, "Home", selected = true, typography = typography, modifier = Modifier.weight(1f))
            NavItem(NavIcon.History, "History", selected = false, typography = typography, modifier = Modifier.weight(1f))
            NavItem(NavIcon.Destination, "Destination", selected = false, typography = typography, modifier = Modifier.weight(1f))
            NavItem(NavIcon.SplitRules, "Split Rules", selected = false, typography = typography, modifier = Modifier.weight(1f))
        }
    }
}

private enum class NavIcon { Home, History, Destination, SplitRules }

@Composable
private fun NavItem(
    icon: NavIcon,
    label: String,
    selected: Boolean,
    typography: ng.tnbuild.takehome.paysplit.AppTypography,
    modifier: Modifier = Modifier,
) {
    val tint = if (selected) Colors.Blue500 else Color(0xFF9A9A9A)
    Column(
        modifier = modifier.clickable { },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(modifier = Modifier.size(22.dp)) {
            drawNavIcon(icon, tint)
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = label,
            color = if (selected) Colors.Blue500 else Color(0xFF7C7C7C),
            style = typography.NavText.copy(fontSize = 9.sp, fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal),
            textAlign = TextAlign.Center,
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawNavIcon(
    icon: NavIcon,
    color: Color,
) {
    val w = size.width
    val h = size.height
    val stroke = 1.6.dp.toPx()

    when (icon) {
        NavIcon.Home -> {
            val roof =
                Path().apply {
                    moveTo(w * 0.14f, h * 0.46f)
                    lineTo(w * 0.50f, h * 0.16f)
                    lineTo(w * 0.86f, h * 0.46f)
                }
            drawPath(roof, color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
            val body =
                Path().apply {
                    moveTo(w * 0.24f, h * 0.42f)
                    lineTo(w * 0.24f, h * 0.84f)
                    lineTo(w * 0.76f, h * 0.84f)
                    lineTo(w * 0.76f, h * 0.42f)
                }
            drawPath(body, color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawLine(
                color = color,
                start = Offset(w * 0.44f, h * 0.84f),
                end = Offset(w * 0.44f, h * 0.64f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = color,
                start = Offset(w * 0.56f, h * 0.84f),
                end = Offset(w * 0.56f, h * 0.64f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }

        NavIcon.History -> {
            drawCircle(color = color, radius = w * 0.34f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(width = stroke))
            drawLine(
                color = color,
                start = Offset(w * 0.50f, h * 0.50f),
                end = Offset(w * 0.50f, h * 0.30f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = color,
                start = Offset(w * 0.50f, h * 0.50f),
                end = Offset(w * 0.64f, h * 0.58f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }

        NavIcon.Destination -> {
            val pin =
                Path().apply {
                    moveTo(w * 0.50f, h * 0.88f)
                    cubicTo(w * 0.24f, h * 0.60f, w * 0.22f, h * 0.44f, w * 0.22f, h * 0.40f)
                    cubicTo(w * 0.22f, h * 0.18f, w * 0.40f, h * 0.10f, w * 0.50f, h * 0.10f)
                    cubicTo(w * 0.60f, h * 0.10f, w * 0.78f, h * 0.18f, w * 0.78f, h * 0.40f)
                    cubicTo(w * 0.78f, h * 0.44f, w * 0.76f, h * 0.60f, w * 0.50f, h * 0.88f)
                }
            drawPath(pin, color, style = Stroke(width = stroke, join = StrokeJoin.Round))
            drawCircle(color = color, radius = w * 0.09f, center = Offset(w * 0.50f, h * 0.38f), style = Stroke(width = stroke))
        }

        NavIcon.SplitRules -> {
            val rows = listOf(0.26f, 0.50f, 0.74f)
            rows.forEachIndexed { index, y ->
                drawLine(
                    color = color,
                    start = Offset(w * 0.16f, h * y),
                    end = Offset(w * 0.84f, h * y),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
                val knobX =
                    when (index) {
                        0 -> 0.34f
                        1 -> 0.66f
                        else -> 0.44f
                    }
                drawCircle(color = color, radius = w * 0.08f, center = Offset(w * knobX, h * y))
            }
        }
    }
}

@Composable
private fun Chevron(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val path =
            Path().apply {
                moveTo(size.width * 0.34f, size.height * 0.22f)
                lineTo(size.width * 0.66f, size.height * 0.50f)
                lineTo(size.width * 0.34f, size.height * 0.78f)
            }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
