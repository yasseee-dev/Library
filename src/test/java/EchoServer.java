/*import net.yasseee.library.com.Connection;
import net.yasseee.library.com.packet.Packet;
import net.yasseee.library.com.Server;

import java.io.IOException;

import static net.yasseee.library.cli.StylizedTerminal.*;

public class EchoServer implements Server.Main {

    @Override
    public void init(String[] args) throws IOException {
        Server server = new Server(5000, 30000, EchoServer::handleClient);
        server.start();
    }

    public static void handleClient(Connection connection) throws InterruptedException {
        connection.serializer.freeze();
        connection.onMessage((input) -> {
            if(input.is(Connection.Bye.class)) return;
            String payload = input.payload().toString();
            try {
                connection.send("echo... " + payload);
            } catch (IOException e) {
                System.err.println("Client was lost: " + e.getMessage());
            }
        }).join();

    }

}*/
