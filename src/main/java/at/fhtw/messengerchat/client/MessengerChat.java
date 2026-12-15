package at.fhtw.messengerchat.client;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MessengerChat extends Application {
    @Override
    public void start(Stage stage) {
        LoginView loginView = new LoginView((connection, username) -> showMain(stage, connection, username));
        stage.setTitle("MessengerChat");
        stage.setScene(new Scene(loginView.getRoot(), 380, 360));
        stage.show();
    }

    private void showMain(Stage stage, ServerConnection connection, String username) {
        stage.setTitle("MessengerChat - " + username);
        stage.setScene(new Scene(new StackPane(new Label("Eingeloggt als " + username)), 640, 480));
        stage.setOnCloseRequest(event -> connection.close());
    }
}
