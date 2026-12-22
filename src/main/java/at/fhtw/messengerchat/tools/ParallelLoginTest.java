package at.fhtw.messengerchat.tools;

import at.fhtw.messengerchat.common.ErrorMessage;
import at.fhtw.messengerchat.common.LoginMessage;
import at.fhtw.messengerchat.common.Message;
import at.fhtw.messengerchat.common.Protocol;
import at.fhtw.messengerchat.common.ProtocolException;
import at.fhtw.messengerchat.common.RegisterMessage;
import at.fhtw.messengerchat.common.SuccessMessage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ParallelLoginTest {
    private static final int CLIENT_COUNT = 20;
    private static final String PASSWORD = "passwort123";
    private static final int TIMEOUT_MS = 5000;

    public static void main(String[] args) throws InterruptedException {
        AtomicInteger successes = new AtomicInteger();
        AtomicInteger failures = new AtomicInteger();
        List<Thread> threads = new ArrayList<>();

        for (int i = 1; i <= CLIENT_COUNT; i++) {
            final String username = "load_user" + i;
            Thread thread = new Thread(() -> {
                if (loginParallel(username)) {
                    successes.incrementAndGet();
                } else {
                    failures.incrementAndGet();
                }
            });
            threads.add(thread);
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println("Parallele Logins erfolgreich: " + successes.get() + ", fehlgeschlagen: " + failures.get());
        System.out.println("Falsches Passwort wird abgelehnt: " + wrongPasswordIsRejected("load_user1"));
    }

    private static boolean loginParallel(String username) {
        try (Socket socket = new Socket(Protocol.DEFAULT_HOST, Protocol.DEFAULT_PORT)) {
            socket.setSoTimeout(TIMEOUT_MS);
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter writer = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

            request(reader, writer, new RegisterMessage(username, PASSWORD));
            Message response = request(reader, writer, new LoginMessage(username, PASSWORD));
            Thread.sleep(1000);
            return response instanceof SuccessMessage;
        } catch (IOException | ProtocolException e) {
            System.err.println(username + ": " + e.getMessage());
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static boolean wrongPasswordIsRejected(String username) {
        try (Socket socket = new Socket(Protocol.DEFAULT_HOST, Protocol.DEFAULT_PORT)) {
            socket.setSoTimeout(TIMEOUT_MS);
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter writer = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            Message response = request(reader, writer, new LoginMessage(username, "falsch"));
            return response instanceof ErrorMessage;
        } catch (IOException | ProtocolException e) {
            System.err.println(username + ": " + e.getMessage());
            return false;
        }
    }

    private static Message request(BufferedReader reader, PrintWriter writer, Message message)
            throws IOException, ProtocolException {
        writer.println(message.serialize());
        while (true) {
            String line = reader.readLine();
            if (line == null) {
                throw new IOException("Verbindung vom Server geschlossen");
            }
            Message response = Message.parse(line);
            if (response instanceof SuccessMessage || response instanceof ErrorMessage) {
                return response;
            }
        }
    }
}
