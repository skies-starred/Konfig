package foo.starred.konfig.ui.element.group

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
import foo.starred.cascade.primitives.impl.ImagePrimitive.Companion.image
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.konfig.KonfigModInitializer
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.data.impl.KonfigGroupElementData
import foo.starred.kontext.abstraction.identifier.MinecraftIdentifier
import foo.starred.kontext.api.text.parser.impl.parse
import kotlin.time.Duration.Companion.milliseconds

class KonfigGroupElement(
    private val konfig: AbstractKonfig,
    private val config: KonfigGroupElementData
) : RoundedRectanglePrimitive() {
    private var expanded: Boolean = konfig.get(config.key) as? Boolean ?: !config.collapsed
    private var _change: ((Boolean) -> Unit)? = null

    private val title = text {
        wrapper = CascadeTextWrapper
        text = config.name.parse()
        textSize = 10f
        shadow = false
        color = CascadeGeometricColor(if (expanded) konfig.theme.text.argb else konfig.theme.subtext1.argb)
        position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
        offset = CascadeGeometricOffset(6f, -0.5f)
    }

    private val chevron = image {
        location = MinecraftIdentifier.identify(KonfigModInitializer.Data.id, "textures/gui/config/chevron.png")
        color = CascadeGeometricColor(if (expanded) konfig.theme.subtext1.argb else konfig.theme.subtext0.argb)
        position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
        offset = CascadeGeometricOffset(-6f, 0f)
        size = FixedSizeConstraint(7f, 7f)
        rotation = if (expanded) 180f else 90f
        interact = false
    }

    init {
        size = FixedSizeConstraint(268f, 22f)
        radius = if (expanded) CascadeGeometricRadius(4f, 4f, 0f, 0f) else CascadeGeometricRadius(4f)
        color = CascadeGeometricColor(konfig.theme.surface0.alpha(if (expanded) 0.35f else 0.25f))

        adopt(title)
        adopt(chevron)

        on<MouseEvent.Move.Enter> {
            animate(120.milliseconds, EaseOutEasingInterpolator) {
                ::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.55f))
            }
        }

        on<MouseEvent.Move.Exit> {
            animate(120.milliseconds, EaseOutEasingInterpolator) {
                ::color to CascadeGeometricColor(konfig.theme.surface0.alpha(if (expanded) 0.35f else 0.25f))
            }
        }

        on<MouseEvent.Press> {
            if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on

            toggle()
            cancel()
        }
    }

    fun change(handler: (Boolean) -> Unit) {
        _change = handler
    }

    private fun toggle() {
        expanded = !expanded
        konfig.update(config.key, expanded)
        _change?.invoke(expanded)

        radius = if (expanded) CascadeGeometricRadius(4f, 4f, 0f, 0f) else CascadeGeometricRadius(4f)

        animate(160.milliseconds, EaseOutEasingInterpolator) {
            ::color to CascadeGeometricColor(konfig.theme.surface0.alpha(if (hovered) 0.55f else if (expanded) 0.35f else 0.25f))
            chevron::color to CascadeGeometricColor(if (expanded) konfig.theme.subtext1.argb else konfig.theme.subtext0.argb)
            title::color to CascadeGeometricColor(if (expanded) konfig.theme.text.argb else konfig.theme.subtext1.argb)
        }

        chevron.animate(200.milliseconds, EaseOutEasingInterpolator) {
            chevron::rotation to if (expanded) 180f else 90f
        }
    }
}
