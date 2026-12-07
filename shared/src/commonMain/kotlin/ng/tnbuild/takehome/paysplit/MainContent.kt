package ng.tnbuild.takehome.paysplit

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import ng.tnbuild.takehome.paysplit.data.FakeBackend
import ng.tnbuild.takehome.paysplit.data.SessionStore
import ng.tnbuild.takehome.paysplit.data.SignupRequest
import ng.tnbuild.takehome.paysplit.homepage.HomeScreen
import ng.tnbuild.takehome.paysplit.onboarding.CheckEmailPage
import ng.tnbuild.takehome.paysplit.onboarding.CreateAccountPage
import ng.tnbuild.takehome.paysplit.onboarding.ForgotPasswordPage
import ng.tnbuild.takehome.paysplit.onboarding.LoginPage
import ng.tnbuild.takehome.paysplit.onboarding.ResetPasswordPage
import ng.tnbuild.takehome.paysplit.onboarding.SetPasswordPage
import ng.tnbuild.takehome.paysplit.onboarding.WelcomeSuccessPage
import ng.tnbuild.takehome.paysplit.utils.rememberNotAvailableHandler

@Serializable object Login

@Serializable object CreateAccount

@Serializable data class ResetPassword(
    val email: String,
)

@Serializable
enum class CheckEmailFlow {
    ForgotPassword,
    CreateAccount,
}

@Serializable data class CheckEmail(
    val email: String,
    val flow: CheckEmailFlow,
)

@Serializable object ForgotPassword

@Serializable object SetPassword

@Serializable object WelcomeSuccess

@Serializable object Home

