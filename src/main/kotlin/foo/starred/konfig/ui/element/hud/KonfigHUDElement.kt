package foo.starred.konfig.ui.element.hud

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.position.CenterPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.primitives.impl.ContainerPrimitive
import foo.starred.cascade.primitives.impl.ImagePrimitive.Companion.image
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.konfig.KonfigModInitializer
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.data.impl.KonfigHudElementData
import foo.starred.konfig.ui.component.AbstractSwitchComponent
import foo.starred.kontext.abstraction.gui.MinecraftGui
import foo.starred.kontext.api.text.parser.impl.parse
import net.minecraft.resources.Identifier

class KonfigHUDElement(
    konfig: AbstractKonfig,
    config: KonfigHudElementData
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

        adopt(container {
            position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
            offset = CascadeGeometricOffset(-34f, 0f)
            size = FixedSizeConstraint(11f, 11f)

            adopt(image {
                location = Identifier.fromNamespaceAndPath(KonfigModInitializer.Data.id, "textures/gui/config/move.png")
                color = CascadeGeometricColor(konfig.theme.text.argb)
                position = CenterPositionConstraint()
                size = FixedSizeConstraint(11f, 11f)
                interact = false
            })

            on<MouseEvent.Press> {
                if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on

                cancel()
                MinecraftGui.screen(konfig.editor)
            }
        })

        val current = konfig.get(config.key) as? Boolean ?: config.default
        config.hud.state.value = current

        adopt(AbstractSwitchComponent(konfig.theme, current) { next ->
            config.hud.state.value = next
            konfig.update(config.key, next)
        }.apply {
            position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
            offset = CascadeGeometricOffset(-6f, 0f)
        })
    }
}
