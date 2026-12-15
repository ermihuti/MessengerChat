package at.fhtw.messengerchat.common;

public class LoginMessage extends AuthMessage {
    public LoginMessage(String username, String password) {
        super(username, password);
    }

    @Override
    public MessageType getType() {
        return MessageType.LOGIN;
    }
}