@Composable
fun MainContent() {
    val navigator = rememberNavController()

    val snackbarHostState = remember { SnackbarHostState() }
    val showNotAvailable = rememberNotAvailableHandler(snackbarHostState)

    val startDestination =
        remember {
            SessionStore.restore()
            if (SessionStore.currentToken() != null) Home else Login
        }

    val backToLogin: () -> Unit = {
        SessionStore.clear()
        navigator.navigate(Login) {
            popUpTo(navigator.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(hostState = snackbarHostState) })
    { paddingValues ->
        NavHost(
            navController = navigator,
            startDestination = startDestination,
            modifier =
                androidx.compose.ui.Modifier
                    .padding(paddingValues),
        ) {
            composable<Login> {
                LoginPage(
                    onLogin = { email, password ->
                        FakeBackend.login(email, password, rememberMe = true).map { Unit }
                    },
                    onLoginSuccess = {
                        navigator.navigate(Home) {
                            popUpTo(Login) { inclusive = true }
                        }
                    },
                    onSignUpClick = { navigator.navigate(CreateAccount) },
                    onForgotPasswordClick = { navigator.navigate(ForgotPassword) },
                    onNotAvailable = showNotAvailable,
                )
            }
            composable<ForgotPassword> {
                ForgotPasswordPage(
                    onBack = { navigator.popBackStack() },
                    onContinue = { email ->
                        navigator.navigate(
                            CheckEmail(
                                email,
                                CheckEmailFlow.ForgotPassword,
                            ),
                        )
                    },
                    onSendCode = { email ->
                        FakeBackend.forgotPassword(email).map { Unit }
                    },
                    onNotAvailable = showNotAvailable,
                )
            }
            composable<ResetPassword> { backStackEntry ->
                val route: ResetPassword = backStackEntry.toRoute()
                ResetPasswordPage(
                    email = route.email,
                    onBack = { navigator.popBackStack() },
                    onReset = { email, password ->
                        FakeBackend.resetPassword(email, password).map { Unit }
                    },
                    onContinue = {
                        navigator.navigate(Login) {
                            popUpTo(Login) { inclusive = true }
                        }
                    },
                    onNotAvailable = showNotAvailable,
                )
            }
            composable<CreateAccount> {
                CreateAccountPage(
                    onBack = { navigator.popBackStack() },
                    onLoginClick = { navigator.navigate(Login) },
                    onSignUp = { firstName, lastName, email ->
                        FakeBackend.signup(SignupRequest(firstName, lastName, email)).map { Unit }
                    },
                    onAccountCreated = { email ->
                        navigator.navigate(
                            CheckEmail(
                                email,
                                CheckEmailFlow.CreateAccount,
                            ),
                        )
                    },
                    onNotAvailable = showNotAvailable,
                )
            }
            composable<CheckEmail> { backStackEntry ->
                val route: CheckEmail = backStackEntry.toRoute()
                CheckEmailPage(
                    email = route.email,
                    onBack = { navigator.popBackStack() },
                    onVerify = { code ->
                        when (route.flow) {
                            CheckEmailFlow.ForgotPassword -> {
                                FakeBackend.verifyResetCode(route.email, code).map { Unit }
                            }

                            CheckEmailFlow.CreateAccount -> {
                                FakeBackend
                                    .verifyEmail(route.email, code)
                                    .onSuccess { SessionStore.setPendingSetupToken(it.setupToken) }
                                    .map { Unit }
                            }
                        }
                    },
                    onResend = {
                        when (route.flow) {
                            CheckEmailFlow.ForgotPassword -> {
                                FakeBackend
                                    .forgotPassword(route.email)
                                    .map { it.resendAvailableInSeconds ?: 60 }
                            }

                            CheckEmailFlow.CreateAccount -> {
                                FakeBackend
                                    .resendEmailCode(route.email)
                                    .map { it.resendAvailableInSeconds ?: 60 }
                            }
                        }
                    },
                    onVerified = {
                        when (route.flow) {
                            CheckEmailFlow.ForgotPassword -> {
                                navigator.navigate(ResetPassword(route.email))
                            }

                            CheckEmailFlow.CreateAccount -> {
                                navigator.navigate(SetPassword)
                            }
                        }
                    },
                    onNotAvailable = showNotAvailable,
                )
            }
            composable<SetPassword> {
                SetPasswordPage(
                    onBack = { navigator.popBackStack() },
                    onSetPassword = { password, confirmPassword ->
                        val setupToken = SessionStore.pendingSetupToken
                        if (setupToken.isNullOrBlank()) {
                            Result.failure(Exception("Your setup session expired. Verify your email again."))
                        } else {
                            FakeBackend
                                .setPassword(setupToken, password, confirmPassword)
                                .onSuccess { SessionStore.clearPendingSetupToken() }
                                .map { Unit }
                        }
                    },
                    onSuccess = {
                        navigator.navigate(WelcomeSuccess) {
                            popUpTo(Login) { inclusive = true }
                        }
                    },
                    onNotAvailable = showNotAvailable,
                )
            }
            composable<WelcomeSuccess> {
                val openHome: () -> Unit = {
                    navigator.navigate(Home) {
                        popUpTo(Login) { inclusive = true }
                    }
                }
                WelcomeSuccessPage(
                    firstName =
                        SessionStore.current.user
                            ?.firstName
                            .orEmpty(),
                    onDashboard = openHome,
                    onContinueKyc = { showNotAvailable("KYC") },
                    onNotAvailable = showNotAvailable,
                )
            }
            composable<Home> {
                HomeScreen(
                    onSessionExpired = backToLogin,
                    onNotificationClick = { showNotAvailable("Notifications") },
                    onProfileClick = { showNotAvailable("Profile") },
                    onViewAccountClick = { showNotAvailable("Account details") },
                    onCompleteOnboardingClick = { showNotAvailable("KYC") },
                    onSeeRulesClick = { showNotAvailable("Split rules") },
                    onWalletsClick = { showNotAvailable("Wallets") },
                    onBeneficiariesClick = { showNotAvailable("Beneficiaries") },
                    onNotAvailable = showNotAvailable,
                )
            }
        }
    }
}
