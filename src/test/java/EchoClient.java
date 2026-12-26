import net.yasseee.library.cli.Prompt;
import net.yasseee.library.cli.ansi.Color;
import net.yasseee.library.cli.ansi.Style;
import net.yasseee.library.net.Client;
import net.yasseee.library.net.Connection;

import java.io.IOException;

import static net.yasseee.library.cli.StylizedTerminal.*;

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

        Prompt in = new Prompt(Color.WHITE, Style.NORMAL);
        while (!connection.isClosed()) {
            String input = in.askLn(null);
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
}
