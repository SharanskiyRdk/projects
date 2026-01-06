package server;

import client.Role;
import common.Message;
import common.MessageType;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

public class ClientHandler extends Thread {
    private static final AtomicInteger ID_GENERATOR = new AtomicInteger(1);

    private final Socket socket;
    private final Server server;
    private final ObjectInputStream in;
    private final ObjectOutputStream out;
    private final int clientId;

    private Role role;
    private String playerName;
    private boolean isReady = false;

    public ClientHandler(Socket socket, Server server) {
        this.socket = socket;
        this.server = server;
        this.clientId = ID_GENERATOR.getAndIncrement();
        this.playerName = "Игрок" + clientId;

        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
        } catch (Exception e) {
            throw new RuntimeException("Error creating streams for client " + clientId, e);
        }
    }

    public void send(Message msg) {
        try {
            if (out != null && socket != null && !socket.isClosed()) {
                out.writeObject(msg);
                out.flush();
            }
        } catch (Exception e) {
            System.err.println("Send error to client " + clientId + " (" + playerName + "): " + e.getMessage());
        }
    }

    @Override
    public void run() {
        try {
            processClientMessages();
        } catch (Exception e) {
            System.out.println("Client " + clientId + " (" + playerName + ") disconnected: " + e.getMessage());
        } finally {
            cleanup();
        }
    }

    private void processClientMessages() throws Exception {
        while (true) {
            Message msg = (Message) in.readObject();
            processMessage(msg);
        }
    }

    private void processMessage(Message msg) {
        switch (msg.getType()) {
            case JOIN -> handleJoinMessage(msg);
            case READY -> handleReadyMessage();
            case DRAW_DATA -> handleDrawDataMessage(msg);
            case JUDGE_SCORE -> handleJudgeScoreMessage(msg);
            case CHAT_MESSAGE -> handleChatMessage(msg);
            case ARTIST_CHAT -> handleArtistChatMessage(msg);
            default -> handleUnknownMessage(msg);
        }
    }

    private void handleJoinMessage(Message msg) {
        String newName = (String) msg.getData();
        if (isValidName(newName)) {
            this.playerName = newName.trim();
        }

        send(new Message(MessageType.WELCOME,
                "Добро пожаловать, " + playerName + "!\nВаш ID: " + clientId));

        server.updatePlayerLists();
    }

    private void handleReadyMessage() {
        server.playerReady(this);
    }

    private void handleDrawDataMessage(Message msg) {
        byte[] imgBytes = (byte[]) msg.getData();
        if (imgBytes != null) {
            server.receiveDrawing(clientId, imgBytes);
        } else {
            System.err.println("Empty drawing received from client " + clientId);
        }
    }

    private void handleJudgeScoreMessage(Message msg) {
        try {
            int judgeScore = (int) msg.getData();
            server.receiveJudgeScore(judgeScore);
        } catch (ClassCastException e) {
            System.err.println("Invalid judge score format from client " + clientId);
        }
    }

    private void handleChatMessage(Message msg) {
        String chatMsg = (String) msg.getData();
        server.broadcast(new Message(MessageType.CHAT_MESSAGE, chatMsg));
    }

    private void handleArtistChatMessage(Message msg) {
        String artistChatMsg = (String) msg.getData();
        String formattedMessage = playerName + ": " + artistChatMsg;

        server.getClients().stream()
                .filter(c -> c.getRole() == Role.ARTIST && c.getClientId() != this.clientId)
                .forEach(c -> c.send(new Message(MessageType.ARTIST_CHAT, formattedMessage)));
    }

    private void handleUnknownMessage(Message msg) {
        System.out.println("Unhandled message type from client " + clientId + ": " + msg.getType());
    }

    private void cleanup() {
        server.removeClient(this);
        closeSocket();
    }

    private void closeSocket() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (Exception ex) {
            System.err.println("Error closing socket for client " + clientId);
        }
    }

    private boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty();
    }

    public void setRole(Role role) {
        this.role = role;
        System.out.println("Client " + clientId + " (" + playerName + ") assigned role: " + role);
    }

    public Role getRole() {
        return role;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String name) {
        this.playerName = name;
    }

    public int getClientId() {
        return clientId;
    }

    public boolean isReady() {
        return isReady;
    }

    public void setReady(boolean ready) {
        this.isReady = ready;
        System.out.println("Client " + clientId + " (" + playerName + ") ready status: " + ready);
    }
}