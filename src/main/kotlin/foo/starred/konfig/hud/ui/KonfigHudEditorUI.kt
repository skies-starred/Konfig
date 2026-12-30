package foo.starred.konfig.hud.ui

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.hud.data.editor.HudEditorRuntimeCoordinateData
import foo.starred.konfig.hud.data.editor.HudEditorRuntimeRenderData
import foo.starred.konfig.hud.data.element.HudElement
import foo.starred.kontext.abstraction.input.impl.MouseInputState
import foo.starred.kontext.abstraction.text.measurer.MinecraftFontMeasurer
import foo.starred.kontext.abstraction.text.renderer.MinecraftFontRenderer
import foo.starred.kontext.api.format.extension.component.literal
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import kotlin.math.roundToInt

class KonfigHudEditorUI(
    private val konfig: AbstractKonfig
) : Screen("HUD Editor [${konfig.name}]".literal()) {
    private val runtime = HudEditorRuntimeRenderData()
    private val coordinate = HudEditorRuntimeCoordinateData()
    private var dragging: HudElement? = null
    private val help = Help()

    private val _act: List<HudElement>
        get() = konfig.hud.elements.values.sortedBy { it.config.name }

    private val active: HudElement?
        get() = dragging ?: _act.filter { it.render0 }.asReversed().firstOrNull { it.hovered(coordinate.x, coordinate.y) }

    //~ if >= 26.4 'graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float' -> 'graphics: GuiGraphicsExtractor'
    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        val renderer = konfig.hud
        renderer.compute()
        renderer.constrain()

        val x = MouseInputState.Position.Scaled.x / renderer.scale
        val y = MouseInputState.Position.Scaled.y / renderer.scale
        val x1 = x - coordinate.x
        val y1 = y - coordinate.y

        coordinate.x = x
        coordinate.y = y

        dragging?.apply {
            val offsetX = x - this@KonfigHudEditorUI.coordinate.x0
            val offsetY = y - this@KonfigHudEditorUI.coordinate.y0

            if (this@KonfigHudEditorUI.runtime.snap) {
                val padding = 4f * coordinate.scale

                coordinate.x = (((offsetX - padding) / 8f).roundToInt() * 8f) + padding
                coordinate.y = (((offsetY - padding) / 8f).roundToInt() * 8f) + padding
                return@apply
            }

            coordinate.x = offsetX
            coordinate.y = offsetY
        }

        graphics.pose().pushMatrix()
        graphics.pose().scale(renderer.scale)
        graphics.fill(0, 0, renderer.width.toInt(), renderer.height.toInt(), konfig.theme.accent.alpha(0.1f))

        if (runtime.grid) {
            val color = konfig.theme.surface0.alpha(0.35f)
            val width = renderer.width.toInt()
            val height = renderer.height.toInt()

            var x2 = 0
            while (x2 <= width) {
                graphics.fill(x2, 0, x2 + 1, height, color)
                x2 += 8
            }

            var y2 = 0
            while (y2 <= height) {
                graphics.fill(0, y2, width, y2 + 1, color)
                y2 += 8
            }
        }

        for (element in _act.filter { it.render0 }) {
            graphics.pose().pushMatrix()
            graphics.pose().translate(element.coordinate.x, element.coordinate.y)
            graphics.pose().scale(element.coordinate.scale, element.coordinate.scale)

            graphics.fill(-4, -4, element.coordinate.width.toInt() + 4, element.coordinate.height.toInt() + 4, konfig.theme.base.alpha(0.5f))
            graphics.outline(-4, -4, element.coordinate.width.toInt() + 8, element.coordinate.height.toInt() + 8, konfig.theme.text.argb)

            graphics.pose().pushMatrix()
            element.preview(graphics)
            graphics.pose().popMatrix()

            graphics.pose().popMatrix()
        }

        active?.let { element ->
            val text = element.config.name
            val width = MinecraftFontMeasurer.width(text)
            val height = MinecraftFontMeasurer.height

            graphics.pose().pushMatrix()
            graphics.pose().translate(coordinate.x + 12, coordinate.y - height / 2)

            graphics.fill(-6, -6, width + 6, height + 6, konfig.theme.base.alpha(0.8f))
            graphics.outline(-6, -6, width + 12, height + 12, konfig.theme.text.argb)
            MinecraftFontRenderer.extract(graphics, text, 0, 0, false, konfig.theme.text.argb)
            graphics.pose().popMatrix()
        }

        help.render(graphics, x1, y1)
        graphics.pose().popMatrix()

        //~ if >= 26.4 'graphics, mouseX, mouseY, delta' -> 'graphics'
        super.extractRenderState(graphics, mouseX, mouseY, delta)
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        if (help.hovered(coordinate.x, coordinate.y)) {
            help.dragging = true
            return true
        }

        val hovered = active ?: return super.mouseClicked(event, doubleClick)
        dragging = hovered
        coordinate.x0 = coordinate.x - hovered.coordinate.x
        coordinate.y0 = coordinate.y - hovered.coordinate.y
        return true
    }

    override fun mouseReleased(event: MouseButtonEvent): Boolean {
        dragging = null
        help.dragging = false
        return false
    }

    override fun mouseScrolled(x: Double, y: Double, scrollX: Double, scrollY: Double): Boolean {
        val hovered = active ?: return super.mouseScrolled(x, y, scrollX, scrollY)

        val scaleDelta = if (scrollY > 0) 0.1f else -0.1f
        hovered.coordinate.scale = (hovered.coordinate.scale + scaleDelta).coerceIn(0.2f, 5.0f)
        return true
    }

    override fun keyPressed(event: KeyEvent): Boolean {
        if (event.key() == InputConstants.KEY_G) {
            if ((event.modifiers() and InputConstants.MOD_CONTROL) != 0) runtime.snap = !runtime.snap
            else runtime.grid = !runtime.grid

            return true
        }

        val step = if ((event.modifiers() and InputConstants.MOD_SHIFT) != 0) 8f else 1f
        val renderer = konfig.hud

        when (event.key()) {
            InputConstants.KEY_H -> {
                val element = active ?: return false
                element.coordinate.x = (renderer.width - element.coordinate.width * element.coordinate.scale) / 2f
                return true
            }

            InputConstants.KEY_V -> {
                val element = active ?: return false
                element.coordinate.y = (renderer.height - element.coordinate.height * element.coordinate.scale) / 2f
                return true
            }

            InputConstants.KEY_LEFT -> {
                val element = active ?: return false
                element.coordinate.x -= step
                return true
            }

            InputConstants.KEY_RIGHT -> {
                val element = active ?: return false
                element.coordinate.x += step
                return true
            }

            InputConstants.KEY_UP -> {
                val element = active ?: return false
                element.coordinate.y -= step
                return true
            }

            InputConstants.KEY_DOWN -> {
                val element = active ?: return false
                element.coordinate.y += step
                return true
            }

            InputConstants.KEY_R -> {
                val ctrl = (event.modifiers() and InputConstants.MOD_CONTROL) != 0
                val shift = (event.modifiers() and InputConstants.MOD_SHIFT) != 0

                if (ctrl && shift) {
                    for ((coordinate) in renderer.elements.values) {
                        coordinate.x = 20f
                        coordinate.y = 20f
                        coordinate.scale = 1f
                    }

                    return true
                }

                val element = active ?: return false
                element.coordinate.x = 20f
                element.coordinate.y = 20f
                element.coordinate.scale = 1f
                return true
            }
        }

        return super.keyPressed(event)
    }

    override fun onClose() {
        super.onClose()
        konfig.hud.save()
    }

    override fun isPauseScreen(): Boolean {
        return false
    }

    private inner class Help {
        private val lines = listOf(
            { false to "Arrow keys to move, shift maybe" },
            { false to "H = center horizontally" },
            { false to "V = center vertically" },
            { false to "R = reset" },
            { false to "Ctrl + Shift + R = reset all" },
            { runtime.grid to "G = toggle grid" },
            { runtime.snap to "Ctrl + G = toggle snap to grid" },
        )

        private var width = 0
        private var height = 0

        var dragging = false
        var t0 = 0
        var x = 400f
        var y = 400f

        init {
            fn()
        }

        fun hovered(x: Float, y: Float): Boolean {
            return x >= this.x - 4f && x <= this.x + width + 4f && y >= this.y - 4f && y <= this.y + height + 4f
        }

        fun render(graphics: GuiGraphicsExtractor, x0: Float, y0: Float) {
            if (width == 0 || height == 0) fn()

            if (dragging) {
                x += x0
                y += y0
            }

            graphics.pose().pushMatrix()
            graphics.pose().translate(x, y)

            graphics.fill(-4, -4, width + 4, height + 4, konfig.theme.base.alpha(0.6f))
            graphics.outline(-4, -4, width + 8, height + 8, konfig.theme.accent.argb)

            var y1 = 0
            for (entry in lines) {
                val (enabled, text) = entry()

                MinecraftFontRenderer.extract(graphics, "•", 0, y1, false, if (enabled) konfig.theme.positive.argb else konfig.theme.negative.argb)
                MinecraftFontRenderer.extract(graphics, text, t0, y1, false, konfig.theme.text.argb)

                y1 += MinecraftFontMeasurer.height
            }

            graphics.pose().popMatrix()
        }

        private fun fn() {
            var width0 = 0
            var height0 = 0

            t0 = MinecraftFontMeasurer.width("• ")

            for (line in lines) {
                width0 = width0.coerceAtLeast(MinecraftFontMeasurer.width(line().second) + t0)
                height0 += MinecraftFontMeasurer.height
            }

            width = width0
            height = height0
        }
    }
}
