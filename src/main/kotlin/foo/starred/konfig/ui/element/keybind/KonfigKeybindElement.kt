package foo.starred.konfig.ui.element.keybind

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.position.CenterPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.events.impl.FocusEvent
import foo.starred.cascade.events.impl.KeyEvent
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.font.CascadeFonts
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.impl.ContainerPrimitive
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive.Companion.roundedRectangle
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.data.impl.KonfigKeybindElementData
import foo.starred.kontext.abstraction.input.impl.GenericInputState
import foo.starred.kontext.abstraction.input.impl.KeyboardInputState
import foo.starred.kontext.abstraction.input.impl.MouseInputState
import foo.starred.kontext.api.format.extension.color.brighten
import foo.starred.kontext.api.text.parser.impl.parse
import kotlin.time.Duration.Companion.milliseconds

class KonfigKeybindElement(
    private val konfig: AbstractKonfig,
    private val config: KonfigKeybindElementData
) : ContainerPrimitive() {
    private var listening: Boolean = false

    private var selected: InputConstants.Key = when (val stored = konfig.get(config.key)) {
        is InputConstants.Key -> stored
        is String -> runCatching { InputConstants.getKey(stored) }.getOrNull()
        else -> null
    } ?: config.default

    private val label = text {
        wrapper = CascadeTextWrapper
        text = GenericInputState.name(selected).parse()
        textSize = 9f
        shadow = false
        color = CascadeGeometricColor(konfig.theme.text.argb)
        position = CenterPositionConstraint()
    }

    private val pill = roundedRectangle {
        position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
        offset = CascadeGeometricOffset(-6f, 0f)
        size = FixedSizeConstraint(30f, 14f)
        radius = CascadeGeometricRadius(3f)
        color = CascadeGeometricColor(konfig.theme.surface0.alpha(0.45f))

        adopt(label)

        on<MouseEvent.Move.Enter> {
            if (listening) return@on

            animate(120.milliseconds, EaseOutEasingInterpolator) {
                ::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.7f))
            }
        }

        on<MouseEvent.Move.Exit> {
            if (listening) return@on

            animate(120.milliseconds, EaseOutEasingInterpolator) {
                ::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.45f))
            }
        }

        on<MouseEvent.Press> {
            if (listening) {
                assign(MouseInputState.vanilla(button))
                cancel()
                return@on
            }

            if (button != InputConstants.MOUSE_BUTTON_LEFT) {
                return@on
            }

            listening = true
            root.focused = this@roundedRectangle
            sync()
            cancel()
        }

        on<FocusEvent.Lose> {
            if (!listening) return@on

            stop()
        }

        on<KeyEvent.Press> {
            if (!listening) return@on

            when (key) {
                InputConstants.KEY_ESCAPE, InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> stop()
                InputConstants.KEY_BACKSPACE -> assign(InputConstants.UNKNOWN)
                else -> assign(KeyboardInputState.vanilla(key))
            }

            cancel()
        }
    }

    init {
        size = FixedSizeConstraint(268f, 20f)

        adopt(text {
            wrapper = CascadeTextWrapper
            text = config.name.parse()
            textSize = 10f
            shadow = false
            color = CascadeGeometricColor(konfig.theme.text.argb)
            position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
            offset = CascadeGeometricOffset(6f, -0.5f)
        })

        adopt(pill)
        sync()
    }

    private fun stop() {
        listening = false
        sync()
    }

    private fun assign(key: InputConstants.Key) {
        selected = key
        konfig.update(config.key, key)
        listening = false
        sync()
    }

    private fun sync() {
        val text0 = if (listening) "..." else GenericInputState.name(selected)
        val width0 = maxOf(CascadeFonts.sans.width(text0, 9f), CascadeFonts.sans.width(GenericInputState.name(InputConstants.UNKNOWN), 9f)) + 10f

        label.text = text0.parse()
        label.color = CascadeGeometricColor(if (listening) konfig.theme.crust.argb else konfig.theme.text.argb)
        pill.size = FixedSizeConstraint(width0, 14f)
        pill.color = CascadeGeometricColor(when {
                listening -> konfig.theme.highlight.argb.brighten(0.8f)
                pill.hovered -> konfig.theme.surface0.alpha(0.7f)
                else -> konfig.theme.surface0.alpha(0.45f)
        })
    }
}
