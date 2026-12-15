package at.fhtw.messengerchat.server;

import at.fhtw.messengerchat.common.Protocol;

import java.io.IOException;
import java.nio.file.Path;

public class ServerMain {
    public static void main(String[] args) {
        try {
            UserStore userStore = new UserStore(Path.of("data", "users.csv"));
            new ChatServer(Protocol.DEFAULT_PORT, userStore).start();
        } catch (IOException e) {
            System.err.println("Server konnte nicht gestartet werden: " + e.getMessage());
        }
    }
}
