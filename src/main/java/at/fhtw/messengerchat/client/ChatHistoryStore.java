package at.fhtw.messengerchat.client;

import at.fhtw.messengerchat.common.ChatMessage;
import at.fhtw.messengerchat.common.Message;
import at.fhtw.messengerchat.common.ProtocolException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class ChatHistoryStore {
    private final Path directory;

    public ChatHistoryStore(Path directory) {
        this.directory = directory;
    }

    public List<ChatMessage> load(String partner) throws IOException {
        List<ChatMessage> history = new ArrayList<>();
        Path file = fileFor(partner);
        if (!Files.exists(file)) {
            return history;
        }
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            try {
                if (Message.parse(line) instanceof ChatMessage chat) {
                    history.add(chat);
                }
            } catch (ProtocolException e) {
                System.err.println("Ungültige Zeile in " + file + " übersprungen");
            }
        }
        return history;
    }

    public synchronized void append(String partner, ChatMessage message) throws IOException {
        Files.createDirectories(directory);
        Files.writeString(fileFor(partner), message.serialize() + System.lineSeparator(),
                StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    private Path fileFor(String partner) {
        return directory.resolve(partner + ".txt");
    }
}
