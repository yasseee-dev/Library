
import net.yasseee.library.math.*
import net.yasseee.library.security.AES
import net.yasseee.library.security.KeyFile
import net.yasseee.library.security.RSA
import net.yasseee.library.security.Security
import net.yasseee.library.security.resolvePrivateKey
import net.yasseee.library.security.resolvePublicKey
import net.yasseee.library.storage.EncryptedFileSystem
import net.yasseee.library.storage.EncryptedRepository
import net.yasseee.library.storage.StorageFile
import okio.FileSystem
import okio.Path.Companion.toPath
import org.intellij.lang.annotations.Language

fun main() {

    val publicPath = "..test/keys/public.key".toPath()
    val privatePath = "..test/keys/private.key".toPath()

    val public = KeyFile.load(publicPath).resolvePublicKey()
    val private = KeyFile.load(privatePath).resolvePrivateKey()

    val system = EncryptedFileSystem(
        encryptKey = public,
        decryptKey = private,
        onEncrypt = { bytes, key ->
            RSA.encrypt(bytes, key as RSA.PublicKey)
        },
        onDecrypt = { bytes, key ->
            RSA.decrypt(bytes, key as RSA.PrivateKey)
        }
    )
    val path = "data/rsa_test.enc".toPath()
    val msg = "Hello World!"
    println(StorageFile.readString(path, system))

}