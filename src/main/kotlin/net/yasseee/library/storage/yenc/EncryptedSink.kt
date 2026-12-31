package net.yasseee.library.storage.yenc

import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.DelicateCryptographyApi
import dev.whyoleg.cryptography.algorithms.AES
import dev.whyoleg.cryptography.random.CryptographyRandom
import net.yasseee.library.security.Integrity
import net.yasseee.library.util.toByteArray
import net.yasseee.library.util.xor
import okio.Buffer
import okio.FileSystem
import okio.ForwardingSink
import okio.Path

class EncryptedSink(
    file: Path,
    mustCreate: Boolean,
    key: net.yasseee.library.security.AES.Key,
    system: FileSystem = FileSystem.SYSTEM,
) : ForwardingSink(system.sink(file, mustCreate)) {

    private companion object {
        const val CHUNK_SIZE = 32_751L
        val algorithm = CryptographyProvider.Default.get(AES.GCM)
    }

    private val key = algorithm.keyDecoder()
        .decodeFromByteArrayBlocking(AES.Key.Format.RAW, key.bytes())

    private val iv = CryptographyRandom.nextBytes(12)
    private val integrity = Integrity(key.bytes())


    private var chunkIndex: UShort = 0u
    private var bytes: UInt = 0u

    private val buffer = Buffer().write(YencFormat.header(iv))
    private var isClosed = false

    @OptIn(DelicateCryptographyApi::class)
    override fun write(source: Buffer, byteCount: Long) {
        check(!isClosed) { "Sink is closed" }
        require(byteCount >= 0L)

        encryptChunks(source, byteCount)
    }

    override fun flush() {
        check(!isClosed) { "Sink is closed" }
        delegate.write(buffer, buffer.size)
        delegate.flush()
    }

    override fun close() {
        if(isClosed) return
        isClosed = true

        var thrown: Throwable? = null

        try {
            buffer.write(YencFormat.footer(
                chunks = chunkIndex,
                bytes = bytes,
            ))
            delegate.write(buffer, buffer.size)
            delegate.flush()
        } catch (t: Throwable) {
            thrown = t
        }

        try {
            super.close()
        } catch (t: Throwable) {
            if(thrown == null) thrown = t
            else thrown.addSuppressed(t)
        }

        if(thrown != null) throw thrown
    }

    private fun deriveIv(): ByteArray {
        val toXor = iv.copyOfRange(9, 11)
        val xored = toXor xor chunkIndex.toByteArray()
        return iv.copyOfRange(0, 3) + xored
    }

    @OptIn(DelicateCryptographyApi::class)
    private fun encryptChunks(source: Buffer, byteCount: Long) {
        var remaining = byteCount

        while (remaining > 0L) {
            val size = minOf(remaining, CHUNK_SIZE)
            val plaintext = source.readByteArray(size)

            val encrypted = key.cipher().encryptWithIvBlocking(
                deriveIv(),
                plaintext
            )

            buffer.writeShort(encrypted.size)
            buffer.write(encrypted)

            chunkIndex++
            bytes += encrypted.size.toUInt()

            remaining -= size
        }
    }

}