package net.yasseee.library.enc

import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.algorithms.AES
import net.yasseee.library.util.toByteArray
import net.yasseee.library.util.xor

object YencFormat {

    const val CHUNK_SIZE = 32_751L
    val algorithm = CryptographyProvider.Default.get(AES.GCM)

    //region HEADER
    const val MAGIC = "YENC"

    const val VERSION: Byte = 1

    fun header(iv: ByteArray) =
        MAGIC.encodeToByteArray() + VERSION.toByteArray() + 0.toByte().toByteArray() + iv

    //endregion

    //region FOOTER

    const val END = "YEND"

    fun footer(chunks: UShort, bytes: UInt) =
        0.toShort().toByteArray() + END.encodeToByteArray() + chunks.toByteArray() + bytes.toByteArray()

    //endregion

    const val IV_SIZE = 12

    const val HEADER_SIZE = 18

    internal fun deriveIv(iv: ByteArray, chunkIndex: UShort): ByteArray {
        val toXor = iv.copyOfRange(9, 11)
        val xor = toXor xor chunkIndex.toByteArray()
        return iv.copyOfRange(0, 9) + xor
    }

}