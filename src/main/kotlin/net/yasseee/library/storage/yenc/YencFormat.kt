package net.yasseee.library.storage.yenc

import net.yasseee.library.security.Integrity
import net.yasseee.library.util.toByteArray

object YencFormat {

    //region HEADER

    const val MAGIC = "YENC"

    const val VERSION: Short = 1

    fun header(iv: ByteArray) =
        MAGIC.encodeToByteArray() + VERSION.toByteArray() + iv

    //endregion

    //region FOOTER

    const val END = "YEND"

    fun footer(chunks: UShort, bytes: UInt) =
        END.encodeToByteArray() + chunks.toByteArray() + bytes.toByteArray()

    const val IV_SIZE = 12

    const val HEADER_SIZE = 18



}