package foo.starred.konfig.ui.element.toggle

import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.primitives.impl.ContainerPrimitive
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.data.impl.KonfigSwitchElementData
import foo.starred.konfig.ui.component.AbstractSwitchComponent
import foo.starred.kontext.api.text.parser.impl.parse

class KonfigSwitchElement(
    konfig: AbstractKonfig,
    config: KonfigSwitchElementData
) : ContainerPrimitive() {
    init {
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

        val current = konfig.get(config.key) as? Boolean ?: config.default
        adopt(AbstractSwitchComponent(konfig.theme, current) { next ->
            konfig.update(config.key, next)
        }.apply {
            position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
            offset = CascadeGeometricOffset(-6f, 0f)
        })
    }
}
