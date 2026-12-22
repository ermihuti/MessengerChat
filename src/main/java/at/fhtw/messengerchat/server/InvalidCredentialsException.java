package at.fhtw.messengerchat.server;

public class InvalidCredentialsException extends AuthenticationException {
    public InvalidCredentialsException() {
        super("Benutzername oder Passwort falsch");
    }
}