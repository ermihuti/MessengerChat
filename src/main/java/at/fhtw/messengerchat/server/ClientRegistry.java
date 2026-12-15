package at.fhtw.messengerchat.server;

import at.fhtw.messengerchat.common.UserListMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ClientRegistry {
    private final Map<String, ClientHandler> clients = new TreeMap<>();

    public synchronized void add(String username, ClientHandler handler) throws AlreadyLoggedInException {
        if (clients.containsKey(username)) {
            throw new AlreadyLoggedInException(username);
        }
        clients.put(username, handler);
    }

    public synchronized void remove(String username, ClientHandler handler) {
        clients.remove(username, handler);
    }

    public synchronized List<String> getUsernames() {
        return new ArrayList<>(clients.keySet());
    }

    public synchronized void broadcastUserList() {
        UserListMessage message = new UserListMessage(getUsernames());
        for (ClientHandler handler : clients.values()) {
            handler.send(message);
        }
    }
}
