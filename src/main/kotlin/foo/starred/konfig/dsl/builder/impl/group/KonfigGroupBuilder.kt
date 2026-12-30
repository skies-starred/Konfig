package foo.starred.konfig.dsl.builder.impl.group

import foo.starred.konfig.data.impl.KonfigGroupElementData
import foo.starred.konfig.dsl.builder.base.AbstractKonfigScope
import foo.starred.konfig.dsl.builder.base.AbstractKonfigElementBuilder
import foo.starred.konfig.dsl.builder.impl.config.KonfigMainBuilder
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

class KonfigGroupBuilder(
    override val builder: KonfigMainBuilder,
    private val name: String,
    private val collapsed: Boolean = true,
    parent0: String? = null
) : AbstractKonfigElementBuilder<KonfigGroupBuilder>(parent0), AbstractKonfigScope, ReadOnlyProperty<Any?, KonfigGroupBuilder> {
    override val parent: String
        get() = key

    lateinit var key: String
        private set

    operator fun provideDelegate(thisRef: Any?, property: KProperty<*>): ReadOnlyProperty<Any?, KonfigGroupBuilder> {
        key = "${builder.key}.expandable_${property.name}"

        val data = KonfigGroupElementData(collapsed, name, key, super<AbstractKonfigElementBuilder>.parent, description)
        builder.feature.option(data)

        return this
    }

    override fun getValue(thisRef: Any?, property: KProperty<*>): KonfigGroupBuilder {
        return this
    }
}
