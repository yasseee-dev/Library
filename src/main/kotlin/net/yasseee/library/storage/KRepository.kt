package net.yasseee.library.storage

import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import net.yasseee.library.storage.adapters.Adapter
import net.yasseee.library.storage.core.Storage
import net.yasseee.library.storage.core.StorageUtils
import okio.FileSystem
import okio.Path

class KRepository<T>(
    directory: String = "data",
    val type: Class<T>,
    val system: FileSystem = FileSystem.SYSTEM,
    vararg adapters: Adapter<*>
) : Storage<T> {

    private val adapter: JsonAdapter<T>

    private val path: Path = StorageFile.createDir(directory)
    override fun path() = path

    override fun system() = system

    init {
        val builder = Moshi.Builder()
        StorageUtils.resolveAdapters(builder, adapters)
        this.adapter = builder.build().adapter(type)
    }

    override fun load(key: String): T? {
        val file = resolve(path, key)
        if(!StorageFile.exists(file)) return null
        val json = StorageFile.readString(file)
        return adapter.fromJson(json)
    }

    override fun save(key: String, value: T) {
        val json = adapter.indent(" ").toJson(value)
        val file = resolve(path, key)
        StorageFile.writeString(file, json, system)
    }
}