package foo.starred.konfig.data.impl

import foo.starred.konfig.data.base.IKonfigElementData

data class KonfigTextInputElementData(
    val default: String,
    val placeholder: String,
    val max: Int,
    override val name: String,
    override val key: String,
    override val parent: String? = null,
    override val description: String? = null
) : IKonfigElementData {
    override fun with(key: String, parent: String?, description: String?): KonfigTextInputElementData {
        return copy(key = key, parent = parent, description = description)
    }
}
