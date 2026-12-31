
import net.yasseee.library.security.AES
import net.yasseee.library.security.Security
import net.yasseee.library.storage.StorageFile
import net.yasseee.library.enc.EncryptedFileSystem
import net.yasseee.library.enc.EncryptedSink
import okio.Path.Companion.toPath
import okio.buffer

fun main() {

    val key = AES.resolveKey(Security().deriveKeyWithPbkdf2(
        "test",
        ByteArray(1){0}
    ))

    val system = EncryptedFileSystem(key)
    val sink = EncryptedSink("data/system_test.yenc".toPath(), false, key)

    sink.buffer().use { sink ->
        sink.writeString("test", Charsets.UTF_8)
        sink.flush()
        sink.writeString("hello", Charsets.UTF_8)
    }

    println(StorageFile.readString("data/system_test.yenc".toPath(), system))

}