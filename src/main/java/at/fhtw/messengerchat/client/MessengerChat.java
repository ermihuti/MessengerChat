package at.fhtw.messengerchat.client;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;

public class MessengerChat extends Application {
    @Override
    public void start(Stage stage) {
        showLogin(stage);
        stage.show();
    }

    private void showLogin(Stage stage) {
        LoginView loginView = new LoginView((connection, username) -> showMain(stage, connection, username));
        stage.setTitle("MessengerChat");
        stage.setScene(new Scene(loginView.getRoot(), 380, 360));
    }

    private void showMain(Stage stage, ServerConnection connection, String username) {
        FXMLLoader loader = new FXMLLoader(MessengerChat.class.getResource("MainView.fxml"));
        Parent contactPane;
        try {
            contactPane = loader.load();
        } catch (IOException e) {
            connection.close();
            showError(stage, "Hauptfenster konnte nicht geladen werden: " + e.getMessage());
            Platform.exit();
            return;
        }
        MainController controller = loader.getController();
        ChatHistoryStore historyStore = new ChatHistoryStore(Path.of("data", "history", username));
        ChatView chatView = new ChatView(username, connection, historyStore);

        BorderPane root = new BorderPane(chatView.getRoot());
        root.setLeft(contactPane);
        stage.setTitle("MessengerChat - " + username);
        stage.setScene(new Scene(root, 900, 520));
        stage.setOnCloseRequest(event -> connection.close());

        connection.addListener(chatView::handle);
        controller.start(connection, username, new MainController.MainListener() {
            @Override
            public void onContactSelected(String contact) {
                chatView.openChat(contact);
            }

            @Override
            public void onLogout() {
                connection.close();
                showLogin(stage);
            }

            @Override
            public void onConnectionLost(String reason) {
                connection.close();
                showLogin(stage);
                showError(stage, reason);
            }
        });
    }

    private void showError(Stage stage, String text) {
        Alert alert = new Alert(Alert.AlertType.ERROR, text);
        alert.initOwner(stage);
        alert.setTitle("Fehler");
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
