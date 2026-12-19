import net.yasseee.library.security.*
import net.yasseee.library.security.Security
import net.yasseee.library.storage.StorageFile
import okio.Path.Companion.toPath
import kotlin.io.encoding.Base64

fun main(args: Array<String>) {
    val sec = Security()

    val keyPath = "..test".toPath() / "keys" / "newKey.key"
    val path = "data".toPath() / "kotlin" / "msg.txt"

    val keyPair = RSA.generateKeyPair()
    val pvtKey = keyPair.getPrivateKey()
    val pbcKey = keyPair.getPublicKey()

    val msg = "Testing RSA asymmetric encryption with the abstraction layer."
    val encrypted = RSA.encode(msg, pbcKey)
    println(encrypted)
    val decrypted = RSA.decode(encrypted, pvtKey)
    println(pbcKey.bytes().size)
    println(pvtKey.bytes().size)
    println(encrypted.length)
    println(msg == decrypted)

}