package net.yasseee.library.net.packet;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import com.squareup.moshi.Types;
import net.yasseee.library.net.Connection;
import net.yasseee.library.storage.adapters.Adapter;
import net.yasseee.library.util.Registry;
import java.io.IOException;
import java.lang.reflect.Type;

public class PacketSerializer {

    private final Registry<Type> types = new Registry<>();
    public void register(String id, Type type) {
        types.register(id, type);
    }
    public void register(String id, Type type, Adapter<?> adapter) {
        register(id, type);
        builder.add(adapter);
    }
    public void freeze() {
        types.freeze();
        adapter = builder.build().adapter(Packet.class);
    }

    private final Moshi.Builder builder = new  Moshi.Builder();
    @SuppressWarnings("rawtypes")
    private JsonAdapter<Packet> adapter;

    public PacketSerializer() {
        types.register("core:string", String.class);
        types.register("core:int", Integer.class);
        types.register("core:bool", Boolean.class);
        types.register("core:bye", Connection.Bye.class);
    }

    public String serialize(Packet<?> packet) {
        if(!types.isFrozen()) throw new IllegalStateException("Registry is not frozen");
        return adapter.toJson(packet);
    }

    public Packet<?> deserialize(String json) throws IOException {
        if(!types.isFrozen()) throw new IllegalStateException("Registry is not frozen");
        return adapter.fromJson(json);
    }

}
