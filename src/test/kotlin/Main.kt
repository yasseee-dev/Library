
import net.yasseee.library.security.AES
import net.yasseee.library.security.Security
import net.yasseee.library.storage.yenc.EncryptedSink
import okio.Buffer
import okio.Path.Companion.toPath

fun main() {

    val key = AES.resolveKey(Security().deriveKeyWithPbkdf2(
        "test",
        ByteArray(1){0}
    ))

    val sink = EncryptedSink("data/block_test.yenc".toPath(), false, key)

    val buffer = Buffer().writeString("Hello World", Charsets.UTF_8)
    sink.write(buffer, buffer.size)
    sink.flush()
    sink.write(buffer.writeString("Hello There", Charsets.UTF_8), buffer.size)
    sink.close()

}