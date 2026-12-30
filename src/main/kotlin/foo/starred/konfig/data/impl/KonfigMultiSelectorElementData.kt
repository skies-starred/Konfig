package foo.starred.konfig.data.impl

import foo.starred.konfig.data.base.IKonfigElementData

data class KonfigMultiSelectorElementData(
    val options: List<String>,
    val default: List<Int>,
    override val name: String,
    override val key: String,
    override val parent: String? = null,
    override val description: String? = null
) : IKonfigElementData {
    override fun with(key: String, parent: String?, description: String?): KonfigMultiSelectorElementData {
        return copy(key = key, parent = parent, description = description)
    }
}
