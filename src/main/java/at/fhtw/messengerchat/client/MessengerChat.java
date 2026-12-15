package at.fhtw.messengerchat.client;

import at.fhtw.messengerchat.common.Message;
import at.fhtw.messengerchat.common.ProtocolException;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;

public class MessengerChat extends Application {
    @Override
    public void start(Stage stage) {
        LoginView loginView = new LoginView((connection, username) -> showMain(stage, connection, username));
        stage.setTitle("MessengerChat");
        stage.setScene(new Scene(loginView.getRoot(), 380, 360));
        stage.show();
    }

    private void showMain(Stage stage, ServerConnection connection, String username) {
        ChatHistoryStore historyStore = new ChatHistoryStore(Path.of("data", "history", username));
        ChatView chatView = new ChatView(username, connection, historyStore);
        startReceiver(connection, chatView);
        stage.setTitle("MessengerChat - " + username);
        stage.setScene(new Scene(chatView.getRoot(), 640, 480));
        stage.setOnCloseRequest(event -> connection.close());
    }

    private void startReceiver(ServerConnection connection, ChatView chatView) {
        Thread receiver = new Thread(() -> {
            try {
                while (true) {
                    try {
                        Message message = connection.receive();
                        Platform.runLater(() -> chatView.handle(message));
                    } catch (ProtocolException e) {
                        System.err.println("Ungültige Nachricht vom Server: " + e.getMessage());
                    }
                }
            } catch (IOException e) {
                Platform.runLater(() -> chatView.showError("Verbindung getrennt: " + e.getMessage()));
            }
        }, "receiver");
        receiver.setDaemon(true);
        receiver.start();
    }
}
