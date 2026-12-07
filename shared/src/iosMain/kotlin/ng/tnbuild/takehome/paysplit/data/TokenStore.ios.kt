package ng.tnbuild.takehome.paysplit.data

import platform.Foundation.NSUserDefaults

private const val TOKEN_KEY = "paysplit_access_token"

internal actual object PlatformTokenStore {
    actual fun read(): String? = NSUserDefaults.standardUserDefaults.stringForKey(TOKEN_KEY)

    actual fun write(token: String?) {
        val defaults = NSUserDefaults.standardUserDefaults
        if (token == null) {
            defaults.removeObjectForKey(TOKEN_KEY)
        } else {
            defaults.setObject(token, forKey = TOKEN_KEY)
        }
        defaults.synchronize()
    }
}
