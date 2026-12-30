package foo.starred.konfig.ui.element.input

import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.position.FixedPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.events.impl.FocusEvent
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.impl.ContainerPrimitive
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive.Companion.roundedRectangle
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.data.impl.KonfigTextInputElementData
import foo.starred.konfig.ui.component.AbstractTextFieldComponent.Companion.field
import foo.starred.kontext.api.text.parser.impl.parse
import kotlin.time.Duration.Companion.milliseconds

class KonfigInputElement(
    konfig: AbstractKonfig,
    config: KonfigTextInputElementData
) : ContainerPrimitive() {
    init {
        size = FixedSizeConstraint(268f, 38f)

        adopt(text {
            wrapper = CascadeTextWrapper
            text = config.name.parse()
            textSize = 10f
            shadow = false
            color = CascadeGeometricColor(konfig.theme.text.argb)
            position = FixedPositionConstraint(6f, 3f)
        })

        val box = roundedRectangle {
            position = FixedPositionConstraint(6f, 16f)
            size = FixedSizeConstraint(256f, 18f)
            radius = CascadeGeometricRadius(3f)
            color = CascadeGeometricColor(konfig.theme.surface0.alpha(0.45f))

            attach(this@KonfigInputElement)
        }

        field(konfig.theme) {
            position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
            offset = CascadeGeometricOffset(6f, 0f)
            size = FixedSizeConstraint(244f, 12f)
            textSize = 10f
            placeholder = config.placeholder
            limit = config.max
            value = konfig.get(config.key) as? String ?: config.default

            change { next ->
                konfig.update(config.key, next)
            }

            on<MouseEvent.Move.Enter> {
                if (editing) return@on

                box.animate(120.milliseconds, EaseOutEasingInterpolator) {
                    box::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.7f))
                }
            }

            on<MouseEvent.Move.Exit> {
                if (editing) return@on

                box.animate(120.milliseconds, EaseOutEasingInterpolator) {
                    box::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.45f))
                }
            }

            on<FocusEvent.Gain> {
                box.animate(140.milliseconds, EaseOutEasingInterpolator) {
                    box::color to CascadeGeometricColor(konfig.theme.surface1.alpha(0.75f))
                }
            }

            on<FocusEvent.Lose> {
                box.animate(140.milliseconds, EaseOutEasingInterpolator) {
                    box::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.45f))
                }
            }

            attach(box)
        }
    }
}
