package at.fhtw.messengerchat.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ChatServer {
    private final int port;
    private final UserStore userStore;
    private final ClientRegistry clientRegistry = new ClientRegistry();

    public ChatServer(int port, UserStore userStore) {
        this.port = port;
        this.userStore = userStore;
    }

    public UserStore getUserStore() {
        return userStore;
    }

    public ClientRegistry getClientRegistry() {
        return clientRegistry;
    }

    public void start() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server läuft auf Port " + port);
            while (true) {
                Socket socket = serverSocket.accept();
                Thread thread = new Thread(new ClientHandler(socket, this));
                thread.start();
            }
        }
    }
}
