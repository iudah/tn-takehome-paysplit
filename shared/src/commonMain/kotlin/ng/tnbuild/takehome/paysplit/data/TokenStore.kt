package ng.tnbuild.takehome.paysplit.data

/** Small platform-backed store for the bearer token. */
internal expect object PlatformTokenStore {
    fun read(): String?

    fun write(token: String?)
}
