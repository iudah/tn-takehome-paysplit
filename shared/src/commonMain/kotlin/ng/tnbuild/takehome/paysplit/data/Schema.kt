package ng.tnbuild.takehome.paysplit.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

// ---------------------------------------------------------------------------
// Errors
// ---------------------------------------------------------------------------

@Serializable
data class ApiError(
    val statusCode: Int? = null,
    val error: String? = null,
    val code: String? = null,
    val message: String? = null,
)

class ApiException(
    val status: Int,
    val code: String? = null,
    override val message: String,
) : Exception(message)

// ---------------------------------------------------------------------------
// Auth
// ---------------------------------------------------------------------------

@Serializable
data class SignupRequest(
    val firstName: String,
    val lastName: String,
    val email: String,
)

@Serializable
data class VerifyCodeRequest(
    val email: String,
    val code: String,
)

@Serializable
data class ResendCodeRequest(
    val email: String,
)

@Serializable
data class SetPasswordRequest(
    val password: String,
    val confirmPassword: String,
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String,
    val rememberMe: Boolean = false,
)

@Serializable
data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String,
    val confirmPassword: String,
)

@Serializable
data class ForgotPasswordRequest(
    val email: String,
)

@Serializable
data class ResetPasswordRequest(
    val email: String,
    val newPassword: String,
)

@Serializable
data class MessageResponse(
    val message: String? = null,
    val email: String? = null,
    val resendAvailableInSeconds: Int? = null,
    val setupToken: String? = null,
    val setupTokenExpiresIn: Int? = null,
    val user: User? = null,
)

@Serializable
data class VerifyCodeResponse(
    val message: String? = null,
    val setupToken: String,
    val setupTokenExpiresIn: Int? = null,
    val user: User? = null,
)

@Serializable
data class AuthResponse(
    val accessToken: String,
    val tokenType: String? = null,
    val expiresIn: Long? = null,
    val user: User? = null,
    val onboarding: Onboarding? = null,
)

@Serializable
data class MeResponse(
    val user: User,
    val onboarding: Onboarding? = null,
)

@Serializable
data class User(
    val id: String? = null,
    val email: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val phoneNumber: String? = null,
    val countryCode: String? = null,
    val currencyCode: String? = null,
    val profileImageUrl: String? = null,
    val isEmailVerified: Boolean? = null,
    val passwordSetAt: String? = null,
    val kycStatus: String? = null,
    val isActive: Boolean? = null,
    val role: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val lastLoginAt: String? = null,
) {
    val fullName: String
        get() = listOfNotNull(firstName, lastName).joinToString(" ").trim()
}

@Serializable
data class Onboarding(
    val emailVerified: Boolean = false,
    val passwordSet: Boolean = false,
    val profileCompleted: Boolean = false,
    val kycStatus: String? = null,
    val kyc: KycSummary? = null,
    val setupChecklist: SetupChecklist? = null,
    val progress: OnboardingProgress? = null,
    val nextStep: String? = null,
)

@Serializable
data class KycSummary(
    val identityStatus: String? = null,
    val livenessStatus: String? = null,
)

@Serializable
data class SetupChecklist(
    val salaryDateSet: Boolean = false,
    val hasWallet: Boolean = false,
    val hasBeneficiary: Boolean = false,
    val hasSplitRule: Boolean = false,
    val completed: Boolean = false,
)

@Serializable
data class OnboardingProgress(
    val signupCompleted: Boolean = false,
    val kycCompleted: Boolean = false,
    val setupCompleted: Boolean = false,
    val percent: Double = 0.0,
)

// ---------------------------------------------------------------------------
// Dashboard / salary account
// ---------------------------------------------------------------------------

@Serializable
data class DashboardSummary(
    val firstName: String? = null,
    val tier: Int? = null,
    val salaryAccount: SalaryAccount? = null,
    val income: Income? = null,
    val splitAllocation: SplitAllocation? = null,
    val wallets: WalletTotals? = null,
    val nextSplitRun: NextSplitRun? = null,
    val partition: SalaryPartition? = null,
    val unreadNotifications: Int = 0,
    val onboarding: Onboarding? = null,
)

