package at.fhtw.messengerchat.common;

public class RegisterMessage extends AuthMessage {
    public RegisterMessage(String username, String password) {
        super(username, password);
    }

    @Override
    public MessageType getType() {
        return MessageType.REGISTER;
    }
}
