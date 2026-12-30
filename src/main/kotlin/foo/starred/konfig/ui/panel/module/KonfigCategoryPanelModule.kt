package foo.starred.konfig.ui.panel.module

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.font.CascadeFonts
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.data.feature.KonfigFeatureData
import foo.starred.konfig.ui.KonfigUI
import foo.starred.kontext.api.format.extension.color.alpha
import foo.starred.kontext.api.text.parser.impl.parse
import net.minecraft.util.ARGB
import kotlin.time.Duration.Companion.milliseconds

class KonfigCategoryPanelModule(
    private val konfig: AbstractKonfig,
    private val ui: KonfigUI,
    private val feature: KonfigFeatureData
) : RoundedRectanglePrimitive() {
    private var enabled: Boolean = konfig.get(feature.key) as? Boolean ?: (feature.default as? Boolean == true)

    init {
        size = FixedSizeConstraint(150f, 18f)
        color = CascadeGeometricColor(fill(false))

        adopt(text {
            wrapper = CascadeTextWrapper
            text = CascadeFonts.sans.truncate(feature.name, 9f, 136f, "…").parse()
            textSize = 9f
            shadow = false
            color = CascadeGeometricColor(konfig.theme.text.argb)
            position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
            offset = CascadeGeometricOffset(7f, -0.5f)
        })

        on<MouseEvent.Move.Enter> {
            animate(120.milliseconds, EaseOutEasingInterpolator) {
                ::color to CascadeGeometricColor(fill(true))
            }

            if (feature.description.isNotEmpty()) {
                ui.show(feature.description)
            }
        }

        on<MouseEvent.Move.Exit> {
            animate(120.milliseconds, EaseOutEasingInterpolator) {
                ::color to CascadeGeometricColor(fill(false))
            }

            ui.hide()
        }

        on<MouseEvent.Press> {
            when (button) {
                InputConstants.MOUSE_BUTTON_LEFT -> {
                    toggle()
                    cancel()
                }

                InputConstants.MOUSE_BUTTON_RIGHT -> {
                    ui.inspect(feature)
                    cancel()
                }
            }
        }
    }

    fun filter(query: String): Boolean {
        if (query.isEmpty()) {
            visible = true
            return true
        }

        var matched = feature.name.contains(query, ignoreCase = true)
        if (!matched) matched = feature.options.any { it.name.contains(query, ignoreCase = true) }
        visible = matched
        return matched
    }

    fun round(last: Boolean) {
        radius = CascadeGeometricRadius(0f, 0f, if (last) 3f else 0f, if (last) 3f else 0f)
    }

    private fun toggle() {
        enabled = !enabled
        konfig.update(feature.key, enabled)

        animate(140.milliseconds, EaseOutEasingInterpolator) {
            ::color to CascadeGeometricColor(fill(hovered))
        }
    }

    private fun fill(active: Boolean): Int {
        return when {
            !enabled && active -> konfig.theme.surface0.alpha(0.55f)
            !enabled -> konfig.theme.mantle.alpha(0.6f)
            else -> ARGB.srgbLerp(if (active) 0.42f else 0.32f, konfig.theme.base.argb, konfig.theme.accent.argb).alpha(if (active) 0.78f else 0.72f)
        }
    }
}
