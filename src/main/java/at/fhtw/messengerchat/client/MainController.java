package at.fhtw.messengerchat.client;

import at.fhtw.messengerchat.common.Message;
import at.fhtw.messengerchat.common.UserListMessage;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.List;
import java.util.function.Consumer;

public class MainController implements ServerConnection.MessageListener {
    @FXML
    private Label userLabel;
    @FXML
    private Label connectionLabel;
    @FXML
    private Label onlineCountLabel;
    @FXML
    private ListView<String> contactList;
    @FXML
    private Label selectionLabel;

    private final ObservableList<String> contacts = FXCollections.observableArrayList();
    private String username;
    private String openContact;
    private Consumer<String> onContactSelected;

    @FXML
    private void initialize() {
        contactList.setItems(contacts);
        contactList.setPlaceholder(new Label("Gerade ist niemand sonst online"));
        contactList.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldContact, newContact) -> showSelection(newContact));
        updateOnlineCount();
    }

    public void start(ServerConnection connection, String username, Consumer<String> onContactSelected) {
        this.username = username;
        this.onContactSelected = onContactSelected;
        userLabel.setText(username);
        connection.addListener(this);
        connection.startReceiving();
    }

    @Override
    public void onMessage(Message message) {
        if (message instanceof UserListMessage userList) {
            updateContacts(userList.getUsers());
        }
    }

    @Override
    public void onDisconnected(String reason) {
        connectionLabel.setText(reason);
        connectionLabel.setStyle("-fx-text-fill: #c62828;");
        contacts.clear();
        updateOnlineCount();
    }

    private void updateContacts(List<String> onlineUsers) {
        String selected = contactList.getSelectionModel().getSelectedItem();
        contacts.setAll(onlineUsers.stream().filter(user -> !user.equals(username)).toList());
        if (selected != null && contacts.contains(selected)) {
            contactList.getSelectionModel().select(selected);
        }
        updateOnlineCount();
    }

    private void updateOnlineCount() {
        onlineCountLabel.setText("Online (" + contacts.size() + ")");
    }

    private void showSelection(String contact) {
        selectionLabel.setText(contact == null ? "Kein Kontakt ausgewählt" : "Ausgewählt: " + contact);
        if (contact != null && !contact.equals(openContact)) {
            openContact = contact;
            onContactSelected.accept(contact);
        }
    }
}
