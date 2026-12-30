package foo.starred.konfig.ui.element.button

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.position.CenterPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.impl.ContainerPrimitive
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive.Companion.roundedRectangle
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.data.impl.KonfigButtonElementData
import foo.starred.kontext.api.text.parser.impl.parse
import kotlin.time.Duration.Companion.milliseconds

class KonfigButtonElement(
    konfig: AbstractKonfig,
    config: KonfigButtonElementData
) : ContainerPrimitive() {
    init {
        size = FixedSizeConstraint(268f, 24f)

        adopt(roundedRectangle {
            position = AlignPositionConstraint(PositionAlignment.CENTER, PositionAlignment.CENTER)
            size = FixedSizeConstraint(256f, 18f)
            radius = CascadeGeometricRadius(3f)
            color = CascadeGeometricColor(konfig.theme.surface0.alpha(0.45f))

            adopt(text {
                wrapper = CascadeTextWrapper
                text = config.name.parse()
                textSize = 10f
                shadow = false
                color = CascadeGeometricColor(konfig.theme.text.argb)
                position = CenterPositionConstraint()
            })

            on<MouseEvent.Move.Enter> {
                animate(140.milliseconds, EaseOutEasingInterpolator) {
                    ::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.7f))
                }
            }

            on<MouseEvent.Move.Exit> {
                animate(140.milliseconds, EaseOutEasingInterpolator) {
                    ::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.45f))
                }
            }

            on<MouseEvent.Press> {
                if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on

                animate(90.milliseconds, EaseOutEasingInterpolator) {
                    size<FixedSizeConstraint> {
                        ::width to 248f
                        ::height to 17f
                    }
                }

                config.function()
                cancel()
            }

            on<MouseEvent.Release> {
                if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on

                animate(120.milliseconds, EaseOutEasingInterpolator) {
                    size<FixedSizeConstraint> {
                        ::width to 256f
                        ::height to 18f
                    }
                }
            }
        })
    }
}
