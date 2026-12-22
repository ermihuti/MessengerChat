package at.fhtw.messengerchat.client;

import at.fhtw.messengerchat.common.ChatMessage;
import at.fhtw.messengerchat.common.ErrorMessage;
import at.fhtw.messengerchat.common.Message;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

public class ChatView {
    private static final String ERROR_STYLE = "-fx-text-fill: #c62828;";
    private static final String INFO_STYLE = "-fx-text-fill: #2e7d32;";

    private final String username;
    private final ServerConnection connection;
    private final ChatHistoryStore historyStore;
    private final TextField partnerField = new TextField();
    private final Button openButton = new Button("Chat öffnen");
    private final ListView<String> messageList = new ListView<>();
    private final TextField inputField = new TextField();
    private final Button sendButton = new Button("Senden");
    private final Label statusLabel = new Label();
    private final BorderPane root = new BorderPane();
    private String partner;
    private Consumer<String> chatOpenedListener = contact -> {
    };

    public ChatView(String username, ServerConnection connection, ChatHistoryStore historyStore) {
        this.username = username;
        this.connection = connection;
        this.historyStore = historyStore;
        buildLayout();
        openButton.setDefaultButton(true);
        openButton.setOnAction(event -> openChat(partnerField.getText().trim()));
        sendButton.setOnAction(event -> sendMessage());
        inputField.setOnAction(event -> sendMessage());
    }

    public Parent getRoot() {
        return root;
    }

    public void setOnChatOpened(Consumer<String> listener) {
        chatOpenedListener = listener;
    }

    public void openChat(String newPartner) {
        if (newPartner.isEmpty()) {
            return;
        }
        partner = newPartner;
        chatOpenedListener.accept(newPartner);
        messageList.getItems().clear();
        inputField.setDisable(false);
        sendButton.setDisable(false);
        showStatus("Chat mit " + newPartner, INFO_STYLE);

        Task<List<ChatMessage>> task = new Task<>() {
            @Override
            protected List<ChatMessage> call() throws IOException {
                return historyStore.load(newPartner);
            }
        };
        task.setOnSucceeded(event -> {
            if (newPartner.equals(partner)) {
                task.getValue().forEach(this::addLine);
            }
        });
        task.setOnFailed(event ->
                showStatus("Verlauf konnte nicht geladen werden: " + task.getException().getMessage(), ERROR_STYLE));
        Thread thread = new Thread(task, "history-load");
        thread.setDaemon(true);
        thread.start();
    }

    public void handle(Message message) {
        if (message instanceof ChatMessage chat) {
            receive(chat);
        } else if (message instanceof ErrorMessage error) {
            showStatus(error.getText(), ERROR_STYLE);
        }
    }

    public void showError(String text) {
        showStatus(text, ERROR_STYLE);
    }

    private void buildLayout() {
        partnerField.setPromptText("Benutzername des Chatpartners");
        HBox.setHgrow(partnerField, Priority.ALWAYS);
        inputField.setPromptText("Nachricht");
        HBox.setHgrow(inputField, Priority.ALWAYS);
        inputField.setDisable(true);
        sendButton.setDisable(true);

        HBox top = new HBox(10, partnerField, openButton);
        HBox bottom = new HBox(10, inputField, sendButton);
        VBox footer = new VBox(8, bottom, statusLabel);
        root.setTop(top);
        root.setCenter(messageList);
        root.setBottom(footer);
        root.setPadding(new Insets(12));
        BorderPane.setMargin(messageList, new Insets(10, 0, 10, 0));
    }

    private void sendMessage() {
        String text = inputField.getText().trim();
        if (partner == null || text.isEmpty()) {
            return;
        }
        ChatMessage message = new ChatMessage(username, partner, text);
        connection.send(message);
        addLine(message);
        store(partner, message);
        inputField.clear();
    }

    private void receive(ChatMessage chat) {
        store(chat.getSender(), chat);
        if (chat.getSender().equals(partner)) {
            addLine(chat);
        } else {
            showStatus("Neue Nachricht von " + chat.getSender(), INFO_STYLE);
        }
    }

    private void store(String chatPartner, ChatMessage message) {
        try {
            historyStore.append(chatPartner, message);
        } catch (IOException e) {
            showStatus("Nachricht konnte nicht gespeichert werden: " + e.getMessage(), ERROR_STYLE);
        }
    }

    private void addLine(ChatMessage message) {
        messageList.getItems().add(message.getSender() + ": " + message.getText());
        messageList.scrollTo(messageList.getItems().size() - 1);
    }

    private void showStatus(String text, String style) {
        statusLabel.setText(text);
        statusLabel.setStyle(style);
    }
}
