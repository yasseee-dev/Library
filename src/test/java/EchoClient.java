/*import net.yasseee.library.cli.Prompt;
import net.yasseee.library.net.Client;
import net.yasseee.library.net.Connection;
import net.yasseee.library.net.packet.Packet;

import java.io.IOException;

import static net.yasseee.library.cli.StylizedTerminal.*;
import static net.yasseee.library.net.Connection.BYE;

public class EchoClient implements Client.Main {

    @Override
    public void init(String[] args) throws IOException, InterruptedException {
        Client client = new Client("localhost", 5000, 30000, EchoClient::start);
        client.start();
    }

    public static void start(Connection connection) throws IOException {
        connection.serializer.freeze();

        connection.onMessage(packet -> {
            if (packet.is(Connection.Bye.class)) {
                println("Server has ended connection");
                try {
                    connection.close();
                } catch (IOException ignored) {}
                return;
            }
            println("from server: " + packet.payload());
        });

        Prompt in = new Prompt();
        while (!connection.isClosed()) {
            String input = in.askLine("> ");
            if (connection.isClosed()) {
                println("Server has ended connection");
                break;
            }
            if (input.equals("exit")) {
                connection.send(new Connection.Bye());
                break;
            }
            connection.send(input);
        }
    }
}*/
