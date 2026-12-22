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
    private final Map<String, StoredUser> users = new HashMap<>();

    public UserStore(Path file) throws IOException {
        this.file = file;
        load();
    }

    public synchronized void register(String username, String password) throws AuthenticationException {
        validate(username, password);
        if (users.containsKey(username)) {
            throw new UserAlreadyExistsException(username);
        }
        String salt = PasswordHasher.generateSalt();
        users.put(username, new StoredUser(salt, PasswordHasher.hash(password, salt)));
        try {
            save();
        } catch (IOException e) {
            users.remove(username);
            throw new AuthenticationException("Benutzer konnte nicht gespeichert werden", e);
        }
    }

    public synchronized void login(String username, String password) throws AuthenticationException {
        StoredUser user = users.get(username);
        if (user == null || !user.matches(password)) {
            throw new InvalidCredentialsException();
        }
    }

    private void validate(String username, String password) throws InvalidInputException {
        if (username.length() < MIN_USERNAME_LENGTH || username.length() > MAX_USERNAME_LENGTH) {
            throw new InvalidInputException("Der Benutzername braucht " + MIN_USERNAME_LENGTH + " bis "
                    + MAX_USERNAME_LENGTH + " Zeichen");
        }
        if (!username.matches("[A-Za-z0-9_]+")) {
            throw new InvalidInputException("Der Benutzername darf nur Buchstaben, Ziffern und _ enthalten");
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new InvalidInputException("Das Passwort braucht mindestens " + MIN_PASSWORD_LENGTH + " Zeichen");
        }
        if (password.contains("\n") || password.contains("\r")) {
            throw new InvalidInputException("Das Passwort darf keine Zeilenumbrüche enthalten");
        }
    }

    private void load() throws IOException {
        if (!Files.exists(file)) {
            return;
        }
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.trim().isEmpty()) {
                continue;
            }
            String[] parts = line.split(FIELD_SEPARATOR, 3);
            if (parts.length == 3) {
                users.put(parts[0], new StoredUser(parts[1], parts[2]));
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
        for (Map.Entry<String, StoredUser> entry : users.entrySet()) {
            StoredUser user = entry.getValue();
            lines.add(entry.getKey() + FIELD_SEPARATOR + user.salt + FIELD_SEPARATOR + user.hash);
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    private static class StoredUser {
        private final String salt;
        private final String hash;

        StoredUser(String salt, String hash) {
            this.salt = salt;
            this.hash = hash;
        }

        boolean matches(String password) {
            return PasswordHasher.matches(password, salt, hash);
        }
    }
}