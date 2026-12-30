package foo.starred.konfig.data.impl

import foo.starred.konfig.data.base.IKonfigElementData

data class KonfigInformationElementData(
    val text: String,
    override val name: String = "Information",
    override val key: String,
    override val parent: String? = null,
    override val description: String? = null
) : IKonfigElementData {
    override fun with(key: String, parent: String?, description: String?): KonfigInformationElementData {
        return copy(key = key, parent = parent, description = description)
    }
}
