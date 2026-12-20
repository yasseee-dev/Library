package net.yasseee.library.storage

import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import okio.buffer

object StorageFile {

    val System = FileSystem.SYSTEM

    @JvmStatic @JvmOverloads
    fun write(path: Path, data: ByteArray, system: FileSystem = System) {
        createDir(path, system)
        system.sink(path).buffer().use { sink ->
            sink.write(data, 0, data.size)
        }
    }
    @JvmStatic @JvmOverloads
    fun writeString(path: Path, data: String, system: FileSystem = System) {
        write(path, data.encodeToByteArray(), system)
    }

    @JvmStatic @JvmOverloads
    fun read(path: Path, system: FileSystem = System): ByteArray =
        system.read(path) { readByteArray() }
    @JvmStatic @JvmOverloads
    fun readString(path: Path, system: FileSystem = System) =
        read(path, system).decodeToString()

    @JvmStatic @JvmOverloads
    fun createDir(path: Path, system: FileSystem = System) {
        path.parent?.let { system.createDirectories(it) }
    }
    @JvmStatic @JvmOverloads
    fun createDir(path: String, system: FileSystem = System): Path {
        val path = path.toPath()
        createDir(path, system)
        return path
    }

    @JvmStatic @JvmOverloads
    fun delete(path: Path, system: FileSystem = System) {
        system.delete(path)
    }

    @JvmStatic @JvmOverloads
    fun exists(path: Path, system: FileSystem = System) =
        system.exists(path)
    @JvmStatic @JvmOverloads
    fun isFile(path: Path, system: FileSystem = System) =
        system.metadataOrNull(path)?.isRegularFile == true
    @JvmStatic @JvmOverloads
    fun list(path: Path, system: FileSystem = System) =
        system.listOrNull(path)

    @JvmStatic
    fun Path.startsWith(base: Path): Boolean {
        val target = this.normalized()
        val root = base.normalized()
        if(root.segments.size > target.segments.size) return false
        for(i in root.segments.indices) {
            if(target.segments[i] != root.segments[i]) return false
        }
        return true
    }
}