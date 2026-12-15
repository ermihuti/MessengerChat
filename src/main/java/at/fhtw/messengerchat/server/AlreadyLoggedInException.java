package at.fhtw.messengerchat.server;

public class AlreadyLoggedInException extends AuthenticationException {
    public AlreadyLoggedInException(String username) {
        super("'" + username + "' ist bereits eingeloggt");
    }
}
