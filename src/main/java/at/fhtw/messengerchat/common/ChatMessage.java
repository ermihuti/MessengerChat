package at.fhtw.messengerchat.common;

public class ChatMessage extends Message {
    private final String sender;
    private final String recipient;
    private final String text;

    public ChatMessage(String sender, String recipient, String text) {
        this.sender = sender;
        this.recipient = recipient;
        this.text = text;
    }

    public String getSender() {
        return sender;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getText() {
        return text;
    }

    @Override
    public MessageType getType() {
        return MessageType.CHAT;
    }

    @Override
    protected String[] getFields() {
        return new String[]{sender, recipient, text};
    }
}
