package at.fhtw.messengerchat.client;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

public class MessengerChat extends Application {
    @Override
    public void start(Stage stage) {
        LoginView loginView = new LoginView((connection, username) -> showMain(stage, connection, username));
        stage.setTitle("MessengerChat");
        stage.setScene(new Scene(loginView.getRoot(), 380, 360));
        stage.show();
    }

    private void showMain(Stage stage, ServerConnection connection, String username) {
        FXMLLoader loader = new FXMLLoader(MessengerChat.class.getResource("MainView.fxml"));
        Parent root;
        try {
            root = loader.load();
        } catch (IOException e) {
            connection.close();
            new Alert(Alert.AlertType.ERROR, "Hauptfenster konnte nicht geladen werden: " + e.getMessage()).showAndWait();
            Platform.exit();
            return;
        }
        MainController controller = loader.getController();
        stage.setTitle("MessengerChat - " + username);
        stage.setScene(new Scene(root, 320, 520));
        stage.setOnCloseRequest(event -> connection.close());
        controller.start(connection, username);
    }
}
