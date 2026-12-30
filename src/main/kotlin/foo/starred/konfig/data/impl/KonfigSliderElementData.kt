package foo.starred.konfig.data.impl

import foo.starred.konfig.data.base.IKonfigElementData

data class KonfigSliderElementData(
    val min: Double,
    val max: Double,
    val default: Double,
    val double: Boolean,
    val unit: String,
    override val name: String,
    override val key: String,
    override val parent: String? = null,
    override val description: String? = null
) : IKonfigElementData {
    override fun with(key: String, parent: String?, description: String?): KonfigSliderElementData {
        return copy(key = key, parent = parent, description = description)
    }
}
