package at.fhtw.messengerchat.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ChatServer {
    private final int port;
    private final UserStore userStore;
    private final ClientRegistry registry = new ClientRegistry();
    private final ServerLogger logger;

    public ChatServer(int port, UserStore userStore, ServerLogger logger) {
        this.port = port;
        this.userStore = userStore;
        this.logger = logger;
    }

    public UserStore getUserStore() {
        return userStore;
    }

    public ClientRegistry getRegistry() {
        return registry;
    }

    public ServerLogger getLogger() {
        return logger;
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            logger.info("Server läuft auf Port " + port);
            while (!serverSocket.isClosed()) {
                acceptClient(serverSocket);
            }
        }
    }

    private void acceptClient(ServerSocket serverSocket) {
        try {
            Socket socket = serverSocket.accept();
            Thread thread = new Thread(new ClientHandler(socket, this));
            thread.start();
        } catch (IOException e) {
            logger.error("Verbindung konnte nicht angenommen werden: " + e.getMessage());
        }
    }
}
