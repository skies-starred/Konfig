package foo.starred.konfig.ui.element.text.variables

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.position.CenterPositionConstraint
import foo.starred.cascade.constraints.impl.position.FixedPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.font.CascadeFonts
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.impl.ContainerPrimitive
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive.Companion.roundedRectangle
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.data.impl.KonfigVariablesElementData
import foo.starred.konfig.ui.KonfigUI
import foo.starred.kontext.abstraction.client.impl.MinecraftClient
import foo.starred.kontext.api.text.parser.impl.parse
import kotlin.time.Duration.Companion.milliseconds

class KonfigVariablesElement(
    konfig: AbstractKonfig,
    private val ui: KonfigUI,
    config: KonfigVariablesElementData
) : ContainerPrimitive() {
    init {
        adopt(text {
            wrapper = CascadeTextWrapper
            text = config.name.parse()
            textSize = 10f
            shadow = false
            color = CascadeGeometricColor(konfig.theme.subtext0.argb)
            position = FixedPositionConstraint(6f, 3f)
        })

        var x0 = 6f
        var y0 = 16f
        for (token in config.tokens) {
            val width0 = CascadeFonts.sans.width(token, 9f) + 10f
            if (x0 > 6f && x0 + width0 > 262f) {
                x0 = 6f
                y0 += 17f
            }

            adopt(roundedRectangle {
                position = FixedPositionConstraint(x0, y0)
                size = FixedSizeConstraint(width0, 14f)
                radius = CascadeGeometricRadius(3f)
                color = CascadeGeometricColor(konfig.theme.surface0.alpha(0.45f))

                adopt(text {
                    wrapper = CascadeTextWrapper
                    text = token.parse()
                    textSize = 9f
                    shadow = false
                    color = CascadeGeometricColor(konfig.theme.accent.argb)
                    position = CenterPositionConstraint()
                })

                on<MouseEvent.Move.Enter> {
                    animate(100.milliseconds, EaseOutEasingInterpolator) {
                        ::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.7f))
                    }

                    ui.show("Click to copy $token")
                }

                on<MouseEvent.Move.Exit> {
                    animate(100.milliseconds, EaseOutEasingInterpolator) {
                        ::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.45f))
                    }

                    ui.hide()
                }

                on<MouseEvent.Press> {
                    if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on

                    MinecraftClient.clipboard = token
                    ui.show("Copied $token")

                    cancel()
                }
            })

            x0 += width0 + 3f
        }

        size = FixedSizeConstraint(268f, y0 + 17f)
    }
}
