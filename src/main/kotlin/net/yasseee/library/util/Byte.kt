package net.yasseee.library.util

import kotlin.experimental.and
import kotlin.experimental.inv
import kotlin.experimental.or
import kotlin.experimental.xor

//region BYTES

fun ByteArray.inv(): ByteArray {
    return ByteArray(this.size) { i -> this[i].inv() }
}

infix fun ByteArray.or(other: ByteArray): ByteArray {
    require(this.size == other.size) { "Arrays must have the same size" }
    return ByteArray(this.size) { i -> this[i] or other[i]}
}

infix fun ByteArray.and(other: ByteArray): ByteArray {
    require(this.size == other.size) { "Arrays must have the same size" }
    return ByteArray(this.size) { i -> this[i] and other[i]}
}

infix fun ByteArray.xor(other: ByteArray): ByteArray {
    require(this.size == other.size) { "Arrays must have the same size" }
    return ByteArray(this.size) { i -> this[i] xor other[i]}
}

//endregion

//region TO BYTES

fun Byte.toByteArray() =
    ByteArray(1){this}

fun Short.toByteArray() =
    ByteArray(2) { i -> (this.toInt() shr (8 - i * 8)).toByte() }
fun UShort.toByteArray() =
    ByteArray(2) { i -> (this.toInt() shr (8 - i * 8)).toByte() }

fun Int.toByteArray() =
    ByteArray(4) { i -> (this shr (24 - i * 8)).toByte() }
fun UInt.toByteArray() =
    ByteArray(4) { i -> (this shr (24 - i * 8)).toByte() }

fun Long.toByteArray() =
    ByteArray(8) { i -> (this shr (56 - i * 8)).toByte() }
fun ULong.toByteArray() =
    ByteArray(8) { i -> (this shr (56 - i * 8)).toByte() }

//endregion

fun ByteArray.toUShort(): UShort {
    require(size == 2)
    return ((this[0].toInt() and 0xFF) shl 8 or
            (this[1].toInt() and 0xFF )).toUShort()
}