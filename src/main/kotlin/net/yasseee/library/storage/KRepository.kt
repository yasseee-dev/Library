package net.yasseee.library.storage

import net.yasseee.library.storage.adapters.Adapter
import okio.FileSystem
import okio.IOException
import okio.Path

class KRepository<T>(
    directory: String = "data",
    val type: Class<T>,
    val system: FileSystem = FileSystem.SYSTEM,
    vararg adapters: Adapter<*>
) : KStorage<T> {

    init {

    }

    override fun path(): Path {
        TODO("Not yet implemented")
    }

    override fun system() = system

    override fun load(key: String): T? {
        TODO("Not yet implemented")
    }

    override fun save(key: String, value: T): IOException {
        TODO("Not yet implemented")
    }
}