package foo.starred.konfig.dsl.builder.base

@Suppress("UNCHECKED_CAST")
abstract class AbstractKonfigElementBuilder<T : AbstractKonfigElementBuilder<T>>(
    open val parent: String? = null
) {
    var description: String? = null

    fun description(description: String): T {
        this.description = description
        return this as T
    }
}
