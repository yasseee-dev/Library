package net.yasseee.library.net;

import java.io.IOException;
import java.net.ConnectException;
import java.net.Socket;

public class Client {

    public final String ip;
    public final int port;
    public final int timeout;
    private final ConnectionHandler handler;

    public Client(String ip, int port, int timeout, ConnectionHandler handler) {
        this.ip = ip;
        this.port = port;
        this.timeout = timeout;
        this.handler = handler;
    }

    public void start() throws InterruptedException, IOException {
        Socket socket = connect();
        handleServer(socket);
    }

    private void handleServer(Socket socket) throws IOException {
        try(Connection connection = new Connection(socket, timeout)) {
            handler.handle(connection);
        } catch(IOException e) {
            System.err.println("Server disconnected: " + e.getMessage());
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    private Socket connect() throws ConnectException, InterruptedException {
        for(int i = 0; i < 20; i++) {
            try {
                return new Socket(ip, port);
            } catch (IOException e) {
                Thread.sleep(500L);
            }
        }
        throw new ConnectException("Could not connect to server");
    }

    public interface Main {

        void init(String[] args) throws IOException, InterruptedException;

        default void main(String[] args) throws IOException, InterruptedException {
            System.out.println("Starting Client...");
            init(args);
        }

    }
}
