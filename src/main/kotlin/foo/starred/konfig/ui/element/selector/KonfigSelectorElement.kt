package foo.starred.konfig.ui.element.selector

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.constraints.impl.position.CenterPositionConstraint
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.data.impl.KonfigSelectorElementData
import foo.starred.konfig.ui.component.AbstractSelectorComponent
import foo.starred.kontext.api.text.parser.impl.parse

class KonfigSelectorElement(
    konfig: AbstractKonfig,
    private val config: KonfigSelectorElementData
) : AbstractSelectorComponent(konfig, config.name, config.options.size) {
    private var selected: Int = ((konfig.get(config.key) as? Number)?.toInt() ?: config.default).coerceIn(0, maxOf(0, config.options.lastIndex))

    init {
        for ((index, option) in config.options.withIndex()) {
            row(index) {
                adopt(text {
                    wrapper = CascadeTextWrapper
                    text = option.parse()
                    textSize = 10f
                    shadow = false
                    color = CascadeGeometricColor(konfig.theme.text.argb)
                    position = CenterPositionConstraint()
                })

                on<MouseEvent.Press> {
                    if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on

                    selected = index
                    konfig.update(config.key, index)

                    if (expanded) {
                        toggle()
                    }

                    paint(config.options.getOrElse(selected) { "None" })
                    cancel()
                }
            }
        }

        paint(config.options.getOrElse(selected) { "None" })
    }
}
