package foo.starred.konfig.ui.component

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive
import foo.starred.konfig.theme.data.KonfigThemeData
import kotlin.time.Duration.Companion.milliseconds

class AbstractSwitchComponent(
    private val theme: KonfigThemeData,
    private val initial: Boolean,
    private val update: (Boolean) -> Unit
) : RoundedRectanglePrimitive() {
    private var state: Boolean = initial
    private val accent: Int = theme.accent.alpha(0.85f)

    private val knob = roundedRectangle {
        position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
        offset = CascadeGeometricOffset(if (state) 14f else 2f, 0f)
        size = FixedSizeConstraint(8f, 8f)
        radius = CascadeGeometricRadius(3f)
        color = CascadeGeometricColor(theme.text.argb)
        interact = false
    }

    init {
        size = FixedSizeConstraint(24f, 12f)
        radius = CascadeGeometricRadius(4f)
        color = CascadeGeometricColor(if (state) accent else theme.surface0.alpha(0.45f))
        adopt(knob)

        on<MouseEvent.Move.Enter> {
            if (state) return@on

            animate(120.milliseconds, EaseOutEasingInterpolator) {
                ::color to CascadeGeometricColor(theme.surface0.alpha(0.7f))
            }
        }

        on<MouseEvent.Move.Exit> {
            if (state) return@on

            animate(120.milliseconds, EaseOutEasingInterpolator) {
                ::color to CascadeGeometricColor(theme.surface0.alpha(0.45f))
            }
        }

        on<MouseEvent.Press> {
            if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on
            toggle()
            cancel()
        }
    }

    private fun toggle() {
        state = !state
        update(state)

        animate(140.milliseconds, EaseOutEasingInterpolator) {
            ::color to CascadeGeometricColor(if (state) accent else theme.surface0.alpha(if (hovered) 0.7f else 0.45f))
            knob::offset to CascadeGeometricOffset(if (state) 14f else 2f, 0f)
        }
    }
}
