package foo.starred.konfig.dsl.category.base

interface IKonfigCategory {
    val display: String

    val order: Int
        get() = (this as? Enum<*>)?.ordinal ?: 0
}
