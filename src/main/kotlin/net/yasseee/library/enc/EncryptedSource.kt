package net.yasseee.library.enc

import dev.whyoleg.cryptography.DelicateCryptographyApi
import dev.whyoleg.cryptography.algorithms.AES
import net.yasseee.library.enc.YencFormat.IV_SIZE
import net.yasseee.library.util.toByteArray
import net.yasseee.library.util.toUShort
import okio.Buffer
import okio.FileSystem
import okio.ForwardingSource
import okio.Path

class EncryptedSource(
    file: Path,
    key: net.yasseee.library.security.AES.Key,
    system: FileSystem = FileSystem.SYSTEM
) : ForwardingSource(system.source(file)) {

    private val key = YencFormat.algorithm.keyDecoder()
        .decodeFromByteArrayBlocking(AES.Key.Format.RAW, key.bytes())
    private var iv: ByteArray = ByteArray(IV_SIZE)


    private var chunkIndex: UShort = 0u
    private var totalBytes: UInt = 0u
    private var footerRead = false

    private var outBuffer = Buffer()

    private var closed = false

    init {
        validateHeader()
        totalBytes += 18u
    }

    override fun read(sink: Buffer, byteCount: Long): Long {
        require(!closed) { "Source is closed" }
        require(byteCount >= 0L) { "Invalid byte count" }
        readNextBlock(byteCount)

        return outBuffer.read(sink, byteCount)
    }

    /*private fun readNextBlock(byteCount: Long) {
        while (outBuffer.size < byteCount) {
            val chunkBytes = read(2).toUShort()

            if (chunkBytes == 0.toUShort()) {
                readFooter()
                println("FOOTER: $chunkBytes")
                break
            } else {
                readChunk(chunkBytes)
            }
        }
    }*/
    private fun readNextBlock(byteCount: Long) {
        while (outBuffer.size < byteCount && !footerRead) {
            val chunkBytes = read(2).toUShort()

            if (chunkBytes == 0.toUShort()) {
                readFooter()
                break
            }

            readChunk(chunkBytes)
        }
    }

    private fun readChunk(chunkBytes: UShort) {
        val encryptedBytes = read(chunkBytes.toLong())
        val decoded = decode(encryptedBytes)

        outBuffer.write(decoded)

        chunkIndex++
        totalBytes += decoded.size.toUInt()
    }

    private fun readFooter() {
        footerRead = true
        require(read(4) contentEquals YencFormat.END.encodeToByteArray()) {
            "File has invalid footer"
        }
    }

    private fun validateHeader() {

        // MAGIC
        require(read(4) contentEquals YencFormat.MAGIC.encodeToByteArray()) {
            "File is not in YENC format."
        }
        // VERSION
        require(read(1) contentEquals YencFormat.VERSION.toByteArray()) {
            "Invalid or outdated version."
        }
        read(1)
        // NONCE / IV
        this.iv = read(12)
    }

    private fun read(byteCount: Long): ByteArray {
        require(byteCount >= 0) { "Invalid byte count" }
        val buffer = Buffer()
        delegate.read(buffer, byteCount)
        return buffer.readByteArray()
    }

    @OptIn(DelicateCryptographyApi::class)
    private fun decode(bytes: ByteArray): ByteArray {

        val derivedIv = YencFormat.deriveIv(iv, chunkIndex)
        println("Derived IV: ${derivedIv.toHexString()}")
        println("Chunk: $chunkIndex")
        return key.cipher().decryptWithIvBlocking(
            derivedIv, bytes
        )
    }


}