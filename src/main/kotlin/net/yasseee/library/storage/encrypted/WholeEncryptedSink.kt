package net.yasseee.library.storage.encrypted

import net.yasseee.library.security.BaseKey
import okio.Buffer
import okio.FileSystem
import okio.ForwardingSink
import okio.Path

class WholeEncryptedSink(
    file: Path,
    mustCreate: Boolean,
    private val encryptKey: BaseKey,
    private val encrypt: (ByteArray, BaseKey) -> ByteArray,
    system: FileSystem = FileSystem.SYSTEM
) : ForwardingSink(system.sink(file, mustCreate)) {

    private val buffer = Buffer()
    private var isClosed = false

    override fun write(source: Buffer, byteCount: Long) {
        check(!isClosed) { "Sink is closed" }
        buffer.write(source, byteCount)
    }

    override fun flush() {
        check(!isClosed) { "Sink is closed" }
    }

    override fun close() {
        if(isClosed) return
        isClosed = true

        var thrown: Throwable? = null

        try {
            val allBytes = buffer.readByteArray()
            val encryptedBytes = encrypt(allBytes, encryptKey)

            if(encryptedBytes.isNotEmpty()) {
                val outBuffer = Buffer().write(encryptedBytes)
                delegate.write(outBuffer, outBuffer.size)
            }
            delegate.flush()
        } catch (t: Throwable) {
            thrown = t
        } finally {
            try {
                super.close()
            } catch (closeException: Throwable) {
                if(thrown == null) thrown = closeException
                else thrown.addSuppressed(closeException)
            }
            if(thrown != null) throw thrown
        }
    }

}