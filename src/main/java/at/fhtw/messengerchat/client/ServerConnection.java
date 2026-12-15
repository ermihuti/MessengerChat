package at.fhtw.messengerchat.client;

import at.fhtw.messengerchat.common.Message;
import at.fhtw.messengerchat.common.ProtocolException;

import javafx.application.Platform;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ServerConnection implements AutoCloseable {
    public interface MessageListener {
        void onMessage(Message message);

        default void onDisconnected(String reason) {
        }
    }

    private static final int CONNECT_TIMEOUT_MS = 3000;

    private final String host;
    private final int port;
    private final List<MessageListener> listeners = new CopyOnWriteArrayList<>();
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private Thread receiver;
    private volatile boolean closed;

    public ServerConnection(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void connect() throws IOException {
        socket = new Socket();
        socket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
    }

    public synchronized void send(Message message) {
        writer.println(message.serialize());
    }

    public Message receive() throws IOException, ProtocolException {
        String line = reader.readLine();
        if (line == null) {
            throw new IOException("Der Server hat die Verbindung geschlossen");
        }
        return Message.parse(line);
    }

    public void addListener(MessageListener listener) {
        listeners.add(listener);
    }

    public void removeListener(MessageListener listener) {
        listeners.remove(listener);
    }

    public synchronized void startReceiving() {
        if (receiver != null) {
            return;
        }
        receiver = new Thread(this::receiveLoop, "server-receiver");
        receiver.setDaemon(true);
        receiver.start();
    }

    private void receiveLoop() {
        String reason = "Der Server hat die Verbindung geschlossen";
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                dispatch(line);
            }
        } catch (IOException e) {
            reason = "Verbindung zum Server unterbrochen: " + e.getMessage();
        }
        if (!closed) {
            notifyDisconnected(reason);
        }
    }

    private void dispatch(String line) {
        try {
            Message message = Message.parse(line);
            Platform.runLater(() -> listeners.forEach(listener -> listener.onMessage(message)));
        } catch (ProtocolException e) {
            System.err.println("Ungültige Nachricht vom Server ignoriert: " + e.getMessage());
        }
    }

    private void notifyDisconnected(String reason) {
        Platform.runLater(() -> listeners.forEach(listener -> listener.onDisconnected(reason)));
    }

    @Override
    public void close() {
        closed = true;
        if (socket == null) {
            return;
        }
        try {
            socket.close();
        } catch (IOException e) {
            System.err.println("Verbindung konnte nicht geschlossen werden: " + e.getMessage());
        }
    }
}
