package at.fhtw.messengerchat.server;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserStore {
    private static final String FIELD_SEPARATOR = ";";
    private static final int MIN_USERNAME_LENGTH = 3;
    private static final int MAX_USERNAME_LENGTH = 20;
    private static final int MIN_PASSWORD_LENGTH = 4;

    private final Path file;
    private final Map<String, String> users = new HashMap<>();

    public UserStore(Path file) throws IOException {
        this.file = file;
        load();
    }

    public synchronized void register(String username, String password) throws AuthenticationException {
        validate(username, password);
        if (users.containsKey(username)) {
            throw new UserAlreadyExistsException(username);
        }
        users.put(username, password);
        try {
            save();
        } catch (IOException e) {
            users.remove(username);
            throw new AuthenticationException("Benutzer konnte nicht gespeichert werden", e);
        }
    }

    public synchronized void login(String username, String password) throws AuthenticationException {
        String storedPassword = users.get(username);
        if (storedPassword == null || !storedPassword.equals(password)) {
            throw new AuthenticationException("Benutzername oder Passwort falsch");
        }
    }

    private void validate(String username, String password) throws AuthenticationException {
        if (username.length() < MIN_USERNAME_LENGTH || username.length() > MAX_USERNAME_LENGTH) {
            throw new AuthenticationException("Der Benutzername braucht " + MIN_USERNAME_LENGTH + " bis "
                    + MAX_USERNAME_LENGTH + " Zeichen");
        }
        if (!username.matches("[A-Za-z0-9_]+")) {
            throw new AuthenticationException("Der Benutzername darf nur Buchstaben, Ziffern und _ enthalten");
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new AuthenticationException("Das Passwort braucht mindestens " + MIN_PASSWORD_LENGTH + " Zeichen");
        }
        if (password.contains("\n") || password.contains("\r")) {
            throw new AuthenticationException("Das Passwort darf keine Zeilenumbrüche enthalten");
        }
    }

    private void load() throws IOException {
        if (!Files.exists(file)) {
            return;
        }
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split(FIELD_SEPARATOR, 2);
            if (parts.length == 2) {
                users.put(parts[0], parts[1]);
            } else {
                System.err.println("Ungültige Zeile in " + file + " übersprungen");
            }
        }
    }

    private void save() throws IOException {
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, String> entry : users.entrySet()) {
            lines.add(entry.getKey() + FIELD_SEPARATOR + entry.getValue());
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }
}
