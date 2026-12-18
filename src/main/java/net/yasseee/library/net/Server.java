package net.yasseee.library.net;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    public final int port;
    public final int timeout;
    private final ConnectionHandler handler;

    public Server(int port, int timeout, ConnectionHandler handler) {
        this.port = port;
        this.timeout = timeout;
        this.handler = handler;
    }

    public void start() throws IOException {
        try(ServerSocket server = new ServerSocket(port)) {
            while(true) {
                System.out.println();
                System.out.println("Waiting for connection...");
                Socket client = server.accept();
                System.out.println("Connection established");
                Thread.startVirtualThread(() -> handleClient(client));
            }
        }
    }

    private void handleClient(Socket client) {
        try(Connection conn = new Connection(client, timeout)) {
            handler.handle(conn);
        } catch (IOException e) {
            System.err.println("Client was lost: " + e.getMessage());
        } catch(RuntimeException e) {
            System.err.println("Client had a fatal error: " + e.getMessage());
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public interface Main {

        void init(String[] args) throws IOException, InterruptedException;

        default void main(String[] args) throws IOException, InterruptedException {
            System.out.println("Starting Server...");
            init(args);
        }

    }
}
