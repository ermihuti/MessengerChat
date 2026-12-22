package at.fhtw.messengerchat.server;

import at.fhtw.messengerchat.common.Protocol;

import java.io.IOException;
import java.net.BindException;
import java.nio.file.Paths;

public class ServerMain {
    public static void main(String[] args) {
        ServerLogger logger = new ServerLogger(Paths.get("data", "server.log"));
        try {
            UserStore userStore = new UserStore(Paths.get("data", "users.csv"));
            new ChatServer(Protocol.DEFAULT_PORT, userStore, logger).start();
        } catch (BindException e) {
            logger.error("Port " + Protocol.DEFAULT_PORT + " ist bereits belegt. Läuft der Server schon?");
        } catch (IOException e) {
            logger.error("Server konnte nicht gestartet werden: " + e.getMessage());
        }
    }
}
