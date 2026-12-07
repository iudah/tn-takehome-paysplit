#!/usr/bin/env bash
# ./rescue.sh [project-root]
#
# Makes the PaySplit app fully runnable offline by:
#   1. Adding a FakeBackend.kt (in-memory stand-in for the remote API)
#   2. Rewiring MainContent.kt + HomeScreen.kt to use FakeBackend
#   3. Disabling token persistence so the app always starts at Login
#   4. De-duplicating the broken WelcomeSuccess.kt header (won't compile otherwise)
#
# Backs up every touched file, is idempotent, and prints a rollback command.

set -euo pipefail

ROOT="${1:-.}"
cd "$ROOT"

echo "==> Locating source files..."
find_src() {
    find . -name "$1" -not -path "*/build/*" -not -path "*/.gradle/*" 2>/dev/null | head -1
}

SESSION_STORE=$(find_src "SessionStore.kt")
MAIN_CONTENT=$(find_src "MainContent.kt")
HOME_SCREEN=$(find_src "HomeScreen.kt")
WELCOME=$(find_src "WelcomeSuccess.kt")
PAYSPLIT_API=$(find_src "PaySplitApi.kt")

for f in "$SESSION_STORE" "$MAIN_CONTENT" "$HOME_SCREEN" "$WELCOME" "$PAYSPLIT_API"; do
    if [ -z "$f" ] || [ ! -f "$f" ]; then
        echo "ERROR: could not find a required source file (missing: $f)" >&2
        exit 1
    fi
done

DATA_DIR=$(dirname "$PAYSPLIT_API")

echo "==> Backing up originals..."
STAMP=$(date +%Y%m%d_%H%M%S)
BACKUP=".rescue_backup_$STAMP"
mkdir -p "$BACKUP"
for f in "$SESSION_STORE" "$MAIN_CONTENT" "$HOME_SCREEN" "$WELCOME"; do
    cp "$f" "$BACKUP/$(basename "$f")"
done
echo "    -> $BACKUP"

echo "==> Writing FakeBackend.kt..."
cat > "$DATA_DIR/FakeBackend.kt" << 'FAKE_EOF'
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
FAKE_EOF

echo "==> Rewiring MainContent.kt..."
perl -i -pe 's/PaySplitApi\./FakeBackend./g' "$MAIN_CONTENT"
perl -i -pe 's/^import ng\.tnbuild\.takehome\.paysplit\.data\.PaySplitApi$/import ng.tnbuild.takehome.paysplit.data.FakeBackend/' "$MAIN_CONTENT"

echo "==> Rewiring HomeScreen.kt..."
perl -i -pe 's/PaySplitApi\./FakeBackend./g' "$HOME_SCREEN"
perl -i -pe 's/^import ng\.tnbuild\.takehome\.paysplit\.data\.PaySplitApi$/import ng.tnbuild.takehome.paysplit.data.FakeBackend/' "$HOME_SCREEN"

echo "==> Disabling token persistence (demo mode)..."
perl -0777 -i -pe 's/fun currentToken\(\): String\? = _state\.value\.token \?: PlatformTokenStore\.read\(\)/fun currentToken(): String? = _state.value.token \/* demo: no persistence *\//s' "$SESSION_STORE"
perl -0777 -i -pe 's/fun restore\(\)\s*\{[^}]*PlatformTokenStore\.read\(\)[^}]*\}/fun restore() { \/* demo: no persistence *\/ }/s' "$SESSION_STORE"

echo "==> De-duplicating WelcomeSuccess.kt header..."
# The shipped file has TWO `package` lines. Kotlin rejects that. Keep only the second block.
perl -0777 -i -pe 's/\Apackage [^\n]+\n.*?(?=^package )//sm' "$WELCOME"

echo ""
echo "==> Done. Backups in: $BACKUP"
echo ""
echo "Run the app:"
echo "    ./gradlew :androidApp:installDebug    # Android"
echo "    ./gradlew :composeApp:run             # Desktop (fastest loop)"
echo ""
echo "Rollback:"
echo "    cp $BACKUP/SessionStore.kt   $SESSION_STORE"
echo "    cp $BACKUP/MainContent.kt    $MAIN_CONTENT"
echo "    cp $BACKUP/HomeScreen.kt     $HOME_SCREEN"
echo "    cp $BACKUP/WelcomeSuccess.kt $WELCOME"
echo "    rm $DATA_DIR/FakeBackend.kt"
