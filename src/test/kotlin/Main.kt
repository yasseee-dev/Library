
import net.yasseee.library.security.AES
import net.yasseee.library.security.Security
import net.yasseee.library.storage.StorageFile
import net.yasseee.library.enc.EncryptedFileSystem
import net.yasseee.library.enc.EncryptedSink
import net.yasseee.library.math.Point
import net.yasseee.library.storage.EncryptedRepository
import net.yasseee.library.storage.Repository
import okio.Path.Companion.toPath
import okio.buffer

fun main() {

    val key = AES.resolveKey(Security().deriveKeyWithPbkdf2(
        "test",
        ByteArray(1){1}
    ))

    val repo = EncryptedRepository("data/test", Point::class.java, key)

    val point = Point(3.0, 8.4, 9.3)

    println(repo.load("point"))

}