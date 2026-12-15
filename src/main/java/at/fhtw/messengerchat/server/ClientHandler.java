package at.fhtw.messengerchat.server;

import at.fhtw.messengerchat.common.ChatMessage;
import at.fhtw.messengerchat.common.ErrorMessage;
import at.fhtw.messengerchat.common.LoginMessage;
import at.fhtw.messengerchat.common.Message;
import at.fhtw.messengerchat.common.ProtocolException;
import at.fhtw.messengerchat.common.RegisterMessage;
import at.fhtw.messengerchat.common.SuccessMessage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final ChatServer server;
    private volatile PrintWriter out;
    private volatile String username;

    public ClientHandler(Socket socket, ChatServer server) {
        this.socket = socket;
        this.server = server;
    }

    public String getUsername() {
        return username;
    }

    public synchronized void send(Message message) {
        PrintWriter writer = out;
        if (writer != null) {
            writer.println(message.serialize());
        }
    }

    @Override
    public void run() {
        try (socket;
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            String line;
            while ((line = reader.readLine()) != null) {
                processLine(line);
            }
        } catch (IOException e) {
            System.err.println("Verbindung zu " + describe() + " unterbrochen: " + e.getMessage());
        } finally {
            logout();
            System.out.println(describe() + " getrennt");
        }
    }

    private void logout() {
        if (username == null) {
            return;
        }
        ClientRegistry registry = server.getRegistry();
        registry.unregister(username, this);
        registry.broadcastUserList();
    }

    private void processLine(String line) {
        try {
            handle(Message.parse(line));
        } catch (ProtocolException e) {
            send(new ErrorMessage("Ungültige Nachricht: " + e.getMessage()));
        }
    }

    private void handle(Message message) {
        if (message instanceof RegisterMessage register) {
            handleRegister(register);
        } else if (message instanceof LoginMessage login) {
            handleLogin(login);
        } else if (username == null) {
            send(new ErrorMessage("Bitte zuerst einloggen"));
        } else if (message instanceof ChatMessage chat) {
            handleChat(chat);
        } else {
            send(new ErrorMessage("Nicht unterstützte Nachricht: " + message.getType()));
        }
    }

    private void handleRegister(RegisterMessage message) {
        try {
            server.getUserStore().register(message.getUsername(), message.getPassword());
            send(new SuccessMessage("Registrierung erfolgreich"));
        } catch (AuthenticationException e) {
            send(new ErrorMessage(e.getMessage()));
        }
    }

    private void handleLogin(LoginMessage message) {
        if (username != null) {
            send(new ErrorMessage("Du bist bereits als " + username + " eingeloggt"));
            return;
        }
        ClientRegistry registry = server.getRegistry();
        try {
            server.getUserStore().login(message.getUsername(), message.getPassword());
            synchronized (registry) {
                registry.register(message.getUsername(), this);
                username = message.getUsername();
                send(new SuccessMessage("Login erfolgreich"));
            }
        } catch (AuthenticationException e) {
            send(new ErrorMessage(e.getMessage()));
            return;
        }
        registry.broadcastUserList();
    }

    private void handleChat(ChatMessage chat) {
        ClientHandler recipient = server.getRegistry().find(chat.getRecipient());
        if (recipient == null) {
            send(new ErrorMessage(chat.getRecipient() + " ist offline"));
            return;
        }
        recipient.send(new ChatMessage(username, chat.getRecipient(), chat.getText()));
    }

    private String describe() {
        return username != null ? username : String.valueOf(socket.getRemoteSocketAddress());
    }
}
