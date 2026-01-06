package client;

import common.Message;
import common.MessageType;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Client {
    private Socket socket;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private Role role;
    private String playerName;

    private JFrame mainFrame;
    private JTextArea statusArea;
    private JTextArea chatArea;
    private JTextArea playersArea;
    private JTextField chatInputField;

    private Timer animationTimer;
    private double compassAngle = 0;
    private int timeLeft = 0;
    private boolean isGameActive = false;

    private String currentTheme;

    private DrawingWindow drawingWindow;
    private ArtistChatWindow artistChatWindow;
    private JudgeRatingWindow judgeRatingWindow;
    private JFrame judgeWaitingWindow;

    private int totalGames = 0;
    private int totalScore = 0;
    private int bestScore = 0;
    private double averageScore = 0;
    private int currentScore = 0;

    private JLabel scoreLabel;
    private JButton readyButton;

    public boolean connect(String host, int port, String name) {
        this.playerName = name;
        try {
            socket = new Socket(host, port);
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());

            send(new Message(MessageType.JOIN, name));
            return true;

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Не удалось подключиться к серверу",
                    "Ошибка подключения",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public void start() {
        createMainWindow();
        startReceiving();
    }

    private void openDrawingWindow(String stageInfo) {
        SwingUtilities.invokeLater(() -> {
            if (drawingWindow != null) {
                drawingWindow.dispose();
            }
            drawingWindow = new DrawingWindow(this, currentTheme, stageInfo, 200);
            drawingWindow.setVisible(true);

            if (role == Role.ARTIST) {
                openArtistChat();
            }
        });
    }

    private void openArtistChat() {
        SwingUtilities.invokeLater(() -> {
            if (artistChatWindow == null || !artistChatWindow.isVisible()) {
                artistChatWindow = new ArtistChatWindow(this, playerName);
            }
        });
    }

    private void createMainWindow() {
        mainFrame = new JFrame("Художественная Игра - " + playerName);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1000, 700);
        mainFrame.setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(40, 40, 50));
        topPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel titleLabel = new JLabel("🎨 ART SYNC", SwingConstants.LEFT);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(100, 149, 237));

        topPanel.add(titleLabel, BorderLayout.WEST);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(350);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(new Color(30, 30, 40));

        JPanel compassPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                int centerX = getWidth() / 2;
                int centerY = getHeight() / 2;
                int radius = Math.min(getWidth(), getHeight()) / 3;

                g2d.setColor(new Color(40, 40, 50));
                g2d.fillRect(0, 0, getWidth(), getHeight());

                g2d.setColor(new Color(70, 130, 180));
                g2d.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);

                AffineTransform oldTransform = g2d.getTransform();
                g2d.rotate(compassAngle, centerX, centerY);

                g2d.setColor(Color.RED);

                int[] xPoints = {centerX, centerX - 10, centerX + 10};
                int[] yPoints = {centerY - radius + 20, centerY - radius + 50, centerY - radius + 50};
                g2d.fillPolygon(xPoints, yPoints, 3);

                g2d.setTransform(oldTransform);

                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, 18));
                String timeText = String.format("%02d:%02d", timeLeft / 60, timeLeft % 60);
                g2d.drawString(timeText, centerX - 25, centerY + radius + 40);

                String status = isGameActive ? "ИГРА ИДЕТ" : "ОЖИДАНИЕ";
                g2d.setFont(new Font("Arial", Font.BOLD, 16));
                g2d.setColor(isGameActive ? new Color(34, 139, 34) : new Color(180, 180, 180));
                g2d.drawString(status, centerX - 40, centerY + radius + 70);
            }
        };

        compassPanel.setPreferredSize(new Dimension(320, 380));

        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBorder(BorderFactory.createTitledBorder("Информация"));
        infoPanel.setBackground(new Color(50, 50, 60));
        infoPanel.setForeground(Color.WHITE);

        statusArea = new JTextArea();
        statusArea.setEditable(false);
        statusArea.setLineWrap(true);
        statusArea.setWrapStyleWord(true);
        statusArea.setBackground(new Color(40, 40, 50));
        statusArea.setForeground(Color.WHITE);
        statusArea.setText("Добро пожаловать, " + playerName + "!\n\n" +
                "Ожидание подключения игроков...\n\n" +
                "Нажмите 'Готов' для начала игры.");

        JScrollPane statusScroll = new JScrollPane(statusArea);
        statusScroll.setPreferredSize(new Dimension(320, 200));

        infoPanel.add(statusScroll, BorderLayout.CENTER);

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statsPanel.setBackground(new Color(40, 40, 50));

        scoreLabel = new JLabel();
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 14));
        scoreLabel.setForeground(Color.WHITE);
        updateScoreDisplay();

        statsPanel.add(scoreLabel);

        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(statsPanel, BorderLayout.EAST);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        buttonPanel.setBackground(new Color(50, 50, 60));

        readyButton = new JButton("ГОТОВ К ИГРЕ");
        readyButton.setBackground(new Color(50, 150, 50));
        readyButton.setForeground(Color.WHITE);
        readyButton.setFont(new Font("Arial", Font.BOLD, 14));
        readyButton.addActionListener(e -> {
            send(new Message(MessageType.READY, "ready"));
            readyButton.setEnabled(false);
            readyButton.setText("ОЖИДАНИЕ...");
        });

        JButton disconnectButton = new JButton("ВЫЙТИ");
        disconnectButton.setBackground(new Color(220, 50, 50));
        disconnectButton.setForeground(Color.WHITE);
        disconnectButton.setFont(new Font("Arial", Font.BOLD, 14));
        disconnectButton.addActionListener(e -> {
            disconnect();
        });

        buttonPanel.add(readyButton);
        buttonPanel.add(disconnectButton);
        infoPanel.add(buttonPanel, BorderLayout.SOUTH);

        leftPanel.add(compassPanel, BorderLayout.NORTH);
        leftPanel.add(infoPanel, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(new Color(30, 30, 40));

        JPanel playersPanel = new JPanel(new BorderLayout());
        playersPanel.setBorder(BorderFactory.createTitledBorder("Игроки онлайн"));
        playersPanel.setBackground(new Color(50, 50, 60));
        playersPanel.setForeground(Color.WHITE);

        playersArea = new JTextArea();
        playersArea.setEditable(false);
        playersArea.setLineWrap(true);
        playersArea.setWrapStyleWord(true);
        playersArea.setBackground(new Color(40, 40, 50));
        playersArea.setForeground(Color.WHITE);
        playersArea.setText("Список игроков:\n\nОжидание подключения...");

        JScrollPane playersScroll = new JScrollPane(playersArea);
        playersScroll.setPreferredSize(new Dimension(300, 150));

        playersPanel.add(playersScroll, BorderLayout.CENTER);

        JPanel chatPanel = new JPanel(new BorderLayout());
        chatPanel.setBorder(BorderFactory.createTitledBorder("Общий чат"));
        chatPanel.setBackground(new Color(50, 50, 60));
        chatPanel.setForeground(Color.WHITE);

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setBackground(new Color(40, 40, 50));
        chatArea.setForeground(Color.WHITE);
        JScrollPane chatScroll = new JScrollPane(chatArea);

        JPanel chatInputPanel = new JPanel(new BorderLayout(5, 5));
        chatInputPanel.setBackground(new Color(50, 50, 60));

        chatInputField = new JTextField();
        chatInputField.setBackground(new Color(60, 60, 70));
        chatInputField.setForeground(Color.WHITE);
        chatInputField.setBorder(new EmptyBorder(5, 10, 5, 10));

        JButton sendButton = new JButton("Отпр.");
        sendButton.setBackground(new Color(70, 130, 180));
        sendButton.setForeground(Color.WHITE);
        sendButton.setPreferredSize(new Dimension(80, 30));
        sendButton.setFont(new Font("Arial", Font.BOLD, 12));

        sendButton.addActionListener(e -> sendChatMessage());
        chatInputField.addActionListener(e -> sendChatMessage());

        chatInputPanel.add(chatInputField, BorderLayout.CENTER);
        chatInputPanel.add(sendButton, BorderLayout.EAST);

        chatPanel.add(chatScroll, BorderLayout.CENTER);
        chatPanel.add(chatInputPanel, BorderLayout.SOUTH);

        rightPanel.add(playersPanel, BorderLayout.NORTH);
        rightPanel.add(chatPanel, BorderLayout.CENTER);

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);

        mainFrame.add(topPanel, BorderLayout.NORTH);
        mainFrame.add(splitPane, BorderLayout.CENTER);

        animationTimer = new Timer(50, e -> {
            compassAngle += 0.02;
            if (compassAngle > 2 * Math.PI) {
                compassAngle = 0;
            }
            compassPanel.repaint();
        });
        animationTimer.start();

        mainFrame.setLocationRelativeTo(null);
        mainFrame.setVisible(true);
    }

    private void resetReadyButton() {
        SwingUtilities.invokeLater(() -> {
            if (readyButton != null) {
                readyButton.setEnabled(true);
                readyButton.setText("ГОТОВ К ИГРЕ");
                readyButton.setBackground(new Color(50, 150, 50));
            }
        });
    }

    private void sendChatMessage() {
        String message = chatInputField.getText().trim();
        if (!message.isEmpty()) {
            send(new Message(MessageType.CHAT_MESSAGE, playerName + ": " + message));
            chatInputField.setText("");
        }
    }

    private void updatePlayersList(List<String> players) {
        SwingUtilities.invokeLater(() -> {
            StringBuilder playerListText = new StringBuilder("Игроки онлайн (" + players.size() + "):\n");
            playerListText.append("─────────────────\n\n");

            for (String player : players) {
                if (player.contains(playerName)) {
                    playerListText.append("➤ ").append(player).append(" (Вы)\n");
                } else {
                    playerListText.append("• ").append(player).append("\n");
                }
            }

            playersArea.setText(playerListText.toString());
        });
    }

    public void send(Message msg) {
        try {
            out.writeObject(msg);
            out.flush();
        } catch (Exception e) {
            System.err.println("Ошибка отправки сообщения");
        }
    }

    public void startReceiving() {
        new Thread(() -> {
            try {
                while (true) {
                    try {
                        Message msg = (Message) in.readObject();
                        SwingUtilities.invokeLater(() -> handleMessage(msg));
                    } catch (Exception e) {
                        SwingUtilities.invokeLater(() -> {
                            JOptionPane.showMessageDialog(mainFrame,
                                    "Соединение с сервером потеряно",
                                    "Ошибка",
                                    JOptionPane.ERROR_MESSAGE);
                            mainFrame.dispose();
                        });
                        break;
                    }
                }
            } catch (Exception e) {
                System.err.println("Ошибка соединения");
            }
        }).start();
    }

    private void handleMessage(Message msg) {
        try {
            switch (msg.getType()) {
                case WELCOME:
                    String welcomeMsg = (String) msg.getData();
                    statusArea.setText("Добро пожаловать, " + playerName + "!\n\n" + welcomeMsg);
                    break;

                case ARTIST_CHAT:
                    String artistChatMsg = (String) msg.getData();
                    if (artistChatWindow != null) {
                        if (artistChatMsg.contains(":")) {
                            String[] parts = artistChatMsg.split(":", 2);
                            if (parts.length == 2) {
                                artistChatWindow.addMessage(parts[0].trim(), parts[1].trim());
                            } else {
                                artistChatWindow.addMessage("Художник", artistChatMsg);
                            }
                        } else {
                            artistChatWindow.addMessage("Художник", artistChatMsg);
                        }
                    } else if (role == Role.ARTIST) {
                        openArtistChat();
                        if (artistChatWindow != null) {
                            artistChatWindow.addMessage("Художник", artistChatMsg);
                        }
                    }
                    break;

                case LOBBY_INFO:
                    String lobbyInfo = (String) msg.getData();
                    statusArea.append("\n\n" + lobbyInfo);
                    break;

                case RESET_READY:
                    resetReadyButton();
                    statusArea.append("\n\n✅ Игра завершена! Нажмите 'Готов' для новой игры.");
                    break;

                case ASSIGN_ROLE:
                    role = (Role) msg.getData();
                    String roleText = (role == Role.ARTIST) ? "ХУДОЖНИК" : "ОЦЕНЩИК";
                    statusArea.append("\n\nВаша роль: " + roleText);
                    JOptionPane.showMessageDialog(mainFrame,
                            "Ваша роль: " + roleText,
                            "Назначение роли",
                            JOptionPane.INFORMATION_MESSAGE);
                    break;

                case THEME_ASSIGNMENT:
                    currentTheme = (String) msg.getData();
                    statusArea.append("\n\nВаша тема: " + currentTheme);
                    JOptionPane.showMessageDialog(mainFrame,
                            "🎨 Ваша тема для рисования:\n\n" + currentTheme,
                            "Тема назначена",
                            JOptionPane.INFORMATION_MESSAGE);
                    break;

                case STAGE_START:
                    String stageInfo = (String) msg.getData();
                    if (role == Role.ARTIST) {
                        openDrawingWindow(stageInfo);
                    }
                    break;

                case JUDGE_WAITING:
                    String waitingMsg = (String) msg.getData();
                    if (role == Role.JUDGE) {
                        openJudgeWaitingWindow(waitingMsg);
                    }
                    break;

                case PLAYER_LIST:
                    @SuppressWarnings("unchecked")
                    List<String> players = (List<String>) msg.getData();
                    updatePlayersList(players);
                    break;

                case STATUS_UPDATE:
                    String statusUpdate = (String) msg.getData();
                    statusArea.append("\n" + statusUpdate);
                    break;

                case GAME_START:
                    isGameActive = true;
                    statusArea.append("\n\n🎮 Игра началась!");
                    mainFrame.repaint();
                    break;

                case TIMER_UPDATE:
                    timeLeft = (Integer) msg.getData();
                    mainFrame.repaint();
                    break;

                case FINAL_IMAGE:
                    byte[] imgBytes = (byte[]) msg.getData();
                    if (role == Role.JUDGE) {
                        closeJudgeWaitingWindow();
                        openJudgeRatingWindow(imgBytes);
                    }
                    break;

                case STAGE_END:
                    String stageEndMsg = (String) msg.getData();
                    statusArea.append("\n\n" + stageEndMsg);
                    if (role == Role.ARTIST && drawingWindow != null) {
                        drawingWindow.dispose();
                    }
                    break;

                case GAME_END:
                    String result = (String) msg.getData();
                    showGameResult(result);
                    break;

                case CHAT_MESSAGE:
                    String chatMsg = (String) msg.getData();
                    chatArea.append("\n" + chatMsg);
                    chatArea.setCaretPosition(chatArea.getDocument().getLength());
                    break;

                case PLAYER_STATS:
                    @SuppressWarnings("unchecked")
                    Map<String, Object> stats = (Map<String, Object>) msg.getData();
                    updatePlayerStats(stats);
                    break;
            }
        } catch (Exception e) {
            System.err.println("Ошибка обработки сообщения");
        }
    }

    private void openJudgeWaitingWindow(String message) {
        SwingUtilities.invokeLater(() -> {
            judgeWaitingWindow = new JFrame("Оценщик - Ожидание");
            judgeWaitingWindow.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            judgeWaitingWindow.setSize(400, 200);
            judgeWaitingWindow.setLayout(new BorderLayout());

            JPanel centerPanel = new JPanel(new BorderLayout());
            centerPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
            centerPanel.setBackground(new Color(40, 40, 50));

            JLabel titleLabel = new JLabel("Вы - ОЦЕНЩИК", SwingConstants.CENTER);
            titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
            titleLabel.setForeground(new Color(220, 20, 60));

            JLabel statusLabel = new JLabel(message, SwingConstants.CENTER);
            statusLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            statusLabel.setForeground(Color.WHITE);

            centerPanel.add(titleLabel, BorderLayout.NORTH);
            centerPanel.add(statusLabel, BorderLayout.CENTER);

            judgeWaitingWindow.add(centerPanel, BorderLayout.CENTER);
            judgeWaitingWindow.setLocationRelativeTo(mainFrame);
            judgeWaitingWindow.setVisible(true);
        });
    }

    private void closeJudgeWaitingWindow() {
        if (judgeWaitingWindow != null) {
            judgeWaitingWindow.dispose();
            judgeWaitingWindow = null;
        }
    }

    private void openJudgeRatingWindow(byte[] imageBytes) {
        SwingUtilities.invokeLater(() -> {
            judgeRatingWindow = new JudgeRatingWindow(this, imageBytes, currentTheme);
        });
    }

    private void showGameResult(String result) {
        JTextArea resultArea = new JTextArea(result);
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        resultArea.setBackground(new Color(30, 30, 40));
        resultArea.setForeground(Color.WHITE);
        resultArea.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setPreferredSize(new Dimension(700, 500));

        JOptionPane.showMessageDialog(mainFrame, scrollPane,
                "🎉 Результаты игры", JOptionPane.INFORMATION_MESSAGE);

        resetForNewGame();
    }

    private void resetForNewGame() {
        isGameActive = false;
        role = null;
        currentTheme = null;
        timeLeft = 0;

        if (drawingWindow != null) drawingWindow.dispose();
        if (artistChatWindow != null) {
            artistChatWindow.dispose();
            artistChatWindow = null;
        }
        if (judgeRatingWindow != null) judgeRatingWindow.dispose();
        closeJudgeWaitingWindow();

        resetReadyButton();

        statusArea.append("\n\nИгра завершена. Можете начать новую игру!");
    }

    private void disconnect() {
        try {
            if (socket != null) socket.close();
            if (animationTimer != null) animationTimer.stop();
            mainFrame.dispose();
        } catch (Exception e) {
            System.err.println("Ошибка при отключении");
        }
    }

    private void updateScoreDisplay() {
        String html = String.format(
                "<html>" +
                        "<div style='text-align: right;'>" +
                        "<span style='color: #FFD700;'>🎮 Игр: <b>%d</b></span><br>" +
                        "<span style='color: #32CD32;'>💰 Очков: <b>%d</b></span><br>" +
                        "<span style='color: #FF4500;'>⭐ Лучший: <b>%d</b></span><br>" +
                        "<span style='color: #1E90FF;'>📊 Средний: <b>%.1f</b></span><br>" +
                        "<span style='color: #FF69B4;'>🎯 Текущие: <b>%d</b></span>" +
                        "</div>" +
                        "</html>",
                totalGames, totalScore, bestScore, averageScore, currentScore
        );
        scoreLabel.setText(html);
    }

    private void updatePlayerStats(Map<String, Object> stats) {
        if (stats != null) {
            totalGames = (int) stats.getOrDefault("totalGames", 0);
            totalScore = (int) stats.getOrDefault("totalScore", 0);
            bestScore = (int) stats.getOrDefault("bestScore", 0);
            averageScore = (double) stats.getOrDefault("averageScore", 0.0);
            currentScore = (int) stats.getOrDefault("currentScore", 0);
            updateScoreDisplay();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String name = JOptionPane.showInputDialog(null,
                    "Введите ваше имя для игры:",
                    "ArtSync - Вход в игру",
                    JOptionPane.QUESTION_MESSAGE);

            if (name == null) {
                return;
            }

            if (name.trim().isEmpty()) {
                name = "Игрок" + (int)(Math.random() * 1000);
            }

            Client client = new Client();
            if (client.connect("localhost", 5000, name)) {
                client.start();
            }
        });
    }
}