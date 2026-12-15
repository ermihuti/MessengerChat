package at.fhtw.messengerchat.common;

public class SuccessMessage extends TextMessage {
    public SuccessMessage(String text) {
        super(text);
    }

    @Override
    public MessageType getType() {
        return MessageType.SUCCESS;
    }
}
