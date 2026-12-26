package net.yasseee.library.storage

import net.yasseee.library.security.AES
import net.yasseee.library.security.Key

import okio.FileSystem
import okio.ForwardingFileSystem
import okio.Path
import okio.Sink
import okio.Source

class EncryptedFileSystem(
    private val encryptKey: Key,
    private val decryptKey: Key,
    private val onEncrypt: (ByteArray, Key) -> ByteArray,
    private val onDecrypt: (ByteArray, Key) -> ByteArray,
    private val system: FileSystem = FileSystem.SYSTEM
) : ForwardingFileSystem(system) {

    constructor(key: AES.AesKey, system: FileSystem = FileSystem.SYSTEM) :
            this(
                encryptKey = key,
                decryptKey = key,
                onEncrypt = { bytes, key ->
                    AES.encrypt(bytes, key as AES.AesKey)
                },
                onDecrypt = { bytes, key ->
                    AES.decrypt(bytes, key as AES.AesKey)
                },
                system = system
            )

    override fun source(file: Path): Source {
        return EncryptedSource(
            file = file,
            decryptKey = decryptKey,
            decrypt = onDecrypt,
            system = system
        )
    }

    override fun sink(file: Path, mustCreate: Boolean): Sink {
        return EncryptedSink(
            file = file,
            encryptKey = encryptKey,
            encrypt = onEncrypt,
            mustCreate = mustCreate,
            system = system
        )
    }

}