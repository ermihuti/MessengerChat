package at.fhtw.messengerchat.common;

import java.util.List;

public abstract class Message {
    private static final String SEPARATOR = "|";

    public abstract MessageType getType();

    protected abstract String[] getFields();

    public String serialize() {
        StringBuilder line = new StringBuilder(getType().name());
        for (String field : getFields()) {
            line.append(SEPARATOR).append(escape(field));
        }
        return line.toString();
    }

    @Override
    public String toString() {
        return serialize();
    }

    public static Message parse(String line) throws ProtocolException {
        if (line == null || line.isEmpty()) {
            throw new ProtocolException("Leere Nachricht");
        }
        String[] parts = line.split("\\|", -1);
        MessageType type = parseType(parts[0]);
        String[] fields = new String[parts.length - 1];
        for (int i = 1; i < parts.length; i++) {
            fields[i - 1] = unescape(parts[i]);
        }
        return switch (type) {
            case LOGIN -> {
                requireFields(type, fields, 2);
                yield new LoginMessage(fields[0], fields[1]);
            }
            case REGISTER -> {
                requireFields(type, fields, 2);
                yield new RegisterMessage(fields[0], fields[1]);
            }
            case SUCCESS -> {
                requireFields(type, fields, 1);
                yield new SuccessMessage(fields[0]);
            }
            case ERROR -> {
                requireFields(type, fields, 1);
                yield new ErrorMessage(fields[0]);
            }
            case CHAT -> {
                requireFields(type, fields, 3);
                yield new ChatMessage(fields[0], fields[1], fields[2]);
            }
            case USER_LIST -> new UserListMessage(List.of(fields));
        };
    }

    private static MessageType parseType(String name) throws ProtocolException {
        try {
            return MessageType.valueOf(name);
        } catch (IllegalArgumentException e) {
            throw new ProtocolException("Unbekannter Nachrichtentyp: " + name, e);
        }
    }

    private static void requireFields(MessageType type, String[] fields, int expected) throws ProtocolException {
        if (fields.length != expected) {
            throw new ProtocolException(type + " erwartet " + expected + " Felder, erhalten: " + fields.length);
        }
    }

    private static String escape(String value) {
        StringBuilder result = new StringBuilder();
        for (char c : value.toCharArray()) {
            switch (c) {
                case '\\' -> result.append("\\\\");
                case '|' -> result.append("\\p");
                case '\n' -> result.append("\\n");
                case '\r' -> result.append("\\r");
                default -> result.append(c);
            }
        }
        return result.toString();
    }

    private static String unescape(String value) throws ProtocolException {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c != '\\') {
                result.append(c);
                continue;
            }
            if (++i == value.length()) {
                throw new ProtocolException("Unvollständige Escape-Sequenz");
            }
            switch (value.charAt(i)) {
                case '\\' -> result.append('\\');
                case 'p' -> result.append('|');
                case 'n' -> result.append('\n');
                case 'r' -> result.append('\r');
                default -> throw new ProtocolException("Ungültige Escape-Sequenz: \\" + value.charAt(i));
            }
        }
        return result.toString();
    }
}