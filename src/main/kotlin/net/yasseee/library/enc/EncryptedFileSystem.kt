package net.yasseee.library.enc

import net.yasseee.library.security.AES
import okio.FileSystem
import okio.ForwardingFileSystem
import okio.Path
import okio.Sink
import okio.Source

class EncryptedFileSystem(
    private val key: AES.Key,
    val system: FileSystem = SYSTEM,
) : ForwardingFileSystem(system) {

    override fun source(file: Path): Source {
        return EncryptedSource(
            file = file,
            key = key,
            system = system,
        )
    }

    override fun sink(file: Path, mustCreate: Boolean): Sink {
        return EncryptedSink(
            file = file,
            key = key,
            mustCreate = mustCreate,
            system = system,
        )
    }

}