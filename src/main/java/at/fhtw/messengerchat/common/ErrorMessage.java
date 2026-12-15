package at.fhtw.messengerchat.common;

public class ErrorMessage extends TextMessage {
    public ErrorMessage(String text) {
        super(text);
    }

    @Override
    public MessageType getType() {
        return MessageType.ERROR;
    }
}
