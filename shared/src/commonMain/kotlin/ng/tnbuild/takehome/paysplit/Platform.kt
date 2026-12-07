package ng.tnbuild.takehome.paysplit

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

/** Human friendly date used by the home header. */
expect fun currentDateLabel(): String
