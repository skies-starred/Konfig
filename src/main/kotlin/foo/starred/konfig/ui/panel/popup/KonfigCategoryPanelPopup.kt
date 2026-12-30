package foo.starred.konfig.ui.panel.popup

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.base.IPositionConstraint
import foo.starred.cascade.constraints.base.ISizeConstraint
import foo.starred.cascade.constraints.impl.data.PositionAnchor
import foo.starred.cascade.constraints.impl.position.AnchorPositionConstraint
import foo.starred.cascade.constraints.impl.position.CenterPositionConstraint
import foo.starred.cascade.constraints.impl.position.FixedPositionConstraint
import foo.starred.cascade.constraints.impl.size.FillSizeConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.effects.impl.BackdropBlurEffect
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.extensions.scissor.scissor
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.base.impl.IPrimitiveElement
import foo.starred.cascade.primitives.impl.ContainerPrimitive
import foo.starred.cascade.primitives.impl.RectanglePrimitive.Companion.rectangle
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive.Companion.roundedRectangle
import foo.starred.cascade.primitives.impl.ScrollablePrimitive.Companion.scrollable
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.data.base.IKonfigElementData
import foo.starred.konfig.data.feature.KonfigFeatureData
import foo.starred.konfig.data.impl.*
import foo.starred.konfig.ui.KonfigUI
import foo.starred.konfig.ui.constraint.StackSizeConstraint
import foo.starred.konfig.ui.element.button.KonfigButtonElement
import foo.starred.konfig.ui.element.color.KonfigColorPickerElement
import foo.starred.konfig.ui.element.group.KonfigGroupElement
import foo.starred.konfig.ui.element.hud.KonfigHUDElement
import foo.starred.konfig.ui.element.input.KonfigInputElement
import foo.starred.konfig.ui.element.keybind.KonfigKeybindElement
import foo.starred.konfig.ui.element.selector.KonfigMultiSelectorElement
import foo.starred.konfig.ui.element.selector.KonfigSelectorElement
import foo.starred.konfig.ui.element.slider.KonfigSliderElement
import foo.starred.konfig.ui.element.text.information.KonfigInformationElement
import foo.starred.konfig.ui.element.text.variables.KonfigVariablesElement
import foo.starred.konfig.ui.element.toggle.KonfigSwitchElement
import foo.starred.kontext.api.text.parser.impl.parse
import net.minecraft.client.gui.GuiGraphicsExtractor
import kotlin.math.min
import kotlin.time.Duration.Companion.milliseconds

