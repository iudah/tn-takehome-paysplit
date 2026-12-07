# PaySplit — Take-Home Submission

A Kotlin Multiplatform / Compose Multiplatform app for salary splitting: users sign up,
verify their email, set a password, and land on a dashboard showing their salary account,
partition breakdown, and split cash flow.

> **Offline demo mode:** the app is currently wired to an in-memory `FakeBackend` so it
> runs end-to-end without any network. The real Ktor client (`PaySplitApi`) is still in
> the repo, untouched — see [Switching back to the real backend](#switching-back-to-the-real-backend).

---

## 1. Setup

### Prerequisites

- **JDK 17+**
- **Android Studio** (Ladybug or newer) with the Kotlin Multiplatform plugin, or **IntelliJ IDEA** with the KMP plugin
- **Xcode 15+** (only for the iOS target)
- Android SDK (API 34 recommended)

### Clone & sync

```bash
git clone [https://github.com/iudah/tn-takehome-paysplit](https://github.com/iudah/tn-takehome-paysplit)
cd PaySplit
```

Open the project root in Android Studio / IntelliJ. Let Gradle sync finish.

### Module layout

| Module       | Purpose                                                                     |
| ------------ | --------------------------------------------------------------------------- |
| `shared`     | KMP module — all UI, navigation, API client, DTOs, design system, resources |
| `androidApp` | Android shell (MainActivity)                                                |
| `iosApp`     | Xcode project (Swift entry point)                                           |

---

## 2. How to run

### Android

```bash
./gradlew :androidApp:installDebug
```

Or select the **androidApp** run configuration and pick an emulator/device.

### iOS

Open `iosApp/iosApp.xcodeproj` in Xcode, pick a simulator, Run.

### Quick compile check (no device needed)

```bash
./gradlew :shared:compileAndroidMain --no-daemon
```

### Tests

```bash
./gradlew allTests
```

---

## 3. Scripts in the repo

Two bash scripts are included so the app is reproducible from a cold checkout. Both
are idempotent and back up every file they touch to `.rescue_backup_<timestamp>/`.

| Script         | What it does                                                                                                                                                                                                                                                                                                                  |
| -------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `rescue.sh`    | Adds `FakeBackend.kt`, rewires `MainContent`/`HomeScreen` from `PaySplitApi` to `FakeBackend`, disables token persistence so the app always launches at Login, and de-duplicates the `WelcomeSuccess.kt` header.                                                                                                              |
| `fix_build.sh` | Repairs compile errors that can result from running `rescue.sh` on an older tree: renames stray `PaySplitApi` refs, de-dupes imports, ensures `FakeBackend` is imported, adds missing `Icon` / `scan_linear` imports to `HomeScreen`, and (if the `scan_linear` asset is absent) rewrites `BellIcon` as a pure `Canvas` bell. |

Run either from the project root:

```bash
bash rescue.sh
bash fix_build.sh
```

---

## 4. Project structure

```
shared/src/commonMain/kotlin/ng/tnbuild/takehome/paysplit/
├── App.kt                  # Root composable, splash -> MainContent crossfade
├── MainContent.kt          # NavHost + type-safe route graph
├── Colors.kt               # Design tokens (blue scale, grays, accents)
├── Typography.kt           # AppTypography + Inter / DM Sans families
├── Platform.kt             # expect declarations (platform name, date label)
├── onboarding/
│   ├── Login.kt
│   ├── CreateAccount.kt
│   ├── ForgotPassword.kt
│   ├── CheckEmail.kt       # 6-digit OTP with resend cooldown
│   ├── ResetPassword.kt
│   ├── SetPassword.kt
│   ├── WelcomeSuccess.kt   # Post-signup success + KYC CTA
│   ├── OnboardingHeader.kt # Shared back-button + title/subtitle
│   ├── PaySplitInput.kt    # Text + secure text field wrapper
│   └── PrimaryButton.kt
├── homepage/
│   ├── HomeScreen.kt       # Hero, salary card, partition donut, cash flow
│   └── BottomNav.kt        # Floating pill nav
├── data/
│   ├── PaySplitApi.kt      # Real Ktor client (one fun per endpoint)
│   ├── FakeBackend.kt      # In-memory stand-in used by the demo
│   ├── Schema.kt           # @Serializable DTOs
│   ├── SessionStore.kt     # StateFlow session + pending setup token
│   ├── TokenStore.kt       # expect object for token persistence
│   └── Formatters.kt       # Naira formatting (kobo -> Naira)
└── utils/
    └── NotAvailable.kt     # rememberNotAvailableHandler (snackbar helper)

shared/src/commonMain/composeResources/
├── drawable/               # paysplit_logo, radial_blur, scan_linear, success_bg, ...
└── font/                   # inter_regular/medium, dm_sans_regular
```

Navigation uses **type-safe routes** (`@Serializable` objects / data classes) via
`androidx.navigation.compose`. `CheckEmail` carries `email` plus a `CheckEmailFlow`
enum (`ForgotPassword` vs `CreateAccount`) so verify/resend branch without string parsing.

---

## 5. Approach

### Architecture

- **Unidirectional data flow with hoisted state.** Every screen owns only local UI
  state (`isLoading`, `error`, field values) and receives side effects as suspend
  lambdas (`onLogin`, `onSignUp`, `onVerify`, `onResend`, …). This is what lets the
  app swap `PaySplitApi` for `FakeBackend` with a single-file wiring change.
- **`Result`-based error handling.** Every endpoint returns `Result<T>`. `PaySplitApi`
  catches `CancellationException` and rethrows it; HTTP failures become a typed
  `ApiException(status, code, message)` parsed from the backend's `ApiError`. Screens
  call `.onSuccess` / `.onFailure` to drive spinners, inline errors, and info messages.
- **Session management.** `SessionStore` is a singleton backed by `StateFlow<SessionState>`
  holding token, user, and onboarding. A short-lived `pendingSetupToken` bridges email
  verification -> password setup without persistence.
- **One thin HTTP client.** `PaySplitApi` centralizes Ktor plumbing in four private
  helpers (`request<T>`, `noContent`, `requestText`, `multipart`) shared by ~60 endpoints.
  Auth-less calls opt out with `authenticated = false`.
- **"Not available" pattern.** Out-of-scope features (KYC, notifications, wallets,
  beneficiaries, switch account) route through `rememberNotAvailableHandler`, showing
  a snackbar instead of dead taps or crashes.

### Design system

Centralized in `Colors.kt` (a full blue scale `Blue50`..`Blue850`, gray ramp, accents)
and `Typography.kt` (`AppTypography` with explicit line heights and `LineHeightStyle`
trim settings). Reusable primitives — `PaySplitInputField`, `PrimaryButton`,
`OnboardingHeader` — keep screens thin and uniform.

### Notable UX details

- **OTP input** (`CheckEmail.kt`): six single-character `OutlinedTextField`s, numeric
  keyboard, resend with live countdown via `LaunchedEffect(cooldown)` + `delay(1_000)`.
  The email is rendered with a `buildAnnotatedString` span so only the address is
  `Blue500`.
- **Password strength** (`SetPassword.kt`): length >= 8 plus uppercase / lowercase /
  digit / special, then match confirmation, before submitting.
- **Secure fields** use `OutlinedSecureTextField` with `TextFieldState` and
  `TextObfuscationMode.RevealLastTyped`, plus an eye toggle.
- **Home dashboard** (`HomeScreen.kt`): gradient hero with radial-blur glow, an
  overlapping elevated salary-account card, a hand-drawn donut chart (`Canvas` arcs
  with `StrokeCap.Round`), and a stacked allocation bar for split cash flow. Icons
  (bell, eye, chevron, nav glyphs) are drawn with `Canvas` paths to avoid extra assets.
- **Loading / error states**: centered `CircularProgressIndicator` on first load,
  retry card on dashboard failure, 401 routed to session expiry.

### Data & formatting

Backend speaks **kobo** (integer Long). `Formatters.kt` converts to human Naira with
grouped thousands (`formatNaira` with decimals, `formatNairaCompact` for chart labels).
DTOs in `Schema.kt` use `JsonElement` for polymorphic fields (`wallet`, `beneficiary`,
`destination`, `segments`) and nullable defaults; the client sets `ignoreUnknownKeys`
and `coerceInputValues` so schema drift doesn't crash decoding.

---

## 6. Flow map

```
Login -> CreateAccount -> CheckEmail(CreateAccount) -> SetPassword -> WelcomeSuccess -> Home
  |                                                                        |
  +-> ForgotPassword -> CheckEmail(ForgotPassword) -> ResetPassword -> Login
  +-> Home (if SessionStore has a valid token)
```

| Screen               | Route                     | Side effect (demo)                                                                                              |
| -------------------- | ------------------------- | --------------------------------------------------------------------------------------------------------------- |
| `LoginPage`          | `Login`                   | `FakeBackend.login` -> `Home`                                                                                   |
| `CreateAccountPage`  | `CreateAccount`           | `FakeBackend.signup` -> `CheckEmail(CreateAccount)`                                                             |
| `ForgotPasswordPage` | `ForgotPassword`          | `FakeBackend.forgotPassword` -> `CheckEmail(ForgotPassword)`                                                    |
| `CheckEmailPage`     | `CheckEmail(email, flow)` | `verifyEmail` (saves `pendingSetupToken`) or `verifyResetCode`; resend via `resendEmailCode` / `forgotPassword` |
| `SetPasswordPage`    | `SetPassword`             | `FakeBackend.setPassword` -> `WelcomeSuccess`                                                                   |
| `ResetPasswordPage`  | `ResetPassword(email)`    | `FakeBackend.resetPassword` -> `Login`                                                                          |
| `WelcomeSuccessPage` | `WelcomeSuccess`          | Dashboard or snackbar-stub KYC                                                                                  |
| `HomeScreen`         | `Home`                    | `dashboardSummary` + `splitRuleSummary` + `notifications`                                                       |

---

## 7. Switching back to the real backend

`FakeBackend` and `PaySplitApi` share the exact same signatures. To go back:

```bash
# 1. Restore the two rewired files from the newest backup
LATEST=$(ls -d .rescue_backup_* | sort | tail -1)
cp "$LATEST/MainContent.kt" shared/src/commonMain/kotlin/ng/tnbuild/takehome/paysplit/
cp "$LATEST/HomeScreen.kt"  shared/src/commonMain/kotlin/ng/tnbuild/takehome/paysplit/homepage/

# 2. Remove the fake (optional — leaving it compiled is harmless)
rm shared/src/commonMain/kotlin/ng/tnbuild/takehome/paysplit/data/FakeBackend.kt

# 3. Re-enable token persistence in SessionStore.kt
#    currentToken() -> _state.value.token ?: PlatformTokenStore.read()
#    restore()      -> body that calls PlatformTokenStore.read()
```

The base URL lives in `PaySplitApi.BASE_URL`
(`https://paysplit-be-dev-14573850302.europe-west1.run.app`). No secrets are checked in.

---

## 8. Trade-offs & known cleanups

- Full API surface (wallets, beneficiaries, split rules, transactions, split runs,
  notifications, KYC) is implemented in `PaySplitApi` / `Schema.kt`. Only onboarding
  and the dashboard are wired to UI; the rest are intentional snackbar stubs so the
  effort stayed focused on the core flow.
- `CheckEmail.kt` positions its email line with `offset(y = (-24).dp)` to compensate
  for an empty `OnboardingHeader` subtitle. Cleaner fix: let `OnboardingHeader` accept
  arbitrary subtitle content.
- Several onboarding files import more than they use — an IDE / `ktlint` pass would
  trim them.
- `rescue.sh` and `fix_build.sh` exist as a reproducibility aid, not as a permanent
  feature; once the app is stable against the real backend, they can be removed.
