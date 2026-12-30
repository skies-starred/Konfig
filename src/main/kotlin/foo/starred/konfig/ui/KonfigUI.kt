package foo.starred.konfig.ui

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.position.CenterPositionConstraint
import foo.starred.cascade.constraints.impl.position.FixedPositionConstraint
import foo.starred.cascade.constraints.impl.size.FillSizeConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.constraints.impl.size.FlexibleSizeConstraint
import foo.starred.cascade.effects.impl.OutlineEffect
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.graphics.geometry.CascadeGeometricResolution
import foo.starred.cascade.primitives.impl.ContainerPrimitive
import foo.starred.cascade.primitives.impl.ContainerPrimitive.Companion.container
import foo.starred.cascade.primitives.impl.OverlayPrimitive.Companion.overlay
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive.Companion.roundedRectangle
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.screen.CascadeScreen
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.data.feature.KonfigFeatureData
import foo.starred.konfig.registry.KonfigRegistry
import foo.starred.konfig.ui.component.AbstractTextFieldComponent.Companion.field
import foo.starred.konfig.ui.panel.impl.KonfigCategoryPanel
import foo.starred.konfig.ui.panel.popup.KonfigCategoryPanelPopup
import foo.starred.konfig.ui.panel.switcher.KonfigModSwitcher
import foo.starred.konfig.ui.util.KonfigTextWrapUtil
import foo.starred.kontext.abstraction.client.impl.MinecraftClient
import foo.starred.kontext.abstraction.input.impl.KeyboardInputState
import foo.starred.kontext.api.text.parser.impl.parse
import kotlin.time.Duration.Companion.milliseconds

