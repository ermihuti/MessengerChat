package at.fhtw.messengerchat.server;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientRegistry {
    private final Map<String, ClientHandler> handlers = new ConcurrentHashMap<>();

    public void register(String username, ClientHandler handler) {
        handlers.put(username, handler);
    }

    public void unregister(String username, ClientHandler handler) {
        handlers.remove(username, handler);
    }

    public ClientHandler find(String username) {
        return handlers.get(username);
    }
}
