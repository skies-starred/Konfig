package foo.starred.konfig.data.base

interface IKonfigElementData {
    val name: String
    val key: String
    val parent: String?
    val description: String?

    fun with(key: String, parent: String?, description: String?): IKonfigElementData
}
