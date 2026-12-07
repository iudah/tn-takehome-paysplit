package ng.tnbuild.takehome.paysplit.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.parameter
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class UploadFile(
    val fileName: String,
    val bytes: ByteArray,
    val contentType: ContentType = ContentType.Image.JPEG,
)

/**
 * Thin client for the PaySplit backend. Every call returns [Result] so screens
 * can render backend messages without try/catch noise.
 */
object PaySplitApi {
    private const val BASE_URL = "https://paysplit-be-dev-14573850302.europe-west1.run.app"

    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
        }

    private val client =
        HttpClient {
            install(ContentNegotiation) {
                json(json)
            }
        }

    // -----------------------------------------------------------------------
    // Auth
    // -----------------------------------------------------------------------

    suspend fun signup(request: SignupRequest): Result<MessageResponse> =
        request(HttpMethod.Post, "/api/v1/auth/signup", body = json.encodeToString(request), authenticated = false)

    suspend fun verifyEmail(
        email: String,
        code: String,
    ): Result<VerifyCodeResponse> =
        request(
            HttpMethod.Post,
            "/api/v1/auth/email/verify",
            body = json.encodeToString(VerifyCodeRequest(email, code)),
            authenticated = false,
        )

    suspend fun resendEmailCode(email: String): Result<MessageResponse> =
        request(
            HttpMethod.Post,
            "/api/v1/auth/email/resend",
            body = json.encodeToString(ResendCodeRequest(email)),
            authenticated = false,
        )

    suspend fun setPassword(
        setupToken: String,
        password: String,
        confirmPassword: String,
    ): Result<AuthResponse> =
        request<AuthResponse>(
            HttpMethod.Post,
            "/api/v1/auth/password/set",
            body = json.encodeToString(SetPasswordRequest(password, confirmPassword)),
            token = setupToken,
        ).onSuccess { SessionStore.save(it) }

    suspend fun login(
        email: String,
        password: String,
        rememberMe: Boolean = false,
    ): Result<AuthResponse> =
        request<AuthResponse>(
            HttpMethod.Post,
            "/api/v1/auth/login",
            body = json.encodeToString(LoginRequest(email, password, rememberMe)),
            authenticated = false,
        ).onSuccess { SessionStore.save(it) }

    suspend fun me(): Result<MeResponse> =
        request<MeResponse>(HttpMethod.Get, "/api/v1/auth/me")
            .onSuccess { SessionStore.update(it.user, it.onboarding) }

    suspend fun logout(): Result<Unit> =
        noContent(HttpMethod.Post, "/api/v1/auth/logout")
            .onSuccess { SessionStore.clear() }

    suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
    ): Result<AuthResponse> =
        request<AuthResponse>(
            HttpMethod.Post,
            "/api/v1/auth/password/change",
            body = json.encodeToString(ChangePasswordRequest(currentPassword, newPassword, confirmPassword)),
        ).onSuccess { SessionStore.save(it) }

    suspend fun forgotPassword(email: String): Result<MessageResponse> =
        request(
            HttpMethod.Post,
            "/api/v1/auth/password/forgot",
            body = json.encodeToString(ForgotPasswordRequest(email)),
            authenticated = false,
        )

    suspend fun verifyResetCode(
        email: String,
        code: String,
    ): Result<MessageResponse> =
        request(
            HttpMethod.Post,
            "/api/v1/auth/password/verify-code",
            body = json.encodeToString(VerifyCodeRequest(email, code)),
            authenticated = false,
        )

    suspend fun resetPassword(
        email: String,
        newPassword: String,
    ): Result<MessageResponse> =
        request(
            HttpMethod.Post,
            "/api/v1/auth/password/reset",
            body = json.encodeToString(ResetPasswordRequest(email, newPassword)),
            authenticated = false,
        )

    // -----------------------------------------------------------------------
    // Dashboard / salary account
    // -----------------------------------------------------------------------

    suspend fun dashboardSummary(): Result<DashboardSummary> = request(HttpMethod.Get, "/api/v1/dashboard/summary")

    suspend fun cashFlow(
        from: String? = null,
        to: String? = null,
    ): Result<CashFlowResponse> =
        request(
            HttpMethod.Get,
            "/api/v1/dashboard/cash-flow",
            query = mapOf("from" to from, "to" to to),
        )

    suspend fun salaryAccount(): Result<SalaryAccount> = request(HttpMethod.Get, "/api/v1/salary-account")

    suspend fun simulateCredit(request: SimulateCreditRequest): Result<SalaryAccount> =
        request(
            HttpMethod.Post,
            "/api/v1/salary-account/simulate-credit",
            body = json.encodeToString(request),
        )

    // -----------------------------------------------------------------------
    // Setup / profile
    // -----------------------------------------------------------------------

    suspend fun setupProgress(): Result<SetupProgressResponse> = request(HttpMethod.Get, "/api/v1/setup/progress")

    suspend fun getIncome(): Result<IncomeResponse> = request(HttpMethod.Get, "/api/v1/setup/income")

    suspend fun upsertIncome(request: UpsertIncomeRequest): Result<IncomeResponse> =
        request(
            HttpMethod.Put,
            "/api/v1/setup/income",
            body = json.encodeToString(request),
        )

    suspend fun profile(): Result<ProfileResponse> = request(HttpMethod.Get, "/api/v1/users/me/profile")

    suspend fun updateProfile(request: UpdateProfileRequest): Result<ProfileResponse> =
        request(
            HttpMethod.Patch,
            "/api/v1/users/me",
            body = json.encodeToString(request),
        )

    suspend fun notificationPreferences(): Result<NotificationPreferencesResponse> =
        request(HttpMethod.Get, "/api/v1/users/me/notification-preferences")

    suspend fun updateNotificationPreferences(request: UpdateNotificationPreferencesRequest): Result<NotificationPreferencesResponse> =
        request(
            HttpMethod.Put,
            "/api/v1/users/me/notification-preferences",
            body = json.encodeToString(request),
        )

    suspend fun uploadProfileImage(file: UploadFile): Result<MessageResponse> =
        multipart("/api/v1/users/me/profile-image", files = mapOf("image" to file), method = HttpMethod.Put)

    suspend fun removeProfileImage(): Result<Unit> = noContent(HttpMethod.Delete, "/api/v1/users/me/profile-image")

    // -----------------------------------------------------------------------
    // Reference data
    // -----------------------------------------------------------------------

    suspend fun categories(): Result<List<Category>> = request(HttpMethod.Get, "/api/v1/categories", authenticated = false)

    suspend fun banks(): Result<List<Bank>> = request(HttpMethod.Get, "/api/v1/banks")

    // -----------------------------------------------------------------------
    // Wallets
    // -----------------------------------------------------------------------

    suspend fun wallets(): Result<List<Wallet>> = request(HttpMethod.Get, "/api/v1/wallets")

    suspend fun createWallet(request: CreateWalletRequest): Result<Wallet> =
        request(
            HttpMethod.Post,
            "/api/v1/wallets",
            body = json.encodeToString(request),
        )

    suspend fun wallet(id: String): Result<Wallet> = request(HttpMethod.Get, "/api/v1/wallets/$id")

    suspend fun updateWallet(
        id: String,
        request: UpdateWalletRequest,
    ): Result<Wallet> =
        request(
            HttpMethod.Patch,
            "/api/v1/wallets/$id",
            body = json.encodeToString(request),
        )

    suspend fun deleteWallet(id: String): Result<Unit> = noContent(HttpMethod.Delete, "/api/v1/wallets/$id")

    suspend fun walletTransactions(
        id: String,
        page: Int = 1,
        limit: Int = 10,
        filter: String = "all",
        search: String? = null,
    ): Result<Paginated<Transaction>> =
        request(
            HttpMethod.Get,
            "/api/v1/wallets/$id/transactions",
            query =
                mapOf(
                    "page" to page.toString(),
                    "limit" to limit.toString(),
                    "filter" to filter,
                    "search" to search,
                ),
        )

    suspend fun moveWalletFunds(
        id: String,
        amount: Long,
    ): Result<Wallet> =
        request(
            HttpMethod.Post,
            "/api/v1/wallets/$id/move",
            body = json.encodeToString(MoveWalletFundsRequest(amount)),
        )

    suspend fun accentColors(): Result<List<AccentColor>> = request(HttpMethod.Get, "/api/v1/wallets/accent-colors")

    suspend fun walletActivity(
        page: Int = 1,
        limit: Int = 10,
        direction: String = "all",
        search: String? = null,
    ): Result<Paginated<Transaction>> =
        request(
            HttpMethod.Get,
            "/api/v1/wallets/activity",
            query =
                mapOf(
                    "page" to page.toString(),
                    "limit" to limit.toString(),
                    "direction" to direction,
                    "search" to search,
                ),
        )

    // -----------------------------------------------------------------------
    // Beneficiaries
    // -----------------------------------------------------------------------

    suspend fun resolveAccount(request: ResolveAccountRequest): Result<ResolvedAccount> =
        request(
            HttpMethod.Post,
            "/api/v1/beneficiaries/resolve",
            body = json.encodeToString(request),
        )

    suspend fun beneficiaries(
        page: Int = 1,
        limit: Int = 10,
        status: String = "all",
        search: String? = null,
    ): Result<Paginated<Beneficiary>> =
        request(
            HttpMethod.Get,
            "/api/v1/beneficiaries",
            query =
                mapOf(
                    "page" to page.toString(),
                    "limit" to limit.toString(),
                    "status" to status,
                    "search" to search,
                ),
        )

    suspend fun createBeneficiary(request: CreateBeneficiaryRequest): Result<Beneficiary> =
        request(
            HttpMethod.Post,
            "/api/v1/beneficiaries",
            body = json.encodeToString(request),
        )

    suspend fun beneficiary(id: String): Result<Beneficiary> = request(HttpMethod.Get, "/api/v1/beneficiaries/$id")

    suspend fun updateBeneficiary(
        id: String,
        request: UpdateBeneficiaryRequest,
    ): Result<Beneficiary> =
        request(
            HttpMethod.Patch,
            "/api/v1/beneficiaries/$id",
            body = json.encodeToString(request),
        )

    suspend fun deleteBeneficiary(id: String): Result<Unit> = noContent(HttpMethod.Delete, "/api/v1/beneficiaries/$id")

    suspend fun beneficiaryTransactions(
        id: String,
        page: Int = 1,
        limit: Int = 10,
        search: String? = null,
    ): Result<Paginated<Transaction>> =
        request(
            HttpMethod.Get,
            "/api/v1/beneficiaries/$id/transactions",
            query =
                mapOf(
                    "page" to page.toString(),
                    "limit" to limit.toString(),
                    "search" to search,
                ),
        )

    // -----------------------------------------------------------------------
    // Split rules
    // -----------------------------------------------------------------------

    suspend fun splitRuleSummary(): Result<SplitRuleSummary> = request(HttpMethod.Get, "/api/v1/split-rules/summary")

    suspend fun splitRules(
        page: Int = 1,
        limit: Int = 10,
        status: String = "all",
        search: String? = null,
    ): Result<Paginated<SplitRule>> =
        request(
            HttpMethod.Get,
            "/api/v1/split-rules",
            query =
                mapOf(
                    "page" to page.toString(),
                    "limit" to limit.toString(),
                    "status" to status,
                    "search" to search,
                ),
        )

    suspend fun createSplitRule(request: CreateSplitRuleRequest): Result<SplitRule> =
        request(
            HttpMethod.Post,
            "/api/v1/split-rules",
            body = json.encodeToString(request),
        )

    suspend fun splitRule(id: String): Result<SplitRule> = request(HttpMethod.Get, "/api/v1/split-rules/$id")

    suspend fun updateSplitRule(
        id: String,
        request: UpdateSplitRuleRequest,
    ): Result<SplitRule> =
        request(
            HttpMethod.Patch,
            "/api/v1/split-rules/$id",
            body = json.encodeToString(request),
        )

    suspend fun deleteSplitRule(id: String): Result<Unit> = noContent(HttpMethod.Delete, "/api/v1/split-rules/$id")

    // -----------------------------------------------------------------------
    // Transactions
    // -----------------------------------------------------------------------

    suspend fun transactions(
        page: Int = 1,
        limit: Int = 10,
        type: String = "all",
        direction: String = "all",
        status: String? = null,
        search: String? = null,
        from: String? = null,
        to: String? = null,
    ): Result<Paginated<Transaction>> =
        request(
            HttpMethod.Get,
            "/api/v1/transactions",
            query =
                mapOf(
                    "page" to page.toString(),
                    "limit" to limit.toString(),
                    "type" to type,
                    "direction" to direction,
                    "status" to status,
                    "search" to search,
                    "from" to from,
                    "to" to to,
                ),
        )

    suspend fun exportTransactions(
        type: String = "all",
        direction: String = "all",
        status: String? = null,
        search: String? = null,
        from: String? = null,
        to: String? = null,
    ): Result<String> =
        requestText(
            HttpMethod.Get,
            "/api/v1/transactions/export",
            query =
                mapOf(
                    "type" to type,
                    "direction" to direction,
                    "status" to status,
                    "search" to search,
                    "from" to from,
                    "to" to to,
                ),
        )

    suspend fun transactionReceipt(id: String): Result<Transaction> = request(HttpMethod.Get, "/api/v1/transactions/$id")

    // -----------------------------------------------------------------------
    // Split runs
    // -----------------------------------------------------------------------

    suspend fun runSplitNow(): Result<SplitRun> = request(HttpMethod.Post, "/api/v1/split-runs")

    suspend fun splitRuns(
        page: Int = 1,
        limit: Int = 10,
    ): Result<Paginated<SplitRun>> =
        request(
            HttpMethod.Get,
            "/api/v1/split-runs",
            query = mapOf("page" to page.toString(), "limit" to limit.toString()),
        )

    suspend fun splitRun(id: String): Result<SplitRun> = request(HttpMethod.Get, "/api/v1/split-runs/$id")

    // -----------------------------------------------------------------------
    // Notifications
    // -----------------------------------------------------------------------

    suspend fun notifications(
        page: Int = 1,
        limit: Int = 10,
        unreadOnly: Boolean = false,
    ): Result<Paginated<AppNotification>> =
        request(
            HttpMethod.Get,
            "/api/v1/notifications",
            query =
                mapOf(
                    "page" to page.toString(),
                    "limit" to limit.toString(),
                    "unreadOnly" to unreadOnly.toString(),
                ),
        )

    suspend fun markNotificationRead(id: String): Result<Unit> = noContent(HttpMethod.Post, "/api/v1/notifications/$id/read")

    suspend fun markAllNotificationsRead(): Result<Unit> = noContent(HttpMethod.Post, "/api/v1/notifications/read-all")

    // -----------------------------------------------------------------------
    // KYC
    // -----------------------------------------------------------------------

    suspend fun kycCountries(): Result<List<KycCountry>> = request(HttpMethod.Get, "/api/v1/kyc/countries", authenticated = false)

    suspend fun kycStatus(): Result<KycStatusResponse> = request(HttpMethod.Get, "/api/v1/kyc/status")

    suspend fun updateKycProfile(request: UpdateProfileRequest): Result<KycStatusResponse> =
        request(
            HttpMethod.Put,
            "/api/v1/kyc/profile",
            body = json.encodeToString(request),
        )

    suspend fun verifyNigeriaIdentity(request: NigeriaIdentityRequest): Result<KycActionResponse> =
        request(
            HttpMethod.Post,
            "/api/v1/kyc/identity/nigeria",
            body = json.encodeToString(request),
        )

    suspend fun verifyInternationalIdentity(
        documentType: String,
        front: UploadFile,
        back: UploadFile? = null,
    ): Result<KycActionResponse> {
        val files =
            buildMap {
                put("front", front)
                back?.let { put("back", it) }
            }
        return multipart(
            "/api/v1/kyc/identity/international",
            files = files,
            fields = mapOf("documentType" to documentType),
        )
    }

    suspend fun verifyLiveness(selfie: UploadFile): Result<KycActionResponse> =
        multipart("/api/v1/kyc/liveness", files = mapOf("selfie" to selfie))

    suspend fun addSalaryAccountIdentity(request: NigeriaIdentityRequest): Result<SalaryAccount> =
        request(
            HttpMethod.Post,
            "/api/v1/salary-account/identity",
            body = json.encodeToString(request),
        )

    // -----------------------------------------------------------------------
    // Request plumbing
    // -----------------------------------------------------------------------

    private suspend inline fun <reified T> request(
        method: HttpMethod,
        path: String,
        body: String? = null,
        query: Map<String, String?> = emptyMap(),
        token: String? = null,
        authenticated: Boolean = true,
    ): Result<T> =
        try {
            val response =
                client.request("$BASE_URL$path") {
                    this.method = method
                    query.forEach { (key, value) ->
                        if (value != null) parameter(key, value)
                    }
                    if (body != null) {
                        contentType(ContentType.Application.Json)
                        setBody(body)
                    }
                    resolveToken(token, authenticated)?.let {
                        headers.append(HttpHeaders.Authorization, "Bearer $it")
                    }
                }
            if (response.status.isSuccess()) {
                Result.success(response.body<T>())
            } else {
                Result.failure(response.toApiException())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }

    private suspend fun noContent(
        method: HttpMethod,
        path: String,
        body: String? = null,
    ): Result<Unit> =
        try {
            val response =
                client.request("$BASE_URL$path") {
                    this.method = method
                    if (body != null) {
                        contentType(ContentType.Application.Json)
                        setBody(body)
                    }
                    resolveToken(null, true)?.let {
                        headers.append(HttpHeaders.Authorization, "Bearer $it")
                    }
                }
            if (response.status.isSuccess()) {
                Result.success(Unit)
            } else {
                Result.failure(response.toApiException())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }

    private suspend fun requestText(
        method: HttpMethod,
        path: String,
        query: Map<String, String?> = emptyMap(),
    ): Result<String> =
        try {
            val response =
                client.request("$BASE_URL$path") {
                    this.method = method
                    query.forEach { (key, value) ->
                        if (value != null) parameter(key, value)
                    }
                    resolveToken(null, true)?.let {
                        headers.append(HttpHeaders.Authorization, "Bearer $it")
                    }
                }
            if (response.status.isSuccess()) {
                Result.success(response.bodyAsText())
            } else {
                Result.failure(response.toApiException())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }

    private suspend inline fun <reified T> multipart(
        path: String,
        files: Map<String, UploadFile>,
        fields: Map<String, String> = emptyMap(),
        method: HttpMethod = HttpMethod.Post,
    ): Result<T> =
        try {
            val response =
                client.request("$BASE_URL$path") {
                    this.method = method
                    setBody(
                        MultiPartFormDataContent(
                            formData {
                                fields.forEach { (key, value) -> append(key, value) }
                                files.forEach { (key, file) ->
                                    append(
                                        key,
                                        file.bytes,
                                        Headers.build {
                                            append(HttpHeaders.ContentType, file.contentType.toString())
                                            append(
                                                HttpHeaders.ContentDisposition,
                                                "filename=\"${file.fileName}\"",
                                            )
                                        },
                                    )
                                }
                            },
                        ),
                    )
                    resolveToken(null, true)?.let {
                        headers.append(HttpHeaders.Authorization, "Bearer $it")
                    }
                }
            if (response.status.isSuccess()) {
                Result.success(response.body<T>())
            } else {
                Result.failure(response.toApiException())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }

    private fun resolveToken(
        token: String?,
        authenticated: Boolean,
    ): String? =
        token
            ?: if (authenticated) {
                SessionStore.currentToken()
            } else {
                null
            }

    private suspend fun HttpResponse.toApiException(): ApiException {
        val text = runCatching { bodyAsText() }.getOrDefault("")
        val error = runCatching { json.decodeFromString<ApiError>(text) }.getOrNull()
        val message =
            error?.message
                ?: text.ifBlank { "Request failed (${status.value})" }
        return ApiException(status.value, error?.code, message)
    }
}
