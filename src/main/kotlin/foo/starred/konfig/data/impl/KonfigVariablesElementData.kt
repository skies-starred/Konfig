package foo.starred.konfig.data.impl

import foo.starred.konfig.data.base.IKonfigElementData

data class KonfigVariablesElementData(
    val tokens: List<String>,
    override val name: String = "Variables",
    override val key: String,
    override val parent: String? = null,
    override val description: String? = null
) : IKonfigElementData {
    override fun with(key: String, parent: String?, description: String?): KonfigVariablesElementData {
        return copy(key = key, parent = parent, description = description)
    }
}
