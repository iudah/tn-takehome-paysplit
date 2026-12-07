package ng.tnbuild.takehome.paysplit.data

/**
 * In-memory stand-in for the real PaySplit backend so the whole app runs offline.
 * Mirrors the method signatures used by MainContent/HomeScreen so callers swap
 * PaySplitApi -> FakeBackend with a simple find-and-replace.
 */
object FakeBackend {
    private var token: String? = null
    private var user = User(id = "u_1", email = "demo@paysplit.ng", firstName = "Ada", lastName = "Obi")

    suspend fun signup(request: SignupRequest): Result<MessageResponse> {
        user = User(id = "u_1", email = request.email, firstName = request.firstName, lastName = request.lastName)
        return Result.success(MessageResponse(message = "Signup successful", email = request.email))
    }

    suspend fun verifyEmail(email: String, code: String): Result<VerifyCodeResponse> =
        Result.success(VerifyCodeResponse(setupToken = "setup_${email.hashCode()}"))

    suspend fun resendEmailCode(email: String): Result<MessageResponse> =
        Result.success(MessageResponse(message = "Code sent", resendAvailableInSeconds = 60))

    suspend fun setPassword(setupToken: String, password: String, confirmPassword: String): Result<AuthResponse> {
        token = "tok_1"
        return Result.success(AuthResponse(accessToken = "tok_1", user = user))
            .onSuccess { SessionStore.save(it) }
    }

    suspend fun login(email: String, password: String, rememberMe: Boolean = false): Result<AuthResponse> {
        token = "tok_1"
        user = user.copy(email = email)
        return Result.success(AuthResponse(accessToken = "tok_1", user = user))
            .onSuccess { SessionStore.save(it) }
    }

    suspend fun forgotPassword(email: String): Result<MessageResponse> =
        Result.success(MessageResponse(message = "Code sent", resendAvailableInSeconds = 60))

    suspend fun verifyResetCode(email: String, code: String): Result<MessageResponse> =
        Result.success(MessageResponse(message = "Code verified"))

    suspend fun resetPassword(email: String, newPassword: String): Result<MessageResponse> =
        Result.success(MessageResponse(message = "Password reset"))

    suspend fun logout(): Result<Unit> {
        token = null
        return Result.success(Unit)
    }

    suspend fun dashboardSummary(): Result<DashboardSummary> =
        if (token == null) {
            Result.failure(ApiException(401, null, "Session expired"))
        } else {
            Result.success(
                DashboardSummary(
                    firstName = user.firstName,
                    salaryAccount = SalaryAccount(
                        status = "active",
                        accountNumber = "0123456789",
                        maskedAccountNumber = "0123****89",
                        accountName = "${user.firstName} ${user.lastName}",
                        balance = 85_000_000L,
                    ),
                    partition = SalaryPartition(
                        toWallets = 30_000_000L,
                        toBeneficiaries = 15_000_000L,
                        remaining = 40_000_000L,
                    ),
                    unreadNotifications = 1,
                )
            )
        }

    suspend fun splitRuleSummary(): Result<SplitRuleSummary> =
        Result.success(
            SplitRuleSummary(
                baselineSalary = 85_000_000L,
                toWallets = 30_000_000L,
                toBeneficiaries = 15_000_000L,
                remainder = 40_000_000L,
            )
        )

    suspend fun notifications(
        page: Int = 1,
        limit: Int = 10,
        unreadOnly: Boolean = false,
    ): Result<Paginated<AppNotification>> =
        Result.success(
            Paginated(
                data = listOf(
                    AppNotification(
                        id = "n1",
                        title = "Welcome to PaySplit",
                        body = "Your salary split is ready.",
                    )
                ),
                pagination = Pagination(total = 1),
            )
        )
}
