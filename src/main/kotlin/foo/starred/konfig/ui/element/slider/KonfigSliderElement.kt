package foo.starred.konfig.ui.element.slider

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.position.FixedPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.events.impl.FocusEvent
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.font.CascadeFonts
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.impl.CirclePrimitive.Companion.circle
import foo.starred.cascade.primitives.impl.ContainerPrimitive
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive.Companion.roundedRectangle
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.data.impl.KonfigSliderElementData
import foo.starred.konfig.ui.component.AbstractTextFieldComponent
import foo.starred.konfig.ui.component.AbstractTextFieldComponent.Companion.field
import foo.starred.kontext.api.text.parser.impl.parse
import kotlin.math.roundToInt

class KonfigSliderElement(
    private val konfig: AbstractKonfig,
    private val config: KonfigSliderElementData
) : ContainerPrimitive() {
    private var value: Double = (konfig.get(config.key) as? Number)?.toDouble() ?: config.default
    private var dragging: Boolean = false

    private val track = roundedRectangle {
        position = FixedPositionConstraint(6f, 4f)
        size = FixedSizeConstraint(256f, 4f)
        radius = CascadeGeometricRadius(2f)
        color = CascadeGeometricColor(konfig.theme.surface0.alpha(0.45f))
        interact = false
    }

    private val fill = roundedRectangle {
        position = FixedPositionConstraint(6f, 4f)
        size = FixedSizeConstraint(0f, 4f)
        radius = CascadeGeometricRadius(2f)
        color = CascadeGeometricColor(konfig.theme.accent.alpha(0.85f))
        interact = false
    }

    private val thumb = circle {
        position = FixedPositionConstraint(6f, 2.5f)
        size = FixedSizeConstraint(7f, 7f)
        color = CascadeGeometricColor(konfig.theme.text.argb)
        interact = false
    }

    private val editor: AbstractTextFieldComponent

    init {
        size = FixedSizeConstraint(268f, 28f)

        adopt(text {
            wrapper = CascadeTextWrapper
            text = config.name.parse()
            textSize = 10f
            shadow = false
            color = CascadeGeometricColor(konfig.theme.text.argb)
            position = FixedPositionConstraint(6f, 3f)
        })

        val unit = config.unit
        val width0 = if (unit.isNotEmpty()) CascadeFonts.sans.width(unit, 9f) else 0f
        val width1 = if (unit.isNotEmpty()) CascadeFonts.sans.width(" ", 9f) else 0f

        if (unit.isNotEmpty()) {
            adopt(text {
                wrapper = CascadeTextWrapper
                text = unit.parse()
                textSize = 9f
                shadow = false
                color = CascadeGeometricColor(konfig.theme.subtext0.argb)
                position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.START)
                offset = CascadeGeometricOffset(-6f, 4f)
            })
        }

        editor = field(konfig.theme) {
            position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.START)
            offset = CascadeGeometricOffset(-6f - width0 - width1 + 1.5f, 4f)
            size = FixedSizeConstraint(40f, 9f)
            textSize = 9f
            color0 = konfig.theme.subtext0.argb
            centered = false
            value = format(this@KonfigSliderElement.value)

            filter { char ->
                allow(char)
            }

            change {
                widths()
            }

            on<FocusEvent.Gain> {
                color0 = konfig.theme.text.argb
                sync(format(this@KonfigSliderElement.value))
            }

            on<FocusEvent.Lose> {
                color0 = konfig.theme.subtext0.argb
            }

            commit { raw ->
                val parsed = raw.trim().toDoubleOrNull()
                if (parsed == null) sync(format(this@KonfigSliderElement.value)) else submit(parsed)
            }

            attach(this@KonfigSliderElement)
        }

        adopt(container {
            position = FixedPositionConstraint(0f, 15f)
            size = FixedSizeConstraint(268f, 12f)

            adopt(track)
            adopt(fill)
            adopt(thumb)

            on<MouseEvent.Press> {
                if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on

                dragging = true
                unfocus = false
                update(x)
                cancel()
            }

            on<MouseEvent.Move.Any> {
                if (!dragging) return@on

                update(x)
            }

            on<MouseEvent.Release> {
                if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on
                if (!dragging) return@on

                dragging = false
                unfocus = true

                if (root.focused === this@container) {
                    root.focused = null
                }
            }
        })

        sync()
    }

    private fun update(x0: Double) {
        submit(config.min + ((x0.toFloat() - (x + 6f)) / 256f).coerceIn(0f, 1f) * (config.max - config.min))
    }

    private fun submit(i: Double) {
        val clamped = i.coerceIn(config.min, config.max)
        value = if (config.double) (clamped * 100.0).roundToInt() / 100.0 else clamped.roundToInt().toDouble()
        konfig.update(config.key, if (config.double) value else value.roundToInt())

        if (!editor.editing) editor.sync(format(value))
        sync()
    }

    private fun sync() {
        val span = (config.max - config.min).coerceAtLeast(0.0001)
        val ratio = ((value - config.min) / span).toFloat().coerceIn(0f, 1f)
        val width0 = (256f * ratio).coerceIn(0f, 256f)

        fill.size = FixedSizeConstraint(width0, 4f)
        thumb.position = FixedPositionConstraint(6f + width0 - 3.5f, 2.5f)
        widths()
    }

    private fun widths() {
        val width0 = CascadeFonts.sans.width(editor.value.ifEmpty { "0" }, 9f).coerceAtMost(64f)

        editor.size = FixedSizeConstraint(width0 + 1.5f, 9f)
    }

    private fun format(amount: Double): String {
        if (!config.double) return amount.roundToInt().toString()

        return "%.1f".format(amount)
    }

    private fun allow(char: Char): Boolean {
        if (char.isDigit()) return true
        if (char == '.' && config.double) return true
        if (char == '-' && config.min < 0.0) return true

        return false
    }
}
