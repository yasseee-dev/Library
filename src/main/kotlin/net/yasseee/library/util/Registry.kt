package net.yasseee.library.util

class Registry<T> : Iterable<T> {

    private val byId = LinkedHashMap<String, T>()
    fun entries() = byId.toMap()

    @Transient
    private var byValue = LinkedHashMap<T, String>()

    @Transient
    var isFrozen = false
    private set

    fun <V : T> register(id: String, value: V): V {
        check(!isFrozen) { "Registry is frozen" }
        require(!byId.containsKey(id)) { "Id duplicated: $id" }
        require(!byValue.containsKey(value)) { "Value duplicated: $value" }

        byId[id] = value
        byValue[value] = id

        return value
    }

    fun <V: T> get(id: String): V {
        @Suppress("UNCHECKED_CAST")
        return byId[id] as V
    }

    fun <V: T> getId(value: V): String {
        return byValue[value] as String
    }

    fun freeze() { isFrozen = true }

    override fun iterator(): Iterator<T> {
        return byId.values.iterator()
    }
}