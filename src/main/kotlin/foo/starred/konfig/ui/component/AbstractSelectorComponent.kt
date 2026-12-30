package foo.starred.konfig.ui.component

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.data.PositionAnchor
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.position.AnchorPositionConstraint
import foo.starred.cascade.constraints.impl.position.CenterPositionConstraint
import foo.starred.cascade.constraints.impl.position.FixedPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.extensions.scissor.scissor
import foo.starred.cascade.graphics.font.CascadeFonts
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.impl.ContainerPrimitive
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive.Companion.roundedRectangle
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.ui.constraint.StackSizeConstraint
import foo.starred.kontext.api.text.parser.impl.parse
import net.minecraft.client.gui.GuiGraphicsExtractor
import kotlin.time.Duration.Companion.milliseconds

abstract class AbstractSelectorComponent(
    protected val konfig: AbstractKonfig,
    title: String,
    count: Int
) : ContainerPrimitive() {
    private val height0: Float = (count * 17f).coerceAtLeast(0f)
    private val last: Int = count - 1

    protected var expanded: Boolean = false

    private val label = text {
        wrapper = CascadeTextWrapper
        text = "".parse()
        textSize = 9f
        shadow = false
        color = CascadeGeometricColor(konfig.theme.text.argb)
        position = CenterPositionConstraint()
    }

    private val drawer = object : RoundedRectanglePrimitive() {
        override fun render(graphics: GuiGraphicsExtractor) {
            if (height <= 0f) return

            graphics.scissor(x, y, width, height) {
                super.render(graphics)
            }
        }
    }

    private val pill = roundedRectangle {
        position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
        offset = CascadeGeometricOffset(-6f, 0f)
        size = FixedSizeConstraint(30f, 14f)
        radius = CascadeGeometricRadius(3f)
        color = CascadeGeometricColor(konfig.theme.surface0.alpha(0.45f))

        adopt(label)

        on<MouseEvent.Move.Enter> {
            animate(120.milliseconds, EaseOutEasingInterpolator) {
                ::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.7f))
            }
        }

        on<MouseEvent.Move.Exit> {
            animate(120.milliseconds, EaseOutEasingInterpolator) {
                ::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.45f))
            }
        }

        on<MouseEvent.Press> {
            if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on
            toggle()
            cancel()
        }
    }

    init {
        size = StackSizeConstraint(268f)

        val header = container {
            position = FixedPositionConstraint(0f, 0f)
            size = FixedSizeConstraint(268f, 20f)

            adopt(text {
                wrapper = CascadeTextWrapper
                text = title.parse()
                textSize = 10f
                shadow = false
                color = CascadeGeometricColor(konfig.theme.text.argb)
                position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
                offset = CascadeGeometricOffset(6f, -0.5f)
            })

            adopt(pill)
            attach(this@AbstractSelectorComponent)
        }

        drawer.apply {
            position = AnchorPositionConstraint({ header }, PositionAnchor.BELOW)
            offset = CascadeGeometricOffset(6f, 0f)
            size = FixedSizeConstraint(256f, 0f)
            radius = CascadeGeometricRadius(3f)
            color = CascadeGeometricColor(konfig.theme.mantle.alpha(0.75f))
            visible = false

            attach(this@AbstractSelectorComponent)
        }
    }

    protected fun toggle() {
        expanded = !expanded
        if (expanded) {
            drawer.visible = true
            drawer.animate(200.milliseconds, EaseOutEasingInterpolator) {
                size<FixedSizeConstraint> {
                    ::height to height0
                }
            }

            return
        }

        val constraint = drawer.size as FixedSizeConstraint
        drawer.animate(constraint::height, 0f, 200.milliseconds, easing = EaseOutEasingInterpolator) {
            if (!expanded) drawer.visible = false
        }
    }

    protected fun paint(text0: String) {
        label.text = text0.parse()
        pill.size = FixedSizeConstraint(CascadeFonts.sans.width(text0, 9f) + 10f, 14f)
    }

    protected fun row(index: Int, build: RoundedRectanglePrimitive.() -> Unit) {
        roundedRectangle {
            position = FixedPositionConstraint(0f, index * 17f)
            size = FixedSizeConstraint(256f, 17f)
            radius = CascadeGeometricRadius(if (index == 0) 3f else 0f, if (index == 0) 3f else 0f, if (index == last) 3f else 0f, if (index == last) 3f else 0f)
            color = CascadeGeometricColor(konfig.theme.mantle.alpha(0.75f))

            on<MouseEvent.Move.Enter> {
                animate(100.milliseconds, EaseOutEasingInterpolator) {
                    ::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.65f))
                }
            }

            on<MouseEvent.Move.Exit> {
                animate(100.milliseconds, EaseOutEasingInterpolator) {
                    ::color to CascadeGeometricColor(konfig.theme.mantle.alpha(0.75f))
                }
            }

            build()

            attach(drawer)
        }
    }
}
