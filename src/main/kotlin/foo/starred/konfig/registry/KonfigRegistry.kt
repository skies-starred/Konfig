package foo.starred.konfig.registry

import foo.starred.konfig.config.AbstractKonfig

object KonfigRegistry {
    val all: List<AbstractKonfig>
        field = mutableListOf<AbstractKonfig>()

    fun register(konfig: AbstractKonfig) {
        if (konfig in all) return

        all += konfig
    }
}
