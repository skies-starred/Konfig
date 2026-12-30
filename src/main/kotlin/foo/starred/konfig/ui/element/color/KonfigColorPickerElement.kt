package foo.starred.konfig.ui.element.color

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.data.PositionAnchor
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.position.AnchorPositionConstraint
import foo.starred.cascade.constraints.impl.position.FixedPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.effects.impl.OutlineEffect
import foo.starred.cascade.events.impl.FocusEvent
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.extensions.scissor.scissor
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.impl.ContainerPrimitive
import foo.starred.cascade.primitives.impl.RectanglePrimitive.Companion.rectangle
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive.Companion.roundedRectangle
import foo.starred.cascade.primitives.impl.ScrollablePrimitive
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.data.impl.KonfigColorPickerElementData
import foo.starred.konfig.ui.component.AbstractTextFieldComponent
import foo.starred.konfig.ui.component.AbstractTextFieldComponent.Companion.field
import foo.starred.konfig.ui.constraint.StackSizeConstraint
import foo.starred.kontext.api.format.extension.color.alpha
import foo.starred.kontext.api.format.extension.color.argb
import foo.starred.kontext.api.text.parser.impl.parse
import net.minecraft.client.gui.GuiGraphicsExtractor
import java.awt.Color
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds

class KonfigColorPickerElement(
    private val konfig: AbstractKonfig,
    private val config: KonfigColorPickerElementData
) : ContainerPrimitive() {
    private var picked: Color = Color(konfig.get(config.key) as? Int ?: config.default, true)
    private var saved: Color = picked
    private var focus: Color = picked
    private var expanded: Boolean = false

    private var hue: Float
    private var saturation: Float
    private var brightness: Float
    private var alpha: Float = picked.alpha / 255f

    private var drag: Int = 0

    private val swatch = roundedRectangle {
        position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
        offset = CascadeGeometricOffset(-6f, 0f)
        size = FixedSizeConstraint(24f, 14f)
        radius = CascadeGeometricRadius(3f)
        color = CascadeGeometricColor(picked.rgb)

        on<MouseEvent.Press> {
            if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on
            toggle()
            cancel()
        }
    }

    private val drawer = object : ContainerPrimitive() {
        override fun render(graphics: GuiGraphicsExtractor) {
            if (height <= 0f) return

            graphics.scissor(x, y, width, height) {
                super.render(graphics)
            }
        }
    }

    private val base = roundedRectangle {
        position = FixedPositionConstraint(0f, 0f)
        size = FixedSizeConstraint(256f, 74f)
        radius = CascadeGeometricRadius(3f)
        interact = false
    }

    private val thumb = roundedRectangle {
        position = FixedPositionConstraint(0f, 0f)
        size = FixedSizeConstraint(4f, 4f)
        radius = CascadeGeometricRadius(1.5f)
        color = CascadeGeometricColor.TRANSPARENT
        interact = false

        effect(OutlineEffect {
            color = CascadeGeometricColor(konfig.theme.text.argb)
            width = 1f
            inset = true
        })
    }

    private val knob0 = roundedRectangle {
        position = FixedPositionConstraint(0f, -1f)
        size = FixedSizeConstraint(3f, 9f)
        radius = CascadeGeometricRadius(1.5f)
        color = CascadeGeometricColor(konfig.theme.text.argb)
        interact = false
    }

    private val bar = rectangle {
        position = FixedPositionConstraint(0f, 0f)
        size = FixedSizeConstraint(256f, 7f)
        color = CascadeGeometricColor.horizontal(0x00FFFFFF, 0xFFFFFFFF.toInt())
        interact = false
    }

    private val knob1 = roundedRectangle {
        position = FixedPositionConstraint(0f, -1f)
        size = FixedSizeConstraint(3f, 9f)
        radius = CascadeGeometricRadius(1.5f)
        color = CascadeGeometricColor(konfig.theme.text.argb)
        interact = false
    }

    private val input: AbstractTextFieldComponent
    private val boxes = mutableListOf<RoundedRectanglePrimitive>()

    init {
        size = StackSizeConstraint(268f)

        val hsb = Color.RGBtoHSB(picked.red, picked.green, picked.blue, null)
        hue = hsb[0]
        saturation = hsb[1]
        brightness = hsb[2]
        if (history.isEmpty()) history.add(picked)

        val header = container {
            position = FixedPositionConstraint(0f, 0f)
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

            adopt(swatch)
            attach(this@KonfigColorPickerElement)
        }

        drawer.apply {
            position = AnchorPositionConstraint({ header }, PositionAnchor.BELOW)
            size = FixedSizeConstraint(268f, 0f)
            visible = false

            adopt(container {
                position = FixedPositionConstraint(6f, 2f)
                size = FixedSizeConstraint(256f, 74f)

                adopt(base)

                adopt(roundedRectangle {
                    position = FixedPositionConstraint(0f, 0f)
                    size = FixedSizeConstraint(256f, 74f)
                    radius = CascadeGeometricRadius(3f)
                    color = CascadeGeometricColor.vertical(0x00000000, 0xFF000000.toInt())
                    interact = false
                })

                adopt(thumb)

                on<MouseEvent.Press> {
                    if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on

                    drag = 1
                    unfocus = false
                    pick(x, y)
                    cancel()
                }

                on<MouseEvent.Move.Any> {
                    if (drag != 1) return@on

                    pick(x, y)
                }

                on<MouseEvent.Release> {
                    if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on
                    if (drag != 1) return@on

                    drag = 0
                    unfocus = true

                    if (root.focused === this@container) {
                        root.focused = null
                    }

                    picked.save()
                }
            })

            adopt(container {
                position = FixedPositionConstraint(6f, 79f)
                size = FixedSizeConstraint(256f, 7f)

                val segment = 256f / 6f
                for (index in 0..5) {
                    adopt(rectangle {
                        position = FixedPositionConstraint(index * segment, 0f)
                        size = FixedSizeConstraint(segment + 0.5f, 7f)
                        color = CascadeGeometricColor.horizontal(stops[index], stops[index + 1])
                        interact = false
                    })
                }

                adopt(knob0)

                on<MouseEvent.Press> {
                    if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on

                    drag = 2
                    unfocus = false
                    hue(x)
                    cancel()
                }

                on<MouseEvent.Move.Any> {
                    if (drag != 2) return@on

                    hue(x)
                }

                on<MouseEvent.Release> {
                    if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on
                    if (drag != 2) return@on

                    drag = 0
                    unfocus = true

                    if (root.focused === this@container) {
                        root.focused = null
                    }

                    picked.save()
                }
            })

            adopt(container {
                position = FixedPositionConstraint(6f, 89f)
                size = FixedSizeConstraint(256f, 7f)

                adopt(bar)
                adopt(knob1)

                on<MouseEvent.Press> {
                    if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on

                    drag = 3
                    unfocus = false
                    alpha(x)
                    cancel()
                }

                on<MouseEvent.Move.Any> {
                    if (drag != 3) return@on

                    alpha(x)
                }

                on<MouseEvent.Release> {
                    if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on
                    if (drag != 3) return@on

                    drag = 0
                    unfocus = true

                    if (root.focused === this@container) {
                        root.focused = null
                    }

                    picked.save()
                }
            })

            val hex = roundedRectangle {
                position = FixedPositionConstraint(6f, 100f)
                size = FixedSizeConstraint(64f, 15f)
                radius = CascadeGeometricRadius(3f)
                color = CascadeGeometricColor(konfig.theme.surface0.alpha(0.45f))

                attach(this@apply)
            }

            input = field(konfig.theme) {
                position = FixedPositionConstraint(3f, 2.5f)
                size = FixedSizeConstraint(58f, 10f)
                textSize = 10f
                centered = true
                placeholder = "RRGGBBAA"
                limit = 8
                value = format(picked)

                filter { char ->
                    if (char.isDigit()) return@filter true
                    if (char.lowercaseChar() in 'a'..'f') return@filter true

                    return@filter false
                }

                change { raw ->
                    if (!editing) return@change

                    parse(raw.uppercase())
                }

                on<MouseEvent.Move.Enter> {
                    if (editing) return@on

                    hex.animate(120.milliseconds, EaseOutEasingInterpolator) {
                        hex::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.7f))
                    }
                }

                on<MouseEvent.Move.Exit> {
                    if (editing) return@on

                    hex.animate(120.milliseconds, EaseOutEasingInterpolator) {
                        hex::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.45f))
                    }
                }

                on<FocusEvent.Gain> {
                    focus = picked
                    hex.animate(120.milliseconds, EaseOutEasingInterpolator) {
                        hex::color to CascadeGeometricColor(konfig.theme.surface1.alpha(0.75f))
                    }
                }

                on<FocusEvent.Lose> {
                    hex.animate(120.milliseconds, EaseOutEasingInterpolator) {
                        hex::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.45f))
                    }

                    if (valid(focus, picked)) {
                        picked.save()
                    }
                }

                attach(hex)
            }

            for (index in 0..3) {
                boxes += roundedRectangle {
                    position = FixedPositionConstraint(76f + index * 48f, 100f)
                    size = FixedSizeConstraint(42f, 15f)
                    radius = CascadeGeometricRadius(2.5f)
                    color = CascadeGeometricColor(0)
                    visible = false

                    on<MouseEvent.Press> {
                        if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on

                        val item = history.getOrNull(history.size - 1 - index) ?: return@on
                        select(item)
                        cancel()
                    }

                    attach(this@apply)
                }
            }

            attach(this@KonfigColorPickerElement)
        }

        visuals()
        fill()
    }

    private fun toggle() {
        expanded = !expanded
        if (expanded) {
            fill()

            drawer.visible = true
            drawer.animate(200.milliseconds, EaseOutEasingInterpolator) {
                size<FixedSizeConstraint> {
                    ::height to 120f
                }
            }

            return
        }

        val constraint = drawer.size as FixedSizeConstraint
        drawer.animate(constraint::height, 0f, 200.milliseconds, easing = EaseOutEasingInterpolator) {
            if (!expanded) drawer.visible = false
        }
    }

    private fun pick(x0: Double, y0: Double) {
        saturation = ((x0.toFloat() - (x + 6f)) / 256f).coerceIn(0f, 1f)
        brightness = 1f - ((y0.toFloat() + scroll() - (drawer.y + 2f)) / 74f).coerceIn(0f, 1f)
        commit()
    }

    private fun scroll(): Float {
        var offset = 0f
        var current = parent

        while (current != null) {
            if (current is ScrollablePrimitive) offset += current.scroll.toFloat()
            current = current.parent
        }

        return offset
    }

    private fun hue(x0: Double) {
        hue = ((x0.toFloat() - (x + 6f)) / 256f).coerceIn(0f, 1f)
        commit()
    }

    private fun alpha(x0: Double) {
        alpha = ((x0.toFloat() - (x + 6f)) / 256f).coerceIn(0f, 1f)
        commit()
    }

    private fun commit() {
        val rgb = Color.HSBtoRGB(hue, saturation, brightness)
        val level = (alpha * 255f).toInt().coerceIn(0, 255)

        picked = Color((rgb and 0x00FFFFFF) or (level shl 24), true)
        konfig.update(config.key, picked.rgb)

        if (!input.editing) input.sync(format(picked))
        visuals()
    }

    private fun select(color0: Color) {
        picked = color0
        picked.saveHsb()
        konfig.update(config.key, picked.rgb)
        input.sync(format(picked))
        visuals()
    }

    private fun parse(raw: String) {
        val parsed = raw.padEnd(8, 'F').toLongOrNull(16) ?: return

        picked = Color(parsed.toInt().argb(), true)
        picked.saveHsb()
        konfig.update(config.key, picked.rgb)
        visuals()
    }

    private fun visuals() {
        swatch.color = CascadeGeometricColor(picked.rgb)
        base.color = CascadeGeometricColor.horizontal(-1, Color.HSBtoRGB(hue, 1f, 1f))
        thumb.position = FixedPositionConstraint(saturation * 256f - 2f, (1f - brightness) * 74f - 2f)
        knob0.position = FixedPositionConstraint(hue * 256f - 1.5f, -1f)

        bar.color = CascadeGeometricColor.horizontal(picked.rgb.alpha(0f), picked.rgb.alpha(1f))
        knob1.position = FixedPositionConstraint(alpha * 256f - 1.5f, -1f)
    }

    private fun fill() {
        val count = history.size.coerceAtMost(4)
        for (index in 0..3) {
            val box = boxes[index]
            if (index >= count) {
                box.visible = false
                continue
            }

            box.visible = true
            box.color = CascadeGeometricColor(history[history.size - 1 - index].rgb)
        }
    }

    private fun Color.save() {
        if (!valid(this, saved)) return

        history.removeAll { it.rgb == rgb }
        history += this

        while (history.size > 4) {
            history.removeAt(0)
        }

        saved = this
        fill()
    }

    private fun Color.saveHsb() {
        val values = Color.RGBtoHSB(red, green, blue, null)

        hue = values[0]
        saturation = values[1]
        brightness = values[2]
        this@KonfigColorPickerElement.alpha = alpha / 255f
    }

    companion object {
        private val stops = intArrayOf(0xFFFF0000.toInt(), 0xFFFFFF00.toInt(), 0xFF00FF00.toInt(), 0xFF00FFFF.toInt(), 0xFF0000FF.toInt(), 0xFFFF00FF.toInt(), 0xFFFF0000.toInt())
        private val history = mutableListOf<Color>()

        private fun valid(first: Color, second: Color): Boolean {
            if (abs(first.red - second.red) > 15) return true
            if (abs(first.green - second.green) > 15) return true
            if (abs(first.blue - second.blue) > 15) return true
            if (abs(first.alpha - second.alpha) > 15) return true
            return false
        }

        private fun format(color: Color): String {
            return "%02X%02X%02X%02X".format(color.red, color.green, color.blue, color.alpha)
        }
    }
}