@Serializable
data class SalaryAccount(
    val status: String? = null,
    val accountNumber: String? = null,
    val maskedAccountNumber: String? = null,
    val bankName: String? = null,
    val accounts: List<JsonElement> = emptyList(),
    val actionRequired: String? = null,
    val balance: Long = 0,
    val currency: String? = null,
    val accountName: String? = null,
) {
    val isActive: Boolean
        get() = status == "active"
}

@Serializable
data class Income(
    val employerName: String? = null,
    val monthlyAmount: Long = 0,
    val currency: String? = null,
    val paydayDay: Int? = null,
    val paydayLabel: String? = null,
    val nextPayday: String? = null,
    val updatedAt: String? = null,
)

@Serializable
data class SplitAllocation(
    val amount: Long = 0,
    val activeRules: Int = 0,
    val percentOfSalary: Double = 0.0,
)

@Serializable
data class WalletTotals(
    val total: Long = 0,
    val activeCount: Int = 0,
    val withTargetCount: Int = 0,
)

@Serializable
data class NextSplitRun(
    val date: String? = null,
    val fundStatus: String? = null,
)

@Serializable
data class SalaryPartition(
    val baselineSalary: Long? = null,
    val toWallets: Long = 0,
    val toBeneficiaries: Long = 0,
    val remaining: Long = 0,
    val remainingPercent: Double = 0.0,
)

@Serializable
data class CashFlowResponse(
    val from: String? = null,
    val to: String? = null,
    val granularity: String? = null,
    val buckets: List<CashFlowBucket> = emptyList(),
    val totals: CashFlowTotals? = null,
    val monthOverMonth: MonthOverMonth? = null,
)

@Serializable
data class CashFlowBucket(
    val period: String? = null,
    val inflow: Long = 0,
    val toWallets: Long = 0,
    val toBeneficiaries: Long = 0,
    val movedBack: Long = 0,
)

@Serializable
data class CashFlowTotals(
    val inflow: Long = 0,
    val toWallets: Long = 0,
    val toBeneficiaries: Long = 0,
    val movedBack: Long = 0,
)

@Serializable
data class MonthOverMonth(
    val current: Long = 0,
    val previous: Long = 0,
    val changePercent: Double? = null,
)

@Serializable
data class SimulateCreditRequest(
    val amount: Long,
    val senderName: String? = null,
    val narration: String? = null,
)

// ---------------------------------------------------------------------------
// Setup / profile
// ---------------------------------------------------------------------------

@Serializable
data class UpsertIncomeRequest(
    val employerName: String,
    val monthlyAmount: Long,
    val paydayDay: Int,
)

@Serializable
data class SetupProgressResponse(
    val onboarding: Onboarding? = null,
)

@Serializable
data class IncomeResponse(
    val income: Income? = null,
    val onboarding: Onboarding? = null,
)

@Serializable
data class UpdateProfileRequest(
    val firstName: String? = null,
    val lastName: String? = null,
    val phoneNumber: String? = null,
)

@Serializable
data class ProfileResponse(
    val user: User? = null,
    val accountId: String? = null,
    val memberSince: String? = null,
    val tier: Int? = null,
    val namesLocked: Boolean? = null,
    val salaryAccount: SalaryAccount? = null,
    val income: Income? = null,
    val security: SecurityInfo? = null,
    val notificationPreferences: NotificationPreferencesResponse? = null,
    val onboarding: Onboarding? = null,
)

@Serializable
data class SecurityInfo(
    val passwordLastUpdated: String? = null,
)

@Serializable
data class NotificationPreferencesResponse(
    val preferences: NotificationChannels? = null,
    val topics: Map<String, String> = emptyMap(),
    val deliveredChannels: List<String> = emptyList(),
)

@Serializable
data class NotificationChannels(
    val push: ChannelPreferences? = null,
    val sms: ChannelPreferences? = null,
    val email: ChannelPreferences? = null,
)

@Serializable
data class ChannelPreferences(
    val salaryReceived: Boolean? = null,
    val splitCompleted: Boolean? = null,
    val transferUpdates: Boolean? = null,
    val accountUpdates: Boolean? = null,
)

