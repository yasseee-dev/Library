package net.yasseee.library.storage

import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import okio.buffer

object StorageFile {

    @JvmStatic @JvmOverloads
    fun write(path: Path, data: ByteArray, system: FileSystem = FileSystem.SYSTEM) {
        createDir(path, system)
        system.sink(path).buffer().use { sink ->
            sink.write(data, 0, data.size)
        }
    }
    @JvmStatic @JvmOverloads
    fun writeUtf8(path: Path, data: String, system: FileSystem = FileSystem.SYSTEM) {
        write(path, data.encodeToByteArray(), system)
    }

    @JvmStatic @JvmOverloads
    fun read(path: Path, system: FileSystem = FileSystem.SYSTEM): ByteArray =
        system.read(path) { readByteArray() }
    @JvmStatic @JvmOverloads
    fun readUtf8(path: Path, system: FileSystem = FileSystem.SYSTEM) =
        read(path, system).decodeToString()

    @JvmStatic @JvmOverloads
    fun createDir(path: Path, system: FileSystem = FileSystem.SYSTEM) {
        path.parent?.let { system.createDirectories(it) }
    }
    @JvmStatic @JvmOverloads
    fun createDir(path: String, system: FileSystem = FileSystem.SYSTEM): Path {
        val path = path.toPath()
        createDir(path, system)
        return path
    }

    @JvmStatic @JvmOverloads
    fun delete(path: Path, system: FileSystem = FileSystem.SYSTEM) {
        system.delete(path)
    }

    @JvmStatic @JvmOverloads
    fun exists(path: Path, system: FileSystem = FileSystem.SYSTEM) =
        system.exists(path)
    @JvmStatic @JvmOverloads
    fun isFile(path: Path, system: FileSystem = FileSystem.SYSTEM) =
        system.metadataOrNull(path)?.isRegularFile == true
    @JvmStatic @JvmOverloads
    fun list(path: Path, system: FileSystem = FileSystem.SYSTEM) =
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