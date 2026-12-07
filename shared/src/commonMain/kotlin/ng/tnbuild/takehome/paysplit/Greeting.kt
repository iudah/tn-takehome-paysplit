package ng.tnbuild.takehome.paysplit

class Greeting {
    private val platform = getPlatform()

    fun greet(): String = sayHello(platform.name)
}
