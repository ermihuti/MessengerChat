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
import java.net.SocketException;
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
        if (writer == null) {
            return;
        }
        writer.println(message.serialize());
        if (writer.checkError()) {
            server.getLogger().warn("Senden an " + describe() + " fehlgeschlagen");
        }
    }

    @Override
    public void run() {
        server.getLogger().info("Neue Verbindung von " + socket.getRemoteSocketAddress());
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            String line;
            while ((line = reader.readLine()) != null) {
                processLine(line);
            }
        } catch (SocketException e) {
            server.getLogger().warn("Verbindung zu " + describe() + " abgebrochen: " + e.getMessage());
        } catch (IOException e) {
            server.getLogger().error("Lesefehler bei " + describe() + ": " + e.getMessage());
        } finally {
            String name = describe();
            logout();
            closeSocket();
            server.getLogger().info(name + " getrennt");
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
            server.getLogger().warn("Ungültige Nachricht von " + describe() + ": " + e.getMessage());
            send(new ErrorMessage("Ungültige Nachricht: " + e.getMessage()));
        } catch (RuntimeException e) {
            server.getLogger().error("Interner Fehler bei " + describe() + ": " + e);
            send(new ErrorMessage("Interner Serverfehler"));
        }
    }

    private void handle(Message message) {
        if (message instanceof RegisterMessage) {
            handleRegister((RegisterMessage) message);
        } else if (message instanceof LoginMessage) {
            handleLogin((LoginMessage) message);
        } else if (username == null) {
            send(new ErrorMessage("Bitte zuerst einloggen"));
        } else if (message instanceof ChatMessage) {
            handleChat((ChatMessage) message);
        } else {
            send(new ErrorMessage("Nicht unterstützte Nachricht: " + message.getType()));
        }
    }

    private void handleRegister(RegisterMessage message) {
        try {
            server.getUserStore().register(message.getUsername(), message.getPassword());
            server.getLogger().info("Neuer Benutzer registriert: " + message.getUsername());
            send(new SuccessMessage("Registrierung erfolgreich"));
        } catch (UserAlreadyExistsException e) {
            server.getLogger().warn("Registrierung abgelehnt: " + e.getMessage());
            send(new ErrorMessage(e.getMessage()));
        } catch (AuthenticationException e) {
            server.getLogger().warn("Registrierung fehlgeschlagen für '" + message.getUsername() + "': "
                    + e.getMessage());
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
                server.getLogger().info(username + " eingeloggt");
                send(new SuccessMessage("Login erfolgreich"));
            }
        } catch (InvalidCredentialsException e) {
            server.getLogger().warn("Fehlgeschlagener Login für '" + message.getUsername() + "'");
            send(new ErrorMessage(e.getMessage()));
            return;
        } catch (AuthenticationException e) {
            server.getLogger().warn("Login fehlgeschlagen für '" + message.getUsername() + "': " + e.getMessage());
            send(new ErrorMessage(e.getMessage()));
            return;
        }
        registry.broadcastUserList();
    }

    private void handleChat(ChatMessage chat) {
        ClientHandler recipient = server.getRegistry().find(chat.getRecipient());
        if (recipient == null) {
            server.getLogger().warn("Nachricht von " + username + " an offline-User " + chat.getRecipient());
            send(new ErrorMessage(chat.getRecipient() + " ist offline"));
            return;
        }
        recipient.send(new ChatMessage(username, chat.getRecipient(), chat.getText()));
    }

    private void closeSocket() {
        try {
            socket.close();
        } catch (IOException e) {
            server.getLogger().warn("Socket konnte nicht geschlossen werden: " + e.getMessage());
        }
    }

    private String describe() {
        if (username != null) {
            return username;
        }
        return String.valueOf(socket.getRemoteSocketAddress());
    }
}