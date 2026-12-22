package at.fhtw.messengerchat.client;

import at.fhtw.messengerchat.common.ChatMessage;
import at.fhtw.messengerchat.common.Message;
import at.fhtw.messengerchat.common.UserListMessage;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainController implements ServerConnection.MessageListener {
    public interface MainListener {
        void onContactSelected(String contact);

        void onLogout();

        void onConnectionLost(String reason);
    }

    @FXML
    private Label userLabel;
    @FXML
    private Label onlineCountLabel;
    @FXML
    private TextField searchField;
    @FXML
    private ListView<String> contactList;
    @FXML
    private Label selectionLabel;

    private final ObservableList<String> contacts = FXCollections.observableArrayList();
    private final FilteredList<String> filteredContacts = new FilteredList<>(contacts);
    private final Map<String, Integer> unreadCounts = new HashMap<>();
    private final Label placeholder = new Label();
    private String username;
    private String openContact;
    private MainListener listener;

    @FXML
    private void initialize() {
        contactList.setItems(filteredContacts);
        contactList.setPlaceholder(placeholder);
        contactList.setCellFactory(list -> new UnreadContactCell(unreadCounts));
        contactList.setOnMouseClicked(event -> {
            if (event.getClickCount() == 1) {
                openSelectedContact();
            }
        });
        contactList.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                openSelectedContact();
            }
        });
        searchField.textProperty().addListener((observable, oldText, newText) -> filterContacts(newText));
        showContactInfo();
    }

    public void start(ServerConnection connection, String username, MainListener listener) {
        this.username = username;
        this.listener = listener;
        userLabel.setText(username);
        connection.addListener(this);
        connection.startReceiving();
    }

    @Override
    public void onMessage(Message message) {
        if (message instanceof UserListMessage userList) {
            updateContacts(userList.getUsers());
        } else if (message instanceof ChatMessage chat && !chat.getSender().equals(openContact)) {
            unreadCounts.merge(chat.getSender(), 1, Integer::sum);
            contactList.refresh();
        }
    }

    public void chatOpened(String contact) {
        openContact = contact;
        selectionLabel.setText("Ausgewählt: " + contact);
        unreadCounts.remove(contact);
        contactList.getSelectionModel().clearSelection();
        selectOpenContact();
        contactList.refresh();
    }

    @Override
    public void onDisconnected(String reason) {
        listener.onConnectionLost(reason);
    }

    @FXML
    private void handleLogout() {
        listener.onLogout();
    }

    private void updateContacts(List<String> onlineUsers) {
        contactList.getSelectionModel().clearSelection();
        contacts.setAll(onlineUsers.stream().filter(user -> !user.equals(username)).toList());
        selectOpenContact();
        showContactInfo();
    }

    private void filterContacts(String text) {
        String search = text.trim().toLowerCase();
        contactList.getSelectionModel().clearSelection();
        filteredContacts.setPredicate(contact -> contact.toLowerCase().contains(search));
        selectOpenContact();
        showContactInfo();
    }

    private void openSelectedContact() {
        String contact = contactList.getSelectionModel().getSelectedItem();
        if (contact == null) {
            return;
        }
        listener.onContactSelected(contact);
    }

    private void selectOpenContact() {
        if (filteredContacts.contains(openContact)) {
            contactList.getSelectionModel().select(openContact);
        }
    }

    private void showContactInfo() {
        onlineCountLabel.setText("Online (" + contacts.size() + ")");
        placeholder.setText(contacts.isEmpty() ? "Gerade ist niemand sonst online" : "Kein Kontakt gefunden");
    }
}
