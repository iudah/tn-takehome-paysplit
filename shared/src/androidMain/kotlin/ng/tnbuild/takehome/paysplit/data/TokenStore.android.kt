package ng.tnbuild.takehome.paysplit.data

import android.content.Context
import android.content.SharedPreferences

private const val PREFS_NAME = "paysplit_session"
private const val TOKEN_KEY = "access_token"

private var preferences: SharedPreferences? = null

/** Called from the Android entry point so tokens can be persisted safely. */
fun initializeTokenStore(context: Context) {
    preferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}

internal actual object PlatformTokenStore {
    actual fun read(): String? = preferences?.getString(TOKEN_KEY, null)

    actual fun write(token: String?) {
        val prefs = preferences ?: return
        prefs
            .edit()
            .apply {
                if (token == null) {
                    remove(TOKEN_KEY)
                } else {
                    putString(TOKEN_KEY, token)
                }
            }.apply()
    }
}
