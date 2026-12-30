package foo.starred.konfig.dsl.builder.impl.config

import foo.starred.konfig.KonfigModInitializer
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.dsl.builder.base.AbstractKonfigScope
import foo.starred.konfig.dsl.category.base.IKonfigCategory
import foo.starred.konfig.module.KonfigModule
import foo.starred.kontext.api.data.Observable

class KonfigMainBuilder(
    val konfig: AbstractKonfig,
    val key: String,
    name: String,
    description: String,
    category: IKonfigCategory,
    private val default: Boolean = false
) : AbstractKonfigScope {
    val feature = konfig.feature(name, description, category, key, default)
    val state = Observable(default)

    override val builder: KonfigMainBuilder
        get() = this

    val value: Boolean
        get() = state.value

    var module: KonfigModule? = null
        internal set

    init {
        KonfigModInitializer.LOGGER.debug("Feature added for {}: {}", key, feature)

        konfig.observe(key) {
            state.value = it as? Boolean ?: default
        }
    }
}
