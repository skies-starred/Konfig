package foo.starred.konfig.data.impl

import foo.starred.konfig.data.base.IKonfigElementData

data class KonfigGroupElementData(
    val collapsed: Boolean = true,
    override val name: String,
    override val key: String,
    override val parent: String? = null,
    override val description: String? = null
) : IKonfigElementData {
    override fun with(key: String, parent: String?, description: String?): KonfigGroupElementData {
        return copy(key = key, parent = parent, description = description)
    }
}
