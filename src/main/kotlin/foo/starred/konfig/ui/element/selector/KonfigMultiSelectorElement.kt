package foo.starred.konfig.ui.element.selector

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.position.CenterPositionConstraint
import foo.starred.cascade.constraints.impl.position.FixedPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive.Companion.roundedRectangle
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.data.impl.KonfigMultiSelectorElementData
import foo.starred.konfig.ui.component.AbstractSelectorComponent
import foo.starred.kontext.api.text.parser.impl.parse
import kotlin.time.Duration.Companion.milliseconds

class KonfigMultiSelectorElement(
    konfig: AbstractKonfig,
    private val config: KonfigMultiSelectorElementData
) : AbstractSelectorComponent(konfig, config.name, config.options.size) {
    private val chosen: MutableSet<Int> = ((konfig.get(config.key) as? Collection<*>)?.mapNotNull { (it as? Number)?.toInt() }?.toMutableSet()) ?: config.default.toMutableSet()

    init {
        for ((index, option) in config.options.withIndex()) {
            row(index) {
                val size0 = if (index in chosen) 5f else 0f
                val mark = roundedRectangle {
                    position = CenterPositionConstraint()
                    size = FixedSizeConstraint(size0, size0)
                    radius = CascadeGeometricRadius(1.25f)
                    color = CascadeGeometricColor(konfig.theme.accent.alpha(0.85f))
                    visible = index in chosen
                    interact = false
                }

                adopt(roundedRectangle {
                    position = FixedPositionConstraint(7f, 4.5f)
                    size = FixedSizeConstraint(8f, 8f)
                    radius = CascadeGeometricRadius(2f)
                    color = CascadeGeometricColor(konfig.theme.surface0.alpha(0.45f))
                    interact = false

                    adopt(mark)
                })

                adopt(text {
                    wrapper = CascadeTextWrapper
                    text = option.parse()
                    textSize = 10f
                    shadow = false
                    color = CascadeGeometricColor(konfig.theme.text.argb)
                    position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
                    offset = CascadeGeometricOffset(20f, -0.5f)
                })

                on<MouseEvent.Press> {
                    if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on

                    val active = chosen.add(index)
                    if (!active) {
                        chosen.remove(index)
                    }

                    konfig.update(config.key, chosen.sorted())
                    paint("${chosen.size} selected")

                    if (active) {
                        mark.visible = true
                        mark.animate(140.milliseconds, EaseOutEasingInterpolator) {
                            size<FixedSizeConstraint> {
                                ::width to 5f
                                ::height to 5f
                            }
                        }

                        cancel()
                        return@on
                    }

                    mark.animate(140.milliseconds, EaseOutEasingInterpolator) {
                        size<FixedSizeConstraint> {
                            ::width to 0f
                        }
                    }

                    val constraint = mark.size as FixedSizeConstraint
                    mark.animate(constraint::height, 0f, 140.milliseconds, easing = EaseOutEasingInterpolator) {
                        if (index !in chosen) mark.visible = false
                    }

                    cancel()
                }
            }
        }

        paint("${chosen.size} selected")
    }
}
