package foo.starred.konfig.ui.panel.switcher

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.position.CenterPositionConstraint
import foo.starred.cascade.constraints.impl.position.FixedPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.effects.impl.BackdropBlurEffect
import foo.starred.cascade.effects.impl.OutlineEffect
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.font.CascadeFonts
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.impl.ImagePrimitive.Companion.image
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.registry.KonfigRegistry
import foo.starred.kontext.abstraction.gui.MinecraftGui
import foo.starred.kontext.api.text.parser.impl.parse
import kotlin.time.Duration.Companion.milliseconds

class KonfigModSwitcher(
    private val konfig: AbstractKonfig
) : RoundedRectanglePrimitive() {
    init {
        val entries = KonfigRegistry.all.sortedBy { it.name }
        val total = if (entries.isEmpty()) 36f else 10f + entries.size * 26f + (entries.size - 1) * 4f

        position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
        size = FixedSizeConstraint(36f, total)
        radius = CascadeGeometricRadius(7f, 0f, 7f, 0f)
        color = CascadeGeometricColor(konfig.theme.crust.alpha(0.78f))

        effect(BackdropBlurEffect {
            blur = 12f
            color = CascadeGeometricColor(konfig.theme.mantle.alpha(0.55f))
            radius = CascadeGeometricRadius(7f, 0f, 7f, 0f)
        })

        for ((index, entry) in entries.withIndex()) {
            slot(index, entry)
        }
    }

    private fun slot(index: Int, entry: AbstractKonfig) {
        val active = entry === konfig
        val width0 = CascadeFonts.sans.width(entry.name, 10f) + 12f

        val badge = roundedRectangle {
            position = FixedPositionConstraint(-(width0 + 10f), 4f)
            size = FixedSizeConstraint(width0, 18f)
            radius = CascadeGeometricRadius(4f)
            color = CascadeGeometricColor(konfig.theme.crust.argb)
            visible = false
            interact = false

            adopt(text {
                wrapper = CascadeTextWrapper
                text = entry.name.parse()
                textSize = 10f
                shadow = false
                color = CascadeGeometricColor(konfig.theme.text.argb)
                position = CenterPositionConstraint()
            })
        }

        adopt(roundedRectangle {
            position = FixedPositionConstraint(5f, 5f + index * 30f)
            size = FixedSizeConstraint(26f, 26f)
            radius = CascadeGeometricRadius(5f)
            color = CascadeGeometricColor(konfig.theme.surface0.alpha(if (active) 0.7f else 0.28f))

            if (active) {
                effect(OutlineEffect {
                    color = CascadeGeometricColor(konfig.theme.accent.alpha(0.85f))
                    width = 1f
                    inset = false
                })

                adopt(roundedRectangle {
                    position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
                    offset = CascadeGeometricOffset(5f, 0f)
                    size = FixedSizeConstraint(2f, 12f)
                    radius = CascadeGeometricRadius(1f)
                    color = CascadeGeometricColor(konfig.theme.accent.argb)
                    interact = false
                })
            }

            if (entry.icon != null) {
                adopt(image {
                    location = entry.icon
                    position = CenterPositionConstraint()
                    size = FixedSizeConstraint(26f, 26f)
                    radius = CascadeGeometricRadius(5f)
                    interact = false
                })
            } else {
                adopt(text {
                    wrapper = CascadeTextWrapper
                    text = entry.name.take(1).uppercase().parse()
                    textSize = 11f
                    shadow = false
                    color = CascadeGeometricColor(konfig.theme.text.argb)
                    position = CenterPositionConstraint()
                    offset = CascadeGeometricOffset(0f, -0.5f)
                })
            }

            adopt(badge)

            on<MouseEvent.Move.Enter> {
                if (!active) {
                    animate(120.milliseconds, EaseOutEasingInterpolator) {
                        ::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.65f))
                    }
                }

                badge.visible = true
            }

            on<MouseEvent.Move.Exit> {
                if (!active) {
                    animate(120.milliseconds, EaseOutEasingInterpolator) {
                        ::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.28f))
                    }
                }

                badge.visible = false
            }

            on<MouseEvent.Press> {
                if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on
                if (active) return@on

                konfig.save(true)
                MinecraftGui.screen(entry.ui)
                cancel()
            }
        })
    }
}