class KonfigUI(
    private val konfig: AbstractKonfig
) : CascadeScreen("Konfig [Click UI - ${konfig.name}]", CascadeGeometricResolution.FHD.of(2)) {
    private val panels = mutableListOf<KonfigCategoryPanel>()
    private val popup = KonfigCategoryPanelPopup(konfig, this)

    private var _tooltip: String = ""

    private val tip = text {
        wrapper = CascadeTextWrapper
        textSize = 10f
        shadow = false
        color = CascadeGeometricColor(konfig.theme.text.argb)
        position = FixedPositionConstraint(6f, 5f)
    }

    private val tooltip = overlay {
        visible = false
        follow = true
        clamp = true
        offset = CascadeGeometricOffset(6f, 6f)

        adopt(roundedRectangle {
            position = FixedPositionConstraint(0f, 0f)
            color = CascadeGeometricColor(konfig.theme.crust.argb)
            radius = CascadeGeometricRadius(4f)
            size = FlexibleSizeConstraint(6f)
            interact = false

            adopt(tip)
        })
    }

    override fun init() {
        super.init()
        build()
    }

    override fun removed() {
        for (panel in panels) {
            panel.destroy()
        }

        popup.close()
        hide()
        konfig.save(true)

        super.removed()
    }

    override fun onClose() {
        if (popup.visible) {
            popup.close()
            return
        }

        super.onClose()
    }

    fun inspect(feature: KonfigFeatureData) {
        hide()
        popup.open(feature)
    }

    fun show(text0: String) {
        if (text0.isEmpty()) {
            hide()
            return
        }

        if (_tooltip != text0) {
            _tooltip = text0
            tip.texts = KonfigTextWrapUtil.wrap(text0, 200f, 10f).map { it.parse() }
            tooltip.width = 0f
            tooltip.height = 0f
        }

        tooltip.visible = true
        scene.dirty()
    }

    fun hide() {
        _tooltip = ""
        tooltip.visible = false
    }

    private fun build() {
        scene.children.clear()
        panels.clear()

        val board = container {
            size = FillSizeConstraint()
            on<MouseEvent.Scroll> {
                if (!KeyboardInputState.States.shift()) return@on

                shift(amount)
                cancel()
            }

            attach(scene)
        }

        if (konfig.watermark.isNotEmpty()) {
            scene.adopt(text {
                wrapper = CascadeTextWrapper
                text = konfig.watermark.parse()
                textSize = 9f
                shadow = false
                color = CascadeGeometricColor(konfig.theme.text.argb)
                position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.END)
                offset = CascadeGeometricOffset(4f, -2f)
            })
        }

        val categories = konfig.features.entries.sortedBy { it.key.order }
        for ((index, entry) in categories.withIndex()) {
            val column = index % 5
            val row = index / 5
            val x0 = 25f + column * 164f
            val y0 = 25f + row * 200f
            val panel = KonfigCategoryPanel(konfig, this, entry.key, entry.value, x0, y0) { amount ->
                shift(amount)
            }

            panel.attach(board)
            panels.add(panel)
        }

        val input = field(konfig.theme) {
            position = FixedPositionConstraint(6f, 6f)
            size = FixedSizeConstraint(168f, 12f)
            textSize = 10f
            placeholder = "Search..."

            change { query ->
                filter(query)
            }
        }

        roundedRectangle {
            position = AlignPositionConstraint(PositionAlignment.CENTER, PositionAlignment.END)
            offset = CascadeGeometricOffset(0f, -38f)
            size = FixedSizeConstraint(180f, 24f)
            radius = CascadeGeometricRadius(4.5f)
            color = CascadeGeometricColor(konfig.theme.crust.alpha(0.75f))

            effect(OutlineEffect {
                color = CascadeGeometricColor(konfig.theme.accent.argb)
                width = 1.5f
                inset = true
            })

            on<MouseEvent.Move.Enter> {
                animate(120.milliseconds, EaseOutEasingInterpolator) {
                    ::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.78f))
                }
            }

            on<MouseEvent.Move.Exit> {
                animate(120.milliseconds, EaseOutEasingInterpolator) {
                    ::color to CascadeGeometricColor(konfig.theme.crust.alpha(0.75f))
                }
            }

            on<MouseEvent.Press> {
                if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on

                input.post(MouseEvent.Press(x, y, button, input))
                cancel()
            }

            adopt(input)
            attach(board)
        }

        val links = konfig.links
        val count = links.size
        if (count > 0) {
            val start = -(count * 86f + (count - 1) * 8f) / 2f + 43f

            for ((index, entry) in links.withIndex()) {
                link(board, entry.first, entry.second, start + index * 94f)
            }
        }

        if (KonfigRegistry.all.size > 1) {
            KonfigModSwitcher(konfig).attach(board)
        }

        popup.close()
        popup.attach(scene)
        hide()
        tooltip.attach(scene)
        scene.layout()
    }

    private fun filter(query: String) {
        for (panel in panels) {
            panel.filter(query)
        }

        scene.dirty()
    }

    private fun link(board: ContainerPrimitive, label: String, url: String, x0: Float) {
        roundedRectangle {
            position = AlignPositionConstraint(PositionAlignment.CENTER, PositionAlignment.END)
            offset = CascadeGeometricOffset(x0, -10f)
            size = FixedSizeConstraint(86f, 24f)
            radius = CascadeGeometricRadius(4.5f)
            color = CascadeGeometricColor(konfig.theme.crust.alpha(0.75f))

            effect(OutlineEffect {
                color = CascadeGeometricColor(konfig.theme.accent.argb)
                width = 1.5f
                inset = true
            })

            adopt(text {
                wrapper = CascadeTextWrapper
                text = label.parse()
                textSize = 10f
                shadow = false
                color = CascadeGeometricColor(konfig.theme.text.argb)
                position = CenterPositionConstraint()
                offset = CascadeGeometricOffset(0f, -0.5f)
            })

            on<MouseEvent.Move.Enter> {
                animate(120.milliseconds, EaseOutEasingInterpolator) {
                    ::color to CascadeGeometricColor(konfig.theme.surface0.alpha(0.78f))
                }
            }

            on<MouseEvent.Move.Exit> {
                animate(120.milliseconds, EaseOutEasingInterpolator) {
                    ::color to CascadeGeometricColor(konfig.theme.crust.alpha(0.75f))
                }
            }

            on<MouseEvent.Press> {
                if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on

                MinecraftClient.url(url)
                cancel()
            }

            attach(board)
        }
    }

    private fun shift(amount: Double) {
        val delta = amount.toFloat() * 12f
        val left = panels.minOfOrNull { it.x0 } ?: 0f
        val right = panels.maxOfOrNull { it.x0 + 150f } ?: 0f

        if (delta > 0f && left >= 25f) return
        if (delta < 0f && right <= scene.width - 25f) return

        for (panel in panels) panel.shift(delta)
        scene.dirty()
    }
}
