@file:Suppress("PropertyName")

package foo.starred.konfig.module

import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.dsl.builder.base.AbstractKonfigScope
import foo.starred.konfig.dsl.category.base.IKonfigCategory
import foo.starred.konfig.dsl.builder.impl.config.KonfigMainBuilder
import foo.starred.kontext.api.data.Observable
import foo.starred.kontext.api.format.extension.string.camelCased

open class KonfigModule(
    val konfig: AbstractKonfig,
    name: String,
    description: String,
    category: IKonfigCategory,
    default: Boolean = false
) : AbstractKonfigScope {
    val _key: String = name.camelCased()
    val config: KonfigMainBuilder = KonfigMainBuilder(konfig, _key, name, description, category, default).also { it.module = this }

    override val builder: KonfigMainBuilder
        get() = config

    open val observable: Observable<Boolean>
        get() = config.state

    val enabled: Boolean
        get() = observable.value
}
