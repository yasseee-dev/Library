package net.yasseee.library.storage.encrypted

import net.yasseee.library.security.AES
import net.yasseee.library.security.BaseKey

import okio.FileSystem
import okio.ForwardingFileSystem
import okio.Path
import okio.Sink
import okio.Source

class WholeEncryptedFileSystem(
    private val encryptKey: BaseKey,
    private val decryptKey: BaseKey,
    private val onEncrypt: (ByteArray, BaseKey) -> ByteArray,
    private val onDecrypt: (ByteArray, BaseKey) -> ByteArray,
    private val system: FileSystem = SYSTEM
) : ForwardingFileSystem(system) {

    constructor(key: AES.Key, system: FileSystem = SYSTEM) :
            this(
                encryptKey = key,
                decryptKey = key,
                onEncrypt = { bytes, key ->
                    AES.encrypt(bytes, key as AES.Key)
                },
                onDecrypt = { bytes, key ->
                    AES.decrypt(bytes, key as AES.Key)
                },
                system = system
            )

    override fun source(file: Path): Source {
        return WholeEncryptedSource(
            file = file,
            decryptKey = decryptKey,
            decrypt = onDecrypt,
            system = system
        )
    }

    override fun sink(file: Path, mustCreate: Boolean): Sink {
        return WholeEncryptedSink(
            file = file,
            encryptKey = encryptKey,
            encrypt = onEncrypt,
            mustCreate = mustCreate,
            system = system
        )
    }

}