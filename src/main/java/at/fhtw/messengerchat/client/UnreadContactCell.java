package at.fhtw.messengerchat.client;

import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;

import java.util.Map;

public class UnreadContactCell extends ListCell<String> {
    private final Map<String, Integer> unreadCounts;
    private final Label badge = new Label();

    public UnreadContactCell(Map<String, Integer> unreadCounts) {
        this.unreadCounts = unreadCounts;
        badge.getStyleClass().add("unread-badge");
        setContentDisplay(ContentDisplay.RIGHT);
        setGraphicTextGap(8);
    }

    @Override
    protected void updateItem(String contact, boolean empty) {
        super.updateItem(contact, empty);
        if (empty || contact == null) {
            setText(null);
            setGraphic(null);
            return;
        }
        setText(contact);
        int count = unreadCounts.getOrDefault(contact, 0);
        if (count > 0) {
            badge.setText(String.valueOf(count));
            setGraphic(badge);
        } else {
            setGraphic(null);
        }
    }
}
