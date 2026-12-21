package net.yasseee.library.net.packet;

import com.squareup.moshi.*;
import net.yasseee.library.core.Identifiable;
import net.yasseee.library.util.Registry;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.util.Set;

public record Packet<T>(String id, Class<T> type, T payload) implements Identifiable<String> {

    @Override
    public String id() {
        return id;
    }

    public static <T> Packet<T> of(String id, T payload) {
        if(payload == null) {
            throw new IllegalArgumentException("Payload cannot be null");
        }
        @SuppressWarnings("unchecked")
        Class<T> type = (Class<T>) payload.getClass();
        return new Packet<>(id, type, payload);
    }

    @Override
    public @NotNull String toString() {
        return id;
    }

    public T get() {
        return payload;
    }

    public boolean is(Class<?> target) {
        return target.isAssignableFrom(type);
    }

    public static class Adapter implements JsonAdapter.Factory {

        public record RawPacket(String id, String type, Object payload) {
        }

        private final Registry<Type> types;

        public Adapter(Registry<Type> types) {
            this.types = types;
        }

        @Override
        public JsonAdapter<?> create(Type type, Set<? extends Annotation> set, Moshi moshi) {
            if(Types.getRawType(type) != Packet.class) {
                return null;
            }

            JsonAdapter<RawPacket> rawAdapter = moshi.adapter(RawPacket.class);

            return new JsonAdapter<Packet<?>>() {

                @Override
                public void toJson(JsonWriter writer, Packet<?> packet) throws IOException {
                    if(packet == null) {
                        writer.nullValue();
                        return;
                    }
                    String id = types.getId(packet.type);
                    if(id.isEmpty()) throw new
                            JsonDataException("Type not registered: " + packet.type);
                    RawPacket raw = new RawPacket(
                            packet.id,
                            id,
                            packet.payload
                    );
                    rawAdapter.toJson(writer, raw);
                }

                @Override
                public Packet<?> fromJson(JsonReader jsonReader) throws IOException {
                    RawPacket raw = rawAdapter.fromJson(jsonReader);
                    if(raw == null) {
                        return null;
                    }
                    if(raw.type == null) {
                        throw new JsonDataException("Missing 'type' field in Packet JSON");
                    }

                    try {
                        Type payloadType = types.get(raw.type);
                        if(payloadType == null) throw new
                                JsonDataException("Unknown payload type: " + raw.type);
                        Class<?> payloadClass = Types.getRawType(payloadType);
                        JsonAdapter<?> payloadAdapter = moshi.adapter(payloadClass);
                        Object typedPayload = payloadAdapter.fromJsonValue(raw.payload);

                        @SuppressWarnings({"unchecked", "rawtypes"})
                        Packet<?> packet = new Packet(raw.id, payloadClass, typedPayload);
                        return packet;
                    } catch (NullPointerException e) {
                        throw new JsonDataException("Unknown payload type: " + raw.type, e);
                    }
                }
            };
        }
    }

}