@Serializable
data class UpdateNotificationPreferencesRequest(
    val push: ChannelPreferences? = null,
    val sms: ChannelPreferences? = null,
    val email: ChannelPreferences? = null,
)

// ---------------------------------------------------------------------------
// Reference data
// ---------------------------------------------------------------------------

@Serializable
data class Category(
    val id: String? = null,
    val name: String? = null,
    val slug: String? = null,
)

@Serializable
data class AccentColor(
    val key: String? = null,
    val hex: String? = null,
)

@Serializable
data class Bank(
    val code: String? = null,
    val name: String? = null,
)

// ---------------------------------------------------------------------------
// Wallets
// ---------------------------------------------------------------------------

@Serializable
data class CreateWalletRequest(
    val name: String,
    val categoryId: String,
    val accentColor: String,
    val targetAmount: Long? = null,
)

@Serializable
data class UpdateWalletRequest(
    val name: String? = null,
    val categoryId: String? = null,
    val accentColor: String? = null,
    val targetAmount: Long? = null,
)

@Serializable
data class MoveWalletFundsRequest(
    val amount: Long,
)

@Serializable
data class Wallet(
    val id: String? = null,
    val name: String? = null,
    val category: Category? = null,
    val accentColor: String? = null,
    val accentHex: String? = null,
    val targetAmount: Long? = null,
    val balance: Long = 0,
    val progressPercent: Double? = null,
    val currency: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val stats: WalletStats? = null,
    val linkedRule: JsonElement? = null,
)

@Serializable
data class WalletStats(
    val availableBalance: Long = 0,
    val totalAllocated: Long = 0,
    val totalMovedBack: Long = 0,
)

// ---------------------------------------------------------------------------
// Beneficiaries
// ---------------------------------------------------------------------------

@Serializable
data class ResolveAccountRequest(
    val bankCode: String,
    val accountNumber: String,
)

@Serializable
data class ResolvedAccount(
    val bankCode: String? = null,
    val bankName: String? = null,
    val accountNumber: String? = null,
    val accountName: String? = null,
)

@Serializable
data class CreateBeneficiaryRequest(
    val bankCode: String,
    val accountNumber: String,
    val categoryId: String,
    val narration: String? = null,
)

@Serializable
data class UpdateBeneficiaryRequest(
    val categoryId: String? = null,
    val narration: String? = null,
    val status: String? = null,
)

@Serializable
data class Beneficiary(
    val id: String? = null,
    val name: String? = null,
    val accountName: String? = null,
    val accountNumber: String? = null,
    val maskedAccountNumber: String? = null,
    val bankCode: String? = null,
    val bankName: String? = null,
    val category: Category? = null,
    val narration: String? = null,
    val status: String? = null,
    val totalAllocated: Long? = null,
    val linkedRule: JsonElement? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
) {
    val displayName: String
        get() = accountName ?: name ?: "Beneficiary"
}

// ---------------------------------------------------------------------------
// Split rules
// ---------------------------------------------------------------------------

@Serializable
data class CreateSplitRuleRequest(
    val name: String,
    val priority: Int,
    val destinationType: String,
    val walletId: String? = null,
    val beneficiaryId: String? = null,
    val method: String,
    val value: Double,
    val status: String = "active",
)

@Serializable
data class UpdateSplitRuleRequest(
    val name: String? = null,
    val priority: Int? = null,
    val destinationType: String? = null,
    val walletId: String? = null,
    val beneficiaryId: String? = null,
    val method: String? = null,
    val value: Double? = null,
    val status: String? = null,
)

