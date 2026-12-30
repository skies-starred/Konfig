package foo.starred.konfig.data.impl

import foo.starred.konfig.data.base.IKonfigElementData
import foo.starred.konfig.dsl.builder.impl.config.KonfigMainBuilder
import foo.starred.konfig.dsl.builder.impl.hud.KonfigHudBuilder
import foo.starred.konfig.hud.data.element.HudElementCoordinateData

data class KonfigHudElementData(
    val default: Boolean,
    val coordinate: HudElementCoordinateData,
    val hud: KonfigHudBuilder,
    val config: KonfigMainBuilder,
    override val name: String,
    override val key: String,
    override val parent: String? = null,
    override val description: String? = null
) : IKonfigElementData {
    override fun with(key: String, parent: String?, description: String?): KonfigHudElementData {
        return copy(key = key, parent = parent, description = description)
    }
}
