package foo.starred.konfig.ui.element.text.information

import foo.starred.cascade.constraints.impl.position.FixedPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.primitives.impl.ContainerPrimitive
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.data.impl.KonfigInformationElementData
import foo.starred.konfig.ui.util.KonfigTextWrapUtil
import foo.starred.kontext.api.text.parser.impl.parse

class KonfigInformationElement(
    konfig: AbstractKonfig,
    config: KonfigInformationElementData
) : ContainerPrimitive() {
    init {
        val lines = KonfigTextWrapUtil.wrap(config.text, 256f, 10f)
        size = FixedSizeConstraint(268f, 6f + lines.size * 12f)

        var y0 = 3f
        for (line in lines) {
            adopt(text {
                wrapper = CascadeTextWrapper
                text = line.parse()
                textSize = 10f
                shadow = false
                color = CascadeGeometricColor(konfig.theme.text.argb)
                position = FixedPositionConstraint(6f, y0)
            })

            y0 += 12f
        }
    }
}
