package net.yasseee.library.storage.encrypted

import net.yasseee.library.security.BaseKey
import okio.Buffer
import okio.FileSystem
import okio.ForwardingSource
import okio.Path
import okio.buffer

class WholeEncryptedSource(
    file: Path,
    private val decryptKey: BaseKey,
    private val decrypt: (ByteArray, BaseKey) -> ByteArray,
    system: FileSystem = FileSystem.SYSTEM
) : ForwardingSource(system.source(file)) {

    private var outputBuffer: Buffer? = null
    private var closed = false

    override fun read(sink: Buffer, byteCount: Long): Long {
        require(byteCount >= 0L) { "Byte count < 0: $byteCount" }
        check(!closed) { "Source is closed" }
        if(byteCount == 0L) return 0L

        val buffer = outputBuffer ?: Buffer().also { staging ->
            val allInputBytes = delegate.buffer().readByteArray()
            val allDecryptedBytes = decrypt(allInputBytes, decryptKey)

            staging.write(allDecryptedBytes)
            outputBuffer = staging
        }

        if(buffer.exhausted()) return -1L

        return buffer.read(sink, byteCount)
    }

    override fun close() {
        if(!closed) {
            closed = true
            outputBuffer?.clear()
            outputBuffer = null
            super.close()
        }
    }
}