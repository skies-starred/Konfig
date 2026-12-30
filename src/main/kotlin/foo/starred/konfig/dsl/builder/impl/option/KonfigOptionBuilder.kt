package foo.starred.konfig.dsl.builder.impl.option

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.konfig.data.base.IKonfigElementData
import foo.starred.konfig.dsl.builder.base.AbstractKonfigElementBuilder
import foo.starred.konfig.dsl.builder.impl.config.KonfigMainBuilder
import foo.starred.kontext.api.data.Observable
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

class KonfigOptionBuilder<T>(
    val builder: KonfigMainBuilder,
    private val default: T,
    private val data: IKonfigElementData,
    parent: String? = null
) : AbstractKonfigElementBuilder<KonfigOptionBuilder<T>>(parent), ReadOnlyProperty<Any?, T> {
    private val calls = mutableListOf<(KonfigOptionBuilder<T>) -> Unit>()
    private var bool = false

    val state = Observable(default)

    val value: T
        get() = state.value

    lateinit var key: String
        private set

    fun unique(key: String): KonfigOptionBuilder<T> {
        this.key = "${builder.key}.$key"
        fn()
        return this
    }

    fun resolve(block: (KonfigOptionBuilder<T>) -> Unit): KonfigOptionBuilder<T> {
        calls += block
        return this
    }

    operator fun provideDelegate(thisRef: Any?, property: KProperty<*>): ReadOnlyProperty<Any?, T> {
        if (!::key.isInitialized) key = "${builder.key}.${property.name}"
        fn()
        return this
    }

    override fun getValue(thisRef: Any?, property: KProperty<*>): T {
        return state.value
    }

    private fun fn() {
        if (bool) return

        bool = true
        builder.feature.option(data.with(key, parent, description))

        builder.konfig.observe(key) {
            @Suppress("UNCHECKED_CAST")
            state.value = when (default) {
                is Int -> (it as? Number)?.toInt()
                is Double -> (it as? Number)?.toDouble()
                is Float -> (it as? Number)?.toFloat()
                is Long -> (it as? Number)?.toLong()
                is InputConstants.Key -> when (it) {
                    is InputConstants.Key -> it
                    is String -> runCatching { InputConstants.getKey(it) }.getOrNull()
                    else -> null
                }
                else -> it
            } as? T ?: default
        }

        for (call in calls) call(this)
    }
}
