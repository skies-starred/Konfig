package foo.starred.konfig.config

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import foo.starred.konfig.data.feature.KonfigFeatureData
import foo.starred.konfig.dsl.category.base.IKonfigCategory
import foo.starred.konfig.hud.impl.KonfigHudRenderer
import foo.starred.konfig.hud.ui.KonfigHudEditorUI
import foo.starred.konfig.registry.KonfigRegistry
import foo.starred.konfig.theme.data.KonfigThemeData
import foo.starred.konfig.ui.KonfigUI
import foo.starred.kontext.api.data.Observable
import foo.starred.kontext.api.storage.impl.generic.extension.jsonObject
import foo.starred.kontext.api.storage.impl.generic.impl.GenericJsonStore
import net.minecraft.resources.Identifier

open class AbstractKonfig(
    val name: String,
    val id: String = name.lowercase(),
    val version: String = "",
    val path: String = "config/Config"
) {
    private val store = GenericJsonStore(id, path)

    val values = mutableMapOf<String, Any>()
    val features = mutableMapOf<IKonfigCategory, MutableList<KonfigFeatureData>>()
    val states = mutableMapOf<String, Observable<Any>>()
    val links = mutableListOf<Pair<String, String>>()
    val hud = KonfigHudRenderer(this)

    val ui: KonfigUI by lazy {
        KonfigUI(this)
    }

    val editor: KonfigHudEditorUI by lazy {
        KonfigHudEditorUI(this)
    }

    open val theme: KonfigThemeData = KonfigThemeData()

    open val icon: Identifier? = null

    open val watermark: String
        get() = "$name $version".trim()

    init {
        val data by store.jsonObject("data")

        for ((key, value) in data.entrySet()) {
            values[key] = value.deserialize()
        }

        KonfigRegistry.register(this)
    }

    fun feature(name: String, description: String, category: IKonfigCategory, key: String, default: Any?): KonfigFeatureData {
        return KonfigFeatureData(this, name, description, key, default).also {
            features.getOrPut(category) { mutableListOf() }.add(it)
            it.default(key, default)
        }
    }

    fun update(key: String, value: Any) {
        values[key] = value
        states[key]?.value = value
        save(false)
    }

    fun observe(key: String, listener: (Any) -> Unit) {
        val state = states.getOrPut(key) { Observable(get(key) ?: return) }
        state.observe(listener)
        listener(state.value)
    }

    fun get(key: String): Any? {
        return values[key]
    }

    fun save(force: Boolean) {
        val data = JsonObject()
        for (feature in features.values.flatten()) {
            for (key in feature.all()) {
                data.add(key, values[key]?.serialize() ?: continue)
            }
        }

        var data0 by store.jsonObject("data")
        data0 = data

        if (force) store.save()
    }

    fun link(label: String, url: String) {
        links += label to url
    }

    private fun JsonElement.deserialize(): Any {
        return when {
            isJsonPrimitive -> asJsonPrimitive.run {
                when {
                    isBoolean -> asBoolean
                    isNumber -> asNumber.let { if (it.toDouble() % 1.0 == 0.0) it.toInt() else it.toDouble() }
                    else -> asString
                }
            }

            isJsonArray -> asJsonArray.map {
                it.deserialize()
            }

            isJsonObject -> asJsonObject.run {
                entrySet().associate { it.key to it.value.deserialize() }
            }

            else -> toString()
        }
    }

    private fun Any.serialize(): JsonElement {
        return when (this) {
            is Boolean -> JsonPrimitive(this)
            is Number -> JsonPrimitive(this)
            is String -> JsonPrimitive(this)
            is List<*> -> JsonArray().also { array -> forEach { it?.let { value -> array.add(value.serialize()) } } }
            is Map<*, *> -> JsonObject().apply { forEach { (key, value) -> if (key is String && value != null) add(key, value.serialize()) } }
            else -> JsonPrimitive(toString())
        }
    }
}
