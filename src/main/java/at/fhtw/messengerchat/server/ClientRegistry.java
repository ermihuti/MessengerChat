package at.fhtw.messengerchat.server;

import at.fhtw.messengerchat.common.UserListMessage;

import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

public class ClientRegistry {
    private final Map<String, ClientHandler> handlers = new TreeMap<>();

    public synchronized void register(String username, ClientHandler handler) throws AlreadyLoggedInException {
        if (handlers.containsKey(username)) {
            throw new AlreadyLoggedInException(username);
        }
        handlers.put(username, handler);
    }

    public synchronized void unregister(String username, ClientHandler handler) {
        handlers.remove(username, handler);
    }

    public synchronized ClientHandler find(String username) {
        return handlers.get(username);
    }

    public synchronized void broadcastUserList() {
        UserListMessage message = new UserListMessage(new ArrayList<>(handlers.keySet()));
        for (ClientHandler handler : handlers.values()) {
            handler.send(message);
        }
    }
}
