import net.yasseee.library.net.packet.Packet
import net.yasseee.library.security.Security
import net.yasseee.library.storage.Repo
import net.yasseee.library.storage.Repository
import net.yasseee.library.util.Registry
import java.lang.reflect.Type


fun main(args: Array<String>) {
    val repo = Repo()
    println(repo.load("hello"))
}