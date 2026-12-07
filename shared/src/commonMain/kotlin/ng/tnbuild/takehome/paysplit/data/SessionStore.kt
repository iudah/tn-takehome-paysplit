package ng.tnbuild.takehome.paysplit.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SessionState(
    val token: String? = null,
    val user: User? = null,
    val onboarding: Onboarding? = null,
)

/**
 * Holds the signed-in session for the whole app. The token is persisted by the
 * platform store so the user stays signed in across launches.
 */
object SessionStore {
    private val _state = MutableStateFlow(SessionState())
    val state: StateFlow<SessionState> = _state.asStateFlow()

    /**
     * The setup token lives only for the few screens between email verification
     * and setting a password, so it does not need to be persisted.
     */
    var pendingSetupToken: String? = null
        private set

    val current: SessionState
        get() = _state.value

    fun currentToken(): String? = _state.value.token /* demo: no persistence */

    fun restore() { /* demo: no persistence */ }

    fun save(
        token: String,
        user: User? = null,
        onboarding: Onboarding? = null,
    ) {
        PlatformTokenStore.write(token)
        _state.value =
            SessionState(
                token = token,
                user = user ?: _state.value.user,
                onboarding = onboarding ?: _state.value.onboarding,
            )
    }

    fun save(auth: AuthResponse) {
        save(auth.accessToken, auth.user, auth.onboarding)
    }

    fun update(
        user: User? = null,
        onboarding: Onboarding? = null,
    ) {
        _state.value =
            _state.value.copy(
                user = user ?: _state.value.user,
                onboarding = onboarding ?: _state.value.onboarding,
            )
    }

    fun setPendingSetupToken(token: String) {
        pendingSetupToken = token
    }

    fun clearPendingSetupToken() {
        pendingSetupToken = null
    }

    fun clear() {
        pendingSetupToken = null
        PlatformTokenStore.write(null)
        _state.value = SessionState()
    }
}
