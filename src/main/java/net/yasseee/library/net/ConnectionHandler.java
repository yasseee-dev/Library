package net.yasseee.library.net;

import java.io.IOException;

@FunctionalInterface
public interface ConnectionHandler {

    void handle(Connection connection) throws IOException, InterruptedException;

}
