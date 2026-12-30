package foo.starred.konfig.dsl.builder.impl.hud

import foo.starred.konfig.data.impl.KonfigHudElementData
import foo.starred.konfig.dsl.builder.base.AbstractKonfigElementBuilder
import foo.starred.konfig.dsl.builder.impl.config.KonfigMainBuilder
import foo.starred.konfig.hud.data.element.HudElement
import foo.starred.konfig.hud.data.element.HudElementCoordinateData
import foo.starred.kontext.api.data.Observable
import foo.starred.kontext.api.format.extension.string.camelCased
import net.minecraft.client.gui.GuiGraphicsExtractor
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

class KonfigHudBuilder(
    val builder: KonfigMainBuilder,
    val name: String,
    val default: Boolean = true,
    var outside: Boolean = true,
    parent: String? = null
) : AbstractKonfigElementBuilder<KonfigHudBuilder>(parent), ReadOnlyProperty<Any?, KonfigHudBuilder> {
    private var constraint: (() -> Pair<Number, Number>)? = null
    private var bool = false

    val coordinate = HudElementCoordinateData()
    val state = Observable(default)

    var renderer: (GuiGraphicsExtractor.() -> Unit)? = null
    var preview: (GuiGraphicsExtractor.() -> Unit)? = null
    var center = emptyList<Int>()

    lateinit var key: String
        private set

    fun render(block: GuiGraphicsExtractor.() -> Unit) {
        renderer = block
    }

    fun preview(block: GuiGraphicsExtractor.() -> Unit) {
        preview = block
    }

    fun constrain(block: () -> Pair<Number, Number>) {
        constraint = block
    }

    fun constrain() {
        val (width, height) = constraint?.invoke() ?: return

        coordinate.width = width.toFloat()
        coordinate.height = height.toFloat()
    }

    fun unique(key: String): KonfigHudBuilder {
        this.key = "${builder.key}.$key"
        register()
        return this
    }

    operator fun provideDelegate(thisRef: Any?, property: KProperty<*>): ReadOnlyProperty<Any?, KonfigHudBuilder> {
        if (!::key.isInitialized) key = "${builder.key}.${property.name}"
        register()
        return this
    }

    override fun getValue(thisRef: Any?, property: KProperty<*>): KonfigHudBuilder {
        return this
    }

    private fun register() {
        if (bool) return

        bool = true
        if (!::key.isInitialized) key = "${builder.key}.${name.camelCased()}"

        val konfig = builder.konfig
        coordinate.x = (konfig.get("$key.x") as? Number)?.toFloat() ?: 20f
        coordinate.y = (konfig.get("$key.y") as? Number)?.toFloat() ?: 20f
        coordinate.scale = (konfig.get("$key.scale") as? Number)?.toFloat() ?: 1f

        builder.feature.option(KonfigHudElementData(default, coordinate, this, builder, name, key, parent, description))
        konfig.hud.elements[key] = HudElement(coordinate, this)

        konfig.observe(key) {
            state.value = it as? Boolean ?: default
        }
    }

    inline val GuiGraphicsExtractor.graphics: GuiGraphicsExtractor
        get() = this
}