@Serializable
data class SplitRule(
    val id: String? = null,
    val name: String? = null,
    val priority: Int? = null,
    val destinationType: String? = null,
    val walletId: String? = null,
    val beneficiaryId: String? = null,
    val method: String? = null,
    val value: Double? = null,
    val status: String? = null,
    val destination: JsonElement? = null,
    val wallet: Wallet? = null,
    val beneficiary: Beneficiary? = null,
    val allocatedThisMonth: Long? = null,
    val nextRun: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

@Serializable
data class SplitRuleSummary(
    val baselineSalary: Long? = null,
    val totalAllocated: Long = 0,
    val allocatedPercent: Double = 0.0,
    val remainder: Long = 0,
    val remainderPercent: Double = 0.0,
    val overAllocated: Boolean = false,
    val activeRules: Int = 0,
    val toWallets: Long = 0,
    val toBeneficiaries: Long = 0,
    val segments: List<JsonElement> = emptyList(),
)

// ---------------------------------------------------------------------------
// Transactions
// ---------------------------------------------------------------------------

@Serializable
data class Transaction(
    val id: String? = null,
    val reference: String? = null,
    val type: String? = null,
    val direction: String? = null,
    val status: String? = null,
    val amount: Long? = null,
    val signedAmount: Long? = null,
    val currency: String? = null,
    val narration: String? = null,
    val category: String? = null,
    val destinationName: String? = null,
    val wallet: JsonElement? = null,
    val beneficiary: JsonElement? = null,
    val createdAt: String? = null,
    val completedAt: String? = null,
    val receipt: JsonElement? = null,
)

// ---------------------------------------------------------------------------
// Split runs
// ---------------------------------------------------------------------------

@Serializable
data class SplitRun(
    val id: String? = null,
    val status: String? = null,
    val trigger: String? = null,
    val amount: Long? = null,
    val allocated: Long? = null,
    val skipped: List<JsonElement> = emptyList(),
    val transactions: List<Transaction> = emptyList(),
    val createdAt: String? = null,
    val completedAt: String? = null,
)

// ---------------------------------------------------------------------------
// Notifications
// ---------------------------------------------------------------------------

@Serializable
data class AppNotification(
    val id: String? = null,
    val type: String? = null,
    val title: String? = null,
    val body: String? = null,
    val message: String? = null,
    val read: Boolean? = null,
    val isRead: Boolean? = null,
    val createdAt: String? = null,
    val data: JsonElement? = null,
) {
    val isUnread: Boolean
        get() = !(read ?: isRead ?: false)

    val displayBody: String
        get() = body ?: message ?: ""
}

// ---------------------------------------------------------------------------
// Pagination
// ---------------------------------------------------------------------------

@Serializable
data class Pagination(
    val total: Int = 0,
    val page: Int = 1,
    val limit: Int = 10,
    val pages: Int = 0,
)

@Serializable
data class Paginated<T>(
    val data: List<T> = emptyList(),
    val pagination: Pagination? = null,
    val unreadCount: Int? = null,
)

// ---------------------------------------------------------------------------
// KYC
// ---------------------------------------------------------------------------

@Serializable
data class KycCountry(
    val code: String? = null,
    val name: String? = null,
    val dialCode: String? = null,
    val currency: String? = null,
    val region: String? = null,
    val methods: List<String> = emptyList(),
)

@Serializable
data class KycStatusResponse(
    val kycStatus: String? = null,
    val currentStep: String? = null,
    val steps: KycSteps? = null,
    val onboarding: Onboarding? = null,
)

@Serializable
data class KycSteps(
    val profile: KycProfileStep? = null,
    val identity: KycIdentityStep? = null,
    val liveness: KycLivenessStep? = null,
)

@Serializable
data class KycProfileStep(
    val completed: Boolean = false,
    val countryCode: String? = null,
    val phoneNumber: String? = null,
    val currencyCode: String? = null,
)

@Serializable
data class KycIdentityStep(
    val status: String? = null,
    val region: String? = null,
    val method: String? = null,
    val maskedIdNumber: String? = null,
    val failureReason: String? = null,
    val attemptsRemaining: Int? = null,
    val retryAvailableAt: String? = null,
)

@Serializable
data class KycLivenessStep(
    val status: String? = null,
    val failureReason: String? = null,
    val attemptsRemaining: Int? = null,
    val retryAvailableAt: String? = null,
)

@Serializable
data class NigeriaIdentityRequest(
    val method: String,
    val idNumber: String,
)

@Serializable
data class KycActionResponse(
    val message: String? = null,
    val kycStatus: String? = null,
    val onboarding: Onboarding? = null,
)
