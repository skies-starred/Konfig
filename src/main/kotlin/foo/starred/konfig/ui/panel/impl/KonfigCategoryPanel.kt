package foo.starred.konfig.ui.panel.impl

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.constraints.base.IPositionConstraint
import foo.starred.cascade.constraints.base.ISizeConstraint
import foo.starred.cascade.constraints.impl.data.PositionAnchor
import foo.starred.cascade.constraints.impl.position.AnchorPositionConstraint
import foo.starred.cascade.constraints.impl.position.CenterPositionConstraint
import foo.starred.cascade.constraints.impl.position.FixedPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.base.impl.IPrimitiveElement
import foo.starred.cascade.primitives.impl.ContainerPrimitive
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive.Companion.roundedRectangle
import foo.starred.cascade.primitives.impl.ScrollablePrimitive
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.data.feature.KonfigFeatureData
import foo.starred.konfig.dsl.category.base.IKonfigCategory
import foo.starred.konfig.ui.KonfigUI
import foo.starred.konfig.ui.constraint.StackSizeConstraint
import foo.starred.konfig.ui.panel.module.KonfigCategoryPanelModule
import foo.starred.kontext.abstraction.input.impl.KeyboardInputState
import foo.starred.kontext.api.text.parser.impl.parse

class KonfigCategoryPanel(
    private val konfig: AbstractKonfig,
    private val ui: KonfigUI,
    private val category: IKonfigCategory,
    private val features: List<KonfigFeatureData>,
    private val left: Float,
    private val top: Float,
    private val pan: (Double) -> Unit
) : ContainerPrimitive() {
    private val header: RoundedRectanglePrimitive
    private val sections = mutableListOf<KonfigCategoryPanelModule>()

    private var dragging: Boolean = false
    private var delta0: Float = 0f
    private var delta1: Float = 0f

    var x0: Float = left
        private set

    var y0: Float = top
        private set

    init {
        position = FixedPositionConstraint(x0, y0)
        size = StackSizeConstraint(150f)

        header = roundedRectangle {
            position = FixedPositionConstraint(0f, 0f)
            size = FixedSizeConstraint(150f, 21f)
            radius = CascadeGeometricRadius(3f, 3f, 0f, 0f)
            color = CascadeGeometricColor(konfig.theme.crust.argb)

            adopt(text {
                wrapper = CascadeTextWrapper
                text = category.display.parse()
                textSize = 11f
                shadow = false
                color = CascadeGeometricColor(konfig.theme.text.argb)
                position = CenterPositionConstraint()
                offset = CascadeGeometricOffset(0f, -0.5f)
            })

            on<MouseEvent.Scroll> {
                if (!KeyboardInputState.States.shift()) return@on

                pan(amount)
                cancel()
            }

            on<MouseEvent.Press> {
                if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on

                dragging = true
                unfocus = false
                delta0 = x0 - x.toFloat()
                delta1 = y0 - y.toFloat()
                cancel()
            }

            on<MouseEvent.Move.Any> {
                if (!dragging) return@on

                move(delta0 + x.toFloat(), delta1 + y.toFloat())
            }

            on<MouseEvent.Release> {
                if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on

                destroy()
            }

            attach(this@KonfigCategoryPanel)
        }

        val body = roundedRectangle {
            position = AnchorPositionConstraint({ header }, PositionAnchor.BELOW)
            size = StackSizeConstraint(150f)
            radius = CascadeGeometricRadius(0f, 0f, 3f, 3f)
            color = CascadeGeometricColor(konfig.theme.crust.alpha(0.35f))

            attach(this@KonfigCategoryPanel)
        }

        val scroll = PanelScrollable().apply {
            position = FixedPositionConstraint(0f, 0f)
            radius = CascadeGeometricRadius(0f, 0f, 3f, 3f)
            size = object : ISizeConstraint {
                override fun _width(element: IPrimitiveElement<*>, parent: IPrimitiveElement<*>): Float {
                    return 150f
                }

                override fun _height(element: IPrimitiveElement<*>, parent: IPrimitiveElement<*>): Float {
                    val total = sections.filter { it.visible }.sumOf {
                        it.constrain(element)
                        it.height.toDouble()
                    }

                    return total.toFloat().coerceAtMost((ui.scene.height - y0 - 24f).coerceAtLeast(36f))
                }
            }

            attach(body)
        }

        val sorted = features.sortedBy { it.name }
        for ((index, feature) in sorted.withIndex()) {
            val row = KonfigCategoryPanelModule(konfig, ui, feature)

            row.position = ChainedPosition(index)
            row.attach(scroll)
            sections.add(row)
        }

        radii()
    }

    fun filter(query: String) {
        if (query.isEmpty()) {
            for (section in sections) {
                section.filter("")
            }

            visible = true
            radii()
            return
        }

        var matched = false
        for (section in sections) {
            if (section.filter(query)) matched = true
        }

        visible = matched
        radii()
    }

    fun shift(delta: Float) {
        x0 += delta
        position = FixedPositionConstraint(x0, y0)
    }

    fun destroy() {
        if (!dragging) return

        dragging = false
        header.unfocus = true

        if (root.focused === header) {
            root.focused = null
        }
    }

    private fun move(x1: Float, y1: Float) {
        x0 = x1
        y0 = y1
        position = FixedPositionConstraint(x0, y0)
        root.dirty()
    }

    private fun radii() {
        val last = sections.lastOrNull { it.visible }
        for (section in sections) {
            section.round(section === last)
        }
    }

    private inner class ChainedPosition(private val index: Int) : IPositionConstraint {
        override fun _x(element: IPrimitiveElement<*>, parent: IPrimitiveElement<*>): Float {
            return parent.x
        }

        override fun _y(element: IPrimitiveElement<*>, parent: IPrimitiveElement<*>): Float {
            for (previous in (index - 1) downTo 0) {
                val candidate = sections[previous]
                if (!candidate.visible) continue
                return candidate.y + candidate.height
            }

            return parent.y
        }
    }

    private inner class PanelScrollable : ScrollablePrimitive() {
        init {
            val original = listeners[MouseEvent.Scroll::class.java]?.toList().orEmpty()
            listeners[MouseEvent.Scroll::class.java]?.clear()

            on<MouseEvent.Scroll> {
                if (KeyboardInputState.States.shift()) {
                    pan(amount)
                    cancel()
                    return@on
                }

                for (listener in original) {
                    listener(this)
                }
            }
        }
    }
}
