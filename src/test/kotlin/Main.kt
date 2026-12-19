import net.yasseee.library.net.packet.Packet
import net.yasseee.library.security.Security
import net.yasseee.library.storage.Repository
import net.yasseee.library.util.Registry
import java.lang.reflect.Type


fun main(args: Array<String>) {
    val sec = Security()

    val types = Registry<Type>()
    types.register("core:string", String::class.java)
    types.register("core:integer", Int::class.java)
    types.freeze()
    val repo = Repository.Builder()
        .setDirectory("data/packet")
        .setType(Packet::class.java)
        .addAdapter(Packet.Adapter(types))
        .build<Packet<String>>()
        val packet = Packet.of("000000", "Trying Repository<Packet<String>> in Kotlin and Okio")
    repo.save(packet)
}