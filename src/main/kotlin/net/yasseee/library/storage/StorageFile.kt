package net.yasseee.library.storage

import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import okio.buffer

object StorageFile {

    fun write(path: Path, data: ByteArray, system: FileSystem = FileSystem.SYSTEM) {
        createDir(path, system)
        system.sink(path).buffer().use { sink ->
            sink.write(data, 0, data.size)
        }
    }
    fun writeUtf8(path: Path, data: String, system: FileSystem = FileSystem.SYSTEM) {
        write(path, data.encodeToByteArray(), system)
    }

    fun read(path: Path, system: FileSystem = FileSystem.SYSTEM): ByteArray =
        system.read(path) { readByteArray() }
    fun readUtf8(path: Path, system: FileSystem = FileSystem.SYSTEM) =
        read(path, system).decodeToString()

    fun createDir(path: Path, system: FileSystem = FileSystem.SYSTEM) {
        path.parent?.let { system.createDirectories(it) }
    }
    fun createDir(path: String, system: FileSystem = FileSystem.SYSTEM): Path {
        val path = path.toPath()
        createDir(path, system)
        return path
    }

    fun exists(path: Path, system: FileSystem = FileSystem.SYSTEM) =
        system.exists(path)
    fun isFile(path: Path, system: FileSystem = FileSystem.SYSTEM) =
        system.metadataOrNull(path)?.isRegularFile == true
}