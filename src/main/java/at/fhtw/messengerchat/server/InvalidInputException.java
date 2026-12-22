package at.fhtw.messengerchat.server;

public class InvalidInputException extends AuthenticationException {
    public InvalidInputException(String message) {
        super(message);
    }
}
