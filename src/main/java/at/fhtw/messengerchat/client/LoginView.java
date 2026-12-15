package at.fhtw.messengerchat.client;

import at.fhtw.messengerchat.common.ErrorMessage;
import at.fhtw.messengerchat.common.LoginMessage;
import at.fhtw.messengerchat.common.Message;
import at.fhtw.messengerchat.common.Protocol;
import at.fhtw.messengerchat.common.RegisterMessage;
import at.fhtw.messengerchat.common.SuccessMessage;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

public class LoginView {
    public interface LoginListener {
        void onLoggedIn(ServerConnection connection, String username);
    }

    private static final String ERROR_STYLE = "-fx-text-fill: #c62828;";
    private static final String INFO_STYLE = "-fx-text-fill: #2e7d32;";

    private final LoginListener listener;
    private final TextField hostField = new TextField(Protocol.DEFAULT_HOST);
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Button loginButton = new Button("Login");
    private final Button registerButton = new Button("Registrieren");
    private final Label statusLabel = new Label();
    private final GridPane root = new GridPane();

    public LoginView(LoginListener listener) {
        this.listener = listener;
        buildLayout();
        loginButton.setDefaultButton(true);
        loginButton.setOnAction(event -> authenticate(false));
        registerButton.setOnAction(event -> authenticate(true));
    }

    public Parent getRoot() {
        return root;
    }

    private void buildLayout() {
        Label title = new Label("MessengerChat");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        usernameField.setPromptText("Benutzername");
        passwordField.setPromptText("Passwort");
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(300);

        root.setPadding(new Insets(24));
        root.setHgap(10);
        root.setVgap(12);
        root.setAlignment(Pos.CENTER);

        root.add(title, 0, 0, 2, 1);
        root.add(new Label("Server"), 0, 1);
        root.add(hostField, 1, 1);
        root.add(new Label("Benutzername"), 0, 2);
        root.add(usernameField, 1, 2);
        root.add(new Label("Passwort"), 0, 3);
        root.add(passwordField, 1, 3);
        root.add(new HBox(10, loginButton, registerButton), 1, 4);
        root.add(statusLabel, 0, 5, 2, 1);
    }

    private void authenticate(boolean register) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        if (username.isEmpty() || password.isEmpty()) {
            showStatus("Bitte Benutzername und Passwort eingeben", ERROR_STYLE);
            return;
        }
        String enteredHost = hostField.getText().trim();
        String host = enteredHost.isEmpty() ? Protocol.DEFAULT_HOST : enteredHost;
        Message request = register ? new RegisterMessage(username, password) : new LoginMessage(username, password);
        ServerConnection connection = new ServerConnection(host, Protocol.DEFAULT_PORT);

        Task<Message> task = new Task<>() {
            @Override
            protected Message call() throws Exception {
                connection.connect();
                connection.send(request);
                return connection.receive();
            }
        };
        task.setOnSucceeded(event -> handleResponse(task.getValue(), register, connection, username));
        task.setOnFailed(event -> {
            connection.close();
            setBusy(false);
            showStatus("Server nicht erreichbar: " + task.getException().getMessage(), ERROR_STYLE);
        });

        setBusy(true);
        showStatus("Verbinde...", INFO_STYLE);
        Thread thread = new Thread(task, "auth-request");
        thread.setDaemon(true);
        thread.start();
    }

    private void handleResponse(Message response, boolean register, ServerConnection connection, String username) {
        setBusy(false);
        if (response instanceof SuccessMessage && !register) {
            listener.onLoggedIn(connection, username);
            return;
        }
        connection.close();
        if (response instanceof SuccessMessage success) {
            showStatus(success.getText() + ". Bitte jetzt einloggen.", INFO_STYLE);
        } else if (response instanceof ErrorMessage error) {
            showStatus(error.getText(), ERROR_STYLE);
        } else {
            showStatus("Unerwartete Antwort vom Server", ERROR_STYLE);
        }
    }

    private void setBusy(boolean busy) {
        loginButton.setDisable(busy);
        registerButton.setDisable(busy);
    }

    private void showStatus(String text, String style) {
        statusLabel.setText(text);
        statusLabel.setStyle(style);
    }
}