class KonfigCategoryPanelPopup(
    private val konfig: AbstractKonfig,
    private val ui: KonfigUI
) : ContainerPrimitive() {
    private val entries = mutableListOf<Entry>()

    init {
        size = FillSizeConstraint()
        position = FixedPositionConstraint(0f, 0f)
        visible = false
    }

    override fun draw(graphics: GuiGraphicsExtractor) {
        if (!visible) return
        graphics.nextStratum()
        super.draw(graphics)
    }

    fun open(feature: KonfigFeatureData) {
        children.clear()
        entries.clear()

        rectangle {
            size = FillSizeConstraint()
            position = FixedPositionConstraint(0f, 0f)
            color = CascadeGeometricColor(0x70000000)

            on<MouseEvent.Press> {
                if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                    close()
                }

                cancel()
            }

            on<MouseEvent.Scroll> {
                cancel()
            }

            attach(this@KonfigCategoryPanelPopup)
        }

        val card = roundedRectangle {
            position = CenterPositionConstraint()
            size = StackSizeConstraint(280f)
            radius = CascadeGeometricRadius(5f)
            color = CascadeGeometricColor(konfig.theme.mantle.alpha(0.28f))

            effect(BackdropBlurEffect {
                blur = 12f
                color = CascadeGeometricColor(konfig.theme.mantle.alpha(0.72f))
                radius = CascadeGeometricRadius(5f)
            })

            on<MouseEvent.Press> {
                cancel()
            }

            on<MouseEvent.Scroll> {
                cancel()
            }

            attach(this@KonfigCategoryPanelPopup)
        }

        val header = roundedRectangle {
            position = FixedPositionConstraint(0f, 0f)
            size = FixedSizeConstraint(280f, 24f)
            radius = CascadeGeometricRadius(5f, 5f, 0f, 0f)
            color = CascadeGeometricColor(konfig.theme.crust.argb)

            adopt(text {
                wrapper = CascadeTextWrapper
                text = feature.name.parse()
                textSize = 11f
                shadow = false
                color = CascadeGeometricColor(konfig.theme.text.argb)
                position = CenterPositionConstraint()
                offset = CascadeGeometricOffset(0f, -0.5f)
            })

            attach(card)
        }

        if (feature.options.isEmpty()) {
            roundedRectangle {
                position = AnchorPositionConstraint({ header }, PositionAnchor.BELOW)
                size = FixedSizeConstraint(280f, 26f)
                radius = CascadeGeometricRadius(0f, 0f, 5f, 5f)
                color = CascadeGeometricColor(konfig.theme.mantle.alpha(0.6f))
                interact = false

                adopt(text {
                    wrapper = CascadeTextWrapper
                    text = "No configurable options".parse()
                    textSize = 10f
                    shadow = false
                    color = CascadeGeometricColor(konfig.theme.subtext0.alpha(0.75f))
                    position = CenterPositionConstraint()
                    offset = CascadeGeometricOffset(0f, -0.5f)
                })

                attach(card)
            }

            visible = true
            root.focused = card
            root.dirty()
            return
        }

        val body = roundedRectangle {
            position = AnchorPositionConstraint({ header }, PositionAnchor.BELOW)
            size = StackSizeConstraint(280f)
            radius = CascadeGeometricRadius(0f, 0f, 5f, 5f)
            color = CascadeGeometricColor(konfig.theme.base.alpha(0.38f))

            attach(card)
        }

        val scroll = scrollable {
            position = FixedPositionConstraint(0f, 0f)
            radius = CascadeGeometricRadius(0f, 0f, 5f, 5f)
            size = object : ISizeConstraint {
                override fun _width(element: IPrimitiveElement<*>, parent: IPrimitiveElement<*>): Float {
                    return 280f
                }

                override fun _height(element: IPrimitiveElement<*>, parent: IPrimitiveElement<*>): Float {
                    val total = 10f + entries.withIndex().sumOf { (index, entry) ->
                        entry.element.constrain(element)
                        (entry.element.height + if (index > 0) gap(index) else 0f).toDouble()
                    }

                    return total.toFloat().coerceAtMost((ui.scene.height - 96f).coerceAtLeast(100f))
                }
            }
            attach(body)
        }

        val grouped = feature.options.filter { it.parent != null }.groupBy { it.parent!! }
        for (option in feature.options) {
            if (option.parent != null) continue
            val index = entries.size

            if (option is KonfigGroupElementData) {
                entries += Entry(group(option, grouped[option.key].orEmpty()).apply {
                    position = EntryPosition(index)

                    attach(scroll)
                }, true)

                continue
            }

            entries += Entry(build(option).apply {
                position = EntryPosition(index)
                attach(scroll)
            }, false)
        }

        visible = true
        root.focused = card
        root.dirty()
    }

    fun close() {
        if (!visible) return

        visible = false
        children.clear()
        entries.clear()
        ui.hide()
        konfig.save(true)
        root.dirty()
    }

    private fun gap(index: Int): Float {
        if (entries[index].grouped) return 5f
        if (entries[index - 1].grouped) return 5f

        return 0f
    }

    private fun group(data: KonfigGroupElementData, items: List<IKonfigElementData>): IPrimitiveElement<*> {
        return roundedRectangle {
            val open = konfig.get(data.key) as? Boolean ?: !data.collapsed

            size = StackSizeConstraint(268f)
            radius = CascadeGeometricRadius(4f)
            color = CascadeGeometricColor(konfig.theme.mantle.alpha(0.45f))

            val header = KonfigGroupElement(konfig, data).apply {
                position = FixedPositionConstraint(0f, 0f)
                attach(this@roundedRectangle)
            }

            val content = object : ContainerPrimitive() {
                override fun render(graphics: GuiGraphicsExtractor) {
                    if (height <= 0f) return

                    if (size is FixedSizeConstraint) {
                        graphics.scissor(x, y, width, height) {
                            super.render(graphics)
                        }

                        return
                    }

                    super.render(graphics)
                }
            }.apply {
                position = AnchorPositionConstraint({ header }, PositionAnchor.BELOW)
                size = if (open) StackSizeConstraint(268f, 4f) else FixedSizeConstraint(268f, 0f)
                visible = open

                attach(this@roundedRectangle)
            }

            val rows = mutableListOf<IPrimitiveElement<*>>()
            for ((index, item) in items.withIndex()) {
                val element = build(item)

                element.position = GroupRowPosition(index, rows)
                content.adopt(element)
                rows.add(element)
            }

            header.change { expanded ->
                if (expanded) {
                    content.visible = true
                    val target = 4f + rows.sumOf {
                        it.constrain(content)
                        it.height.toDouble()
                    }

                    val fixed = FixedSizeConstraint(268f, 0f)
                    content.size = fixed
                    content.animate(fixed::height, target.toFloat(), 200.milliseconds, easing = EaseOutEasingInterpolator) {
                        content.size = StackSizeConstraint(268f, 4f)
                        root.dirty()
                    }

                    return@change
                }

                val fixed = FixedSizeConstraint(268f, content.height)
                content.size = fixed
                content.animate(fixed::height, 0f, 200.milliseconds, easing = EaseOutEasingInterpolator) {
                    content.visible = false
                    root.dirty()
                }
            }
        }
    }

    private fun build(option: IKonfigElementData): IPrimitiveElement<*> {
        return when (option) {
            is KonfigSwitchElementData -> KonfigSwitchElement(konfig, option)
            is KonfigSliderElementData -> KonfigSliderElement(konfig, option)
            is KonfigSelectorElementData -> KonfigSelectorElement(konfig, option)
            is KonfigMultiSelectorElementData -> KonfigMultiSelectorElement(konfig, option)
            is KonfigTextInputElementData -> KonfigInputElement(konfig, option)
            is KonfigColorPickerElementData -> KonfigColorPickerElement(konfig, option)
            is KonfigKeybindElementData -> KonfigKeybindElement(konfig, option)
            is KonfigButtonElementData -> KonfigButtonElement(konfig, option)
            is KonfigHudElementData -> KonfigHUDElement(konfig, option)
            is KonfigVariablesElementData -> KonfigVariablesElement(konfig, ui, option)
            is KonfigInformationElementData -> KonfigInformationElement(konfig, option)
            else -> container {
                size = FixedSizeConstraint(268f, 20f)
            }
        }
    }

    private data class Entry(
        val element: IPrimitiveElement<*>,
        val grouped: Boolean
    )

    private inner class EntryPosition(private val index: Int) : IPositionConstraint {
        override fun _x(element: IPrimitiveElement<*>, parent: IPrimitiveElement<*>): Float {
            return parent.x + 6f
        }

        override fun _y(element: IPrimitiveElement<*>, parent: IPrimitiveElement<*>): Float {
            if (index == 0) return parent.y + 5f

            val previous = entries[index - 1].element
            return previous.y + previous.height + gap(index)
        }
    }

    private class GroupRowPosition(
        private val index: Int,
        private val rows: List<IPrimitiveElement<*>>
    ) : IPositionConstraint {
        override fun _x(element: IPrimitiveElement<*>, parent: IPrimitiveElement<*>): Float {
            return parent.x
        }

        override fun _y(element: IPrimitiveElement<*>, parent: IPrimitiveElement<*>): Float {
            if (index == 0) return parent.y + 2f

            val previous = rows[index - 1]
            return previous.y + previous.height
        }
    }
}
