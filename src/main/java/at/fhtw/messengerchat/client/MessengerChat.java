package at.fhtw.messengerchat.client;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class MessengerChat extends Application {
    @Override
    public void start(Stage stage) {
        stage.setTitle("MessengerChat");
        stage.setScene(new Scene(new Label("Hello MessengerApp"), 400, 300));
        stage.show();
    }
}
