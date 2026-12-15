package at.fhtw.messengerchat.server;

public class UserAlreadyExistsException extends AuthenticationException {
    public UserAlreadyExistsException(String username) {
        super("Benutzername '" + username + "' ist bereits vergeben");
    }
}