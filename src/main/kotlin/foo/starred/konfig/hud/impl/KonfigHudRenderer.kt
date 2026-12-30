package foo.starred.konfig.hud.impl

import foo.starred.cascade.graphics.geometry.CascadeGeometricResolution
import foo.starred.konfig.config.AbstractKonfig
import foo.starred.konfig.hud.data.element.HudElement
import foo.starred.kontext.abstraction.client.extension.client
import foo.starred.kontext.abstraction.gui.MinecraftGui
import net.minecraft.client.gui.GuiGraphicsExtractor

class KonfigHudRenderer(
    private val konfig: AbstractKonfig
) {
    private var _width = -1
    private var _height = -1

    val resolution = CascadeGeometricResolution.FHD.of(2f)
    val elements = mutableMapOf<String, HudElement>()

    var scale = 1f
        private set

    var width = 960f
        private set

    var height = 540f
        private set

    fun render(graphics: GuiGraphicsExtractor) {
        if (elements.isEmpty()) return
        if (MinecraftGui.screen === konfig.editor) return
        if (MinecraftGui.hidden) return

        compute()

        graphics.pose().pushMatrix()
        graphics.pose().scale(scale)

        for (element in elements.values) {
            if (!element.render1) continue

            graphics.pose().pushMatrix()
            graphics.pose().translate(element.coordinate.x, element.coordinate.y)
            graphics.pose().scale(element.coordinate.scale)

            graphics.pose().pushMatrix()
            element.render(graphics)
            graphics.pose().popMatrix()

            graphics.pose().popMatrix()
        }

        graphics.pose().popMatrix()
    }

    fun constrain() {
        for ((_, element) in elements) {
            element.config.constrain()
        }
    }

    fun compute() {
        val window = client.window
        val width1 = window.guiScaledWidth
        val height1 = window.guiScaledHeight
        if (width1 == _width && height1 == _height) return

        _width = width1
        _height = height1

        CascadeGeometricResolution.compute(resolution, width1, height1) { scale1, width1, height1 ->
            scale = scale1
            width = width1
            height = height1
        }
    }

    fun save() {
        for ((id, element) in elements) {
            konfig.values["$id.x"] = element.coordinate.x
            konfig.values["$id.y"] = element.coordinate.y
            konfig.values["$id.scale"] = element.coordinate.scale
        }

        konfig.save(true)
    }
}
