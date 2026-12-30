package foo.starred.konfig.data.impl

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.konfig.data.base.IKonfigElementData

data class KonfigKeybindElementData(
    val default: InputConstants.Key,
    override val name: String,
    override val key: String,
    override val parent: String? = null,
    override val description: String? = null
) : IKonfigElementData {
    override fun with(key: String, parent: String?, description: String?): KonfigKeybindElementData {
        return copy(key = key, parent = parent, description = description)
    }
}
