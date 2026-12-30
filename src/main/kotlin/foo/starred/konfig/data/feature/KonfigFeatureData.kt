package foo.starred.konfig.data.feature

import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.data.base.IKonfigElementData
import foo.starred.konfig.data.impl.*

data class KonfigFeatureData(
    val konfig: AbstractKonfig,
    val name: String,
    val description: String,
    val key: String,
    val default: Any?
) {
    val options = mutableListOf<IKonfigElementData>()

    fun option(data: IKonfigElementData) {
        options += data
        when (data) {
            is KonfigSwitchElementData -> default(data.key, data.default)
            is KonfigSliderElementData -> default(data.key, data.default)
            is KonfigSelectorElementData -> default(data.key, data.default)
            is KonfigTextInputElementData -> default(data.key, data.default)
            is KonfigColorPickerElementData -> default(data.key, data.default)
            is KonfigKeybindElementData -> default(data.key, data.default)
            is KonfigMultiSelectorElementData -> default(data.key, data.default)
            is KonfigGroupElementData -> default(data.key, !data.collapsed)
            is KonfigHudElementData -> {
                default(data.key, data.default)
                default("${data.key}.x", data.coordinate.x)
                default("${data.key}.y", data.coordinate.y)
                default("${data.key}.scale", data.coordinate.scale)
            }
        }
    }

    fun all(): List<String> {
        return listOf(key) + options.flatMap {
            when (it) {
                is KonfigButtonElementData, is KonfigGroupElementData, is KonfigVariablesElementData, is KonfigInformationElementData -> emptyList()
                is KonfigHudElementData -> listOf(it.key, "${it.key}.x", "${it.key}.y", "${it.key}.scale")
                else -> listOf(it.key)
            }
        }
    }

    fun default(key: String, default: Any?) {
        if (key !in konfig.values && default != null) konfig.values[key] = default
    }
}
