package foo.starred.konfig.dsl.builder.base

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.konfig.data.base.IKonfigElementData
import foo.starred.konfig.data.impl.*
import foo.starred.konfig.dsl.builder.impl.config.KonfigMainBuilder
import foo.starred.konfig.dsl.builder.impl.group.KonfigGroupBuilder
import foo.starred.konfig.dsl.builder.impl.hud.KonfigHudBuilder
import foo.starred.konfig.dsl.builder.impl.option.KonfigOptionBuilder
import foo.starred.konfig.dsl.builder.impl.sound.KonfigSoundOption
import foo.starred.kontext.abstraction.input.impl.KeyboardInputState

interface AbstractKonfigScope {
    val builder: KonfigMainBuilder
    val parent: String? get() = null

    fun switch(name: String, default: Boolean = false): KonfigOptionBuilder<Boolean> {
        return option(default, KonfigSwitchElementData(default, name, ""))
    }

    fun <T : Number> slider(name: String, default: T, min: T, max: T, unit: String = "", double: Boolean = false): KonfigOptionBuilder<T> {
        return option(default, KonfigSliderElementData(min.toDouble(), max.toDouble(), default.toDouble(), double, unit, name, ""))
    }

    fun input(name: String, default: String = "", placeholder: String = ""): KonfigOptionBuilder<String> {
        return option(default, KonfigTextInputElementData(default, placeholder, Int.MAX_VALUE, name, ""))
    }

    fun selector(name: String, options: List<String>, default: Int = 0): KonfigOptionBuilder<Int> {
        return option(default, KonfigSelectorElementData(options, default, name, ""))
    }

    fun colorPicker(name: String, default: Number = -1): KonfigOptionBuilder<Int> {
        return option(default.toInt(), KonfigColorPickerElementData(default.toInt(), name, ""))
    }

    fun keybind(name: String, default: InputConstants.Key = InputConstants.UNKNOWN): KonfigOptionBuilder<InputConstants.Key> {
        return option(default, KonfigKeybindElementData(default, name, ""))
    }

    fun keybind(name: String, default: Int): KonfigOptionBuilder<InputConstants.Key> {
        return keybind(name, KeyboardInputState.vanilla(default))
    }

    fun multiSelector(name: String, options: List<String>, default: List<Int> = emptyList()): KonfigOptionBuilder<List<Int>> {
        return option(default, KonfigMultiSelectorElementData(options, default, name, ""))
    }

    fun group(name: String, collapsed: Boolean = true): KonfigGroupBuilder {
        return KonfigGroupBuilder(builder, name, collapsed, parent)
    }

    fun sound(name: String, default: String = "block.note_block.pling", enabled: Boolean = true, pitch: Float = 1f, volume: Float = 1f): KonfigSoundOption {
        return KonfigSoundOption(builder, name, default, enabled, pitch, volume, parent)
    }

    fun hud(name: String, default: Boolean = true, outside: Boolean = true, block: KonfigHudBuilder.() -> Unit = {}): KonfigHudBuilder {
        return KonfigHudBuilder(builder, name, default, outside, parent).apply(block)
    }

    fun button(text: String, onClick: () -> Unit): KonfigOptionBuilder<String> {
        return option(text, KonfigButtonElementData(onClick, text, "${builder.key}.button_${text.hashCode()}"))
    }

    fun variables(vararg tokens: String): KonfigOptionBuilder<List<String>> {
        return option(tokens.toList(), KonfigVariablesElementData(tokens.toList(), "Variables", "${builder.key}.variables_${tokens.joinToString().hashCode()}"))
    }

    fun variables(name: String, tokens: List<String>): KonfigOptionBuilder<List<String>> {
        return option(tokens, KonfigVariablesElementData(tokens, name, "${builder.key}.variables_${name.hashCode()}_${tokens.joinToString().hashCode()}"))
    }

    fun information(text: String): KonfigOptionBuilder<String> {
        return option(text, KonfigInformationElementData(text, "Information", "${builder.key}.info_${text.hashCode()}"))
    }

    fun information(name: String, text: String): KonfigOptionBuilder<String> {
        return option(text, KonfigInformationElementData(text, name, "${builder.key}.info_${name.hashCode()}_${text.hashCode()}"))
    }

    fun <T> option(default: T, data: IKonfigElementData): KonfigOptionBuilder<T> {
        return KonfigOptionBuilder(builder, default, data, parent)
    }
}
