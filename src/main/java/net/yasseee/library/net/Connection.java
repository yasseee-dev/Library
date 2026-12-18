package net.yasseee.library.net;

import com.squareup.moshi.JsonDataException;
import net.yasseee.library.net.packet.Packet;
import net.yasseee.library.net.packet.PacketSerializer;
import net.yasseee.library.security.Security;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

public class Connection implements AutoCloseable {

    public boolean isClosed() {
        return socket.isClosed();
    }

    public record Bye() {
    }

    public static final String BYE = "I have to go. It was nice to meet you <3";
    public static final int MAX = 1048576;

    public final PacketSerializer serializer;
    public final Socket socket;
    public final int timeout;

    private final Security security = new Security();

    private final DataInputStream in;
    private final DataOutputStream out;

    public Connection(Socket socket, int timeout) throws IOException {
        this.socket = socket;
        this.timeout = timeout;
        in = new DataInputStream(socket.getInputStream());
        out = new DataOutputStream(socket.getOutputStream());
        this.serializer = new PacketSerializer();
    }

    private synchronized void send(String message) throws IOException {
        int longitude = message.getBytes(StandardCharsets.UTF_8).length;
        if(longitude > MAX) {
            throw new IOException("Message too large");
        }
        out.writeInt(longitude);
        out.write(message.getBytes());
        out.flush();
    }
    public synchronized void send(Packet<?> packet) throws IOException {
        if(packet == null) {
            return;
        }
        send(serializer.serialize(packet));
    }
    public synchronized <T> String send(T object) throws IOException {
        String id = security.generateId();
        send(Packet.of(id, object));
        return id;
    }

    public Packet<?> receive() throws IOException {
        try {
            socket.setSoTimeout(timeout);
            int size = in.readInt();
            if (size < 1 || size > MAX) {
                throw new IOException("Invalid message size");
            }
            byte[] message = new byte[size];
            in.readFully(message);
            return serializer.deserialize(new String(message, StandardCharsets.UTF_8));
        } catch (EOFException e) {
            return null;
        } catch (JsonDataException e) {
            throw new IOException(e);
        }
    }

    public Thread onMessage(Consumer<Packet<?>> function) {
        return Thread.startVirtualThread(() -> {
            try {
                while (true) {
                    try {
                        Packet<?> packet = receive();
                        if (packet == null) {
                            break;
                        }
                        function.accept(packet);
                    } catch (IOException e) {
                        break;
                    } catch (RuntimeException e) {
                        System.err.println("Client failed: " + e.getMessage());
                    }
                }
            } finally {
                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            }
        });
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }

}
