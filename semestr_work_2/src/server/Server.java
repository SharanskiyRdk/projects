package server;

import client.Role;
import common.Message;
import common.MessageType;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;

public class Server {
    private static final int PORT = 5000;
    private static final int MAX_PLAYERS = 6;
    private static final int MIN_DRAW_TIME = 100;
    private static final int MAX_DRAW_TIME = 200;

    private List<ClientHandler> clients = new ArrayList<>();
    private Map<Integer, byte[]> artistDrawings = new ConcurrentHashMap<>();
    private Map<Integer, PlayerStats> playerStats = new ConcurrentHashMap<>();
    private Map<Integer, Integer> currentScores = new ConcurrentHashMap<>();

    private boolean gameCompletedSuccessfully = false;

    private List<String> themes = Arrays.asList(
            "Космическое приключение", "Подводный мир будущего",
            "Магический лес с говорящими животными", "Город в облаках",
            "Путешествие во времени", "Тайная лаборатория ученого",
            "Пиратский остров с сокровищами", "Загадочные руины древней цивилизации",
            "Цирк с необычными артистами", "Королевство сладостей"
    );

    private String currentTheme;
    private int canvasWidth = 800;
    private int canvasHeight = 600;
    private TimerTask timerTask;
    private Timer timer;
    private int timeLeft = MAX_DRAW_TIME;
    private boolean isDrawingPhase = false;
    private ClientHandler judge;

    private Map<Integer, Integer> artistScores = new ConcurrentHashMap<>();
    private int judgeScore = -1;

    public void start() {
        System.out.println("Сервер запущен на порту " + PORT);

        clearOldStats();
        loadPlayerStats();

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Новый клиент подключен: " + socket.getInetAddress());

                if (clients.size() >= MAX_PLAYERS) {
                    ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                    out.writeObject(new Message(MessageType.ERROR, "Лобби заполнено"));
                    socket.close();
                    continue;
                }

                ClientHandler handler = new ClientHandler(socket, this);
                clients.add(handler);
                handler.start();

                broadcastPlayerList();
                broadcastLobbyInfo();
            }
        } catch (Exception e) {
            System.err.println("Ошибка сервера: " + e.getMessage());
        }
    }

    private void clearOldStats() {
        File statsFile = new File("player_stats.dat");
        if (statsFile.exists()) {
            try {
                statsFile.delete();
                System.out.println("Старая статистика удалена");
            } catch (Exception e) {
                System.err.println("Не удалось удалить файл статистики: " + e.getMessage());
            }
        }
        playerStats = new ConcurrentHashMap<>();
    }

    private void broadcastLobbyInfo() {
        int neededPlayers = Math.max(0, 3 - clients.size());
        String info = String.format(
                "В лобби: %d/%d игроков\n%s",
                clients.size(), MAX_PLAYERS,
                neededPlayers > 0 ? "Нужно еще " + neededPlayers + " игрока(ов)" : "Можно начинать!"
        );
        broadcast(new Message(MessageType.LOBBY_INFO, info));
    }

    public void broadcast(Message message) {
        for (ClientHandler client : clients) {
            try {
                client.send(message);
            } catch (Exception e) {
                System.err.println("Ошибка отправки сообщения клиенту: " + e.getMessage());
            }
        }
    }

    public void broadcastToArtists(Message message) {
        for (ClientHandler client : clients) {
            if (client.getRole() == Role.ARTIST) {
                try {
                    client.send(message);
                } catch (Exception e) {
                    System.err.println("Ошибка отправки художнику: " + e.getMessage());
                }
            }
        }
    }

    private void broadcastPlayerList() {
        List<String> playerNames = new ArrayList<>();
        for (ClientHandler client : clients) {
            String status = client.isReady() ? "✓" : "○";
            String name = client.getPlayerName();

            if (client.getRole() != null) {
                name += " (" + client.getRole().toString() + ")";
            }
            playerNames.add(status + " " + name);
        }
        broadcast(new Message(MessageType.PLAYER_LIST, playerNames));
    }

    public synchronized void playerReady(ClientHandler client) {
        if (client.isReady()) {
            return;
        }

        client.setReady(true);
        System.out.println("Игрок " + client.getPlayerName() + " готов");

        broadcastPlayerList();

        long readyCount = clients.stream().filter(ClientHandler::isReady).count();
        if (readyCount == clients.size() && clients.size() >= 2) {
            startGame();
        } else {
            broadcast(new Message(MessageType.STATUS_UPDATE,
                    "Готовы: " + readyCount + "/" + clients.size() + " игроков"));
        }
    }

    public synchronized void startGame() {
        System.out.println("Начало игры с " + clients.size() + " игроками");

        if (clients.size() < 2) {
            broadcast(new Message(MessageType.STATUS_UPDATE,
                    "Нужно минимум 2 игрока для начала игры!"));

            for (ClientHandler client : clients) {
                client.setReady(false);
            }
            broadcastPlayerList();
            return;
        }

        Random rand = new Random();
        int judgeIndex = rand.nextInt(clients.size());
        currentTheme = themes.get(rand.nextInt(themes.size()));

        for (int i = 0; i < clients.size(); i++) {
            Role role = (i == judgeIndex) ? Role.JUDGE : Role.ARTIST;
            ClientHandler client = clients.get(i);
            client.setRole(role);

            if (role == Role.JUDGE) {
                judge = client;
                client.send(new Message(MessageType.ASSIGN_ROLE, role));
                client.send(new Message(MessageType.THEME_ASSIGNMENT, currentTheme));
                client.send(new Message(MessageType.JUDGE_INFO,
                        "Вы - оценщик! Тема рисунка: " + currentTheme));
            } else {
                client.send(new Message(MessageType.ASSIGN_ROLE, role));
                client.send(new Message(MessageType.THEME_ASSIGNMENT, currentTheme));
            }
        }

        artistDrawings.clear();
        artistScores.clear();
        judgeScore = -1;

        broadcast(new Message(MessageType.GAME_START,
                "Игра началась! Тема: " + currentTheme));

        Timer startTimer = new Timer();
        startTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                startDrawingPhase();
            }
        }, 2000);
    }

    private void startDrawingPhase() {
        System.out.println("Начало фазы рисования");
        isDrawingPhase = true;
        timeLeft = MAX_DRAW_TIME;
        artistDrawings.clear();

        String stageStartMessage =
                "🎨 НАЧИНАЕМ РИСОВАНИЕ! 🎨\n" +
                        "Тема: " + currentTheme + "\n" +
                        "⏰ У вас есть " + MAX_DRAW_TIME + " секунд (" + (MAX_DRAW_TIME/60) + " минут)\n" +
                        "✏️ Можно завершить досрочно через 1 минуту\n" +
                        "💡 Обсуждайте идеи в чате художников!";

        broadcastToArtists(new Message(MessageType.STAGE_START, stageStartMessage));

        if (judge != null) {
            judge.send(new Message(MessageType.JUDGE_WAITING,
                    "⚖️ ВЫ - ОЦЕНЩИК ⚖️\n" +
                            "Художники рисуют...\n" +
                            "Тема: " + currentTheme + "\n" +
                            "⏰ Ожидайте максимум " + (MAX_DRAW_TIME/60) + " минут\n" +
                            "📊 Затем оцените итоговый рисунок"));
        }

        timer = new Timer();
        timerTask = new TimerTask() {
            @Override
            public void run() {
                if (timeLeft > 0) {
                    broadcastToArtists(new Message(MessageType.TIMER_UPDATE, timeLeft));

                    if (timeLeft == MIN_DRAW_TIME) {
                        broadcastToArtists(new Message(MessageType.STATUS_UPDATE,
                                "Теперь можно завершить рисование досрочно!"));
                    }

                    timeLeft--;
                } else {
                    timerTask.cancel();
                    endDrawingPhase();
                }
            }
        };

        timer.scheduleAtFixedRate(timerTask, 0, 1000);
    }

    public void updatePlayerLists() {
        broadcastPlayerList();
    }

    public synchronized void receiveDrawing(int clientId, byte[] drawing) {
        System.out.println("Получен рисунок от клиента " + clientId);
        artistDrawings.put(clientId, drawing);

        long artistsCount = clients.stream()
                .filter(c -> c.getRole() == Role.ARTIST)
                .count();

        if (artistDrawings.size() == artistsCount) {
            if (timerTask != null) {
                timerTask.cancel();
                if (timer != null) {
                    timer.cancel();
                }
            }
            endDrawingPhase();
        }
    }

    public synchronized void receiveJudgeScore(int score) {
        judgeScore = score;
        System.out.println("Оценка от судьи: " + score);

        for (ClientHandler client : clients) {
            if (client.getRole() == Role.ARTIST) {
                artistScores.put(client.getClientId(), score);
            }
        }

        sendGameResults();
    }

    public PlayerStats getOrCreatePlayerStats(int playerId, String playerName) {
        return playerStats.computeIfAbsent(playerId, id -> new PlayerStats(id, playerName));
    }

    private void savePlayerStats() {
        try {
            File file = new File("player_stats.dat");
            ConcurrentHashMap<Integer, PlayerStats> statsCopy = new ConcurrentHashMap<>(playerStats);

            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file));
            oos.writeObject(statsCopy);
            oos.close();

            System.out.println("Статистика сохранена: " + playerStats.size() + " игроков");
        } catch (Exception e) {
            System.err.println("Ошибка сохранения статистики: " + e.getMessage());
        }
    }

    private void loadPlayerStats() {
        try {
            File file = new File("player_stats.dat");
            if (file.exists()) {
                ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file));
                Object obj = ois.readObject();

                if (obj instanceof ConcurrentHashMap) {
                    playerStats = (ConcurrentHashMap<Integer, PlayerStats>) obj;
                } else if (obj instanceof HashMap) {
                    HashMap<Integer, PlayerStats> temp = (HashMap<Integer, PlayerStats>) obj;
                    playerStats = new ConcurrentHashMap<>(temp);
                }
                ois.close();
                System.out.println("Загружена статистика для " + playerStats.size() + " игроков");
            }
        } catch (Exception e) {
            System.err.println("Ошибка загрузки статистики: " + e.getMessage());
            playerStats = new ConcurrentHashMap<>();
        }
    }

    private void sendGameResults() {
        gameCompletedSuccessfully = true;
        int maxJudgeScore = 10;
        int basePoints = 100;

        double scoreMultiplier = (double) judgeScore / maxJudgeScore;
        int totalPoints = (int) (basePoints * scoreMultiplier);

        int playersCount = clients.size();
        int pointsPerPlayer = totalPoints / playersCount;
        int remainingPoints = totalPoints % playersCount;

        int distributedPoints = 0;
        for (ClientHandler client : clients) {
            int playerPoints = pointsPerPlayer;

            if (remainingPoints > 0) {
                playerPoints += 1;
                remainingPoints--;
            }

            PlayerStats stats = getOrCreatePlayerStats(client.getClientId(), client.getPlayerName());
            stats.addGameScore(playerPoints);
            currentScores.put(client.getClientId(), playerPoints);
            distributedPoints += playerPoints;
        }

        StringBuilder result = new StringBuilder();
        result.append("═══════════════════════════════\n");
        result.append("           ИГРА ЗАВЕРШЕНА!          \n");
        result.append("═══════════════════════════════\n\n");
        result.append("🎨 Тема: ").append(currentTheme).append("\n");
        result.append("⚖️ Оценка судьи: ").append(judgeScore).append("/10\n");
        result.append("💰 Всего очков для распределения: ").append(totalPoints).append("\n");
        result.append("👥 Игроков для распределения: ").append(playersCount).append("\n\n");
        result.append("🏆 РАСПРЕДЕЛЕНИЕ ОЧКОВ:\n");
        result.append("──────────────────────\n");

        List<Map.Entry<Integer, Integer>> sortedScores = new ArrayList<>(currentScores.entrySet());
        sortedScores.sort((a, b) -> b.getValue() - a.getValue());

        String[] places = {"🥇", "🥈", "🥉", "4️⃣", "5️⃣", "6️⃣"};

        for (int i = 0; i < sortedScores.size(); i++) {
            Map.Entry<Integer, Integer> entry = sortedScores.get(i);
            int clientId = entry.getKey();
            int points = entry.getValue();

            ClientHandler client = getClientById(clientId);
            PlayerStats stats = playerStats.get(clientId);
            String place = i < places.length ? places[i] : (i + 1) + "️⃣";

            result.append(String.format("%s %s\n", place, client.getPlayerName()));
            result.append(String.format("   Получено очков: %d\n", points));

            if (stats != null) {
                result.append(String.format("   Всего очков: %d\n", stats.getTotalScore()));
                result.append(String.format("   Лучший результат: %d\n", stats.getBestScore()));
                result.append(String.format("   Средний результат: %.1f\n", stats.getAverageScore()));
            }

            result.append("\n");
        }

        result.append("═══════════════════════════════\n");
        result.append("Спасибо за игру! Можете сыграть еще раз!\n");

        broadcast(new Message(MessageType.GAME_END, result.toString()));
        savePlayerStats();

        for (ClientHandler client : clients) {
            PlayerStats stats = playerStats.get(client.getClientId());
            if (stats != null) {
                Map<String, Object> playerStatsData = new HashMap<>();
                playerStatsData.put("totalGames", stats.getTotalGames());
                playerStatsData.put("totalScore", stats.getTotalScore());
                playerStatsData.put("bestScore", stats.getBestScore());
                playerStatsData.put("averageScore", stats.getAverageScore());
                playerStatsData.put("currentScore", stats.getCurrentScore());

                client.send(new Message(MessageType.PLAYER_STATS, playerStatsData));
            }
        }

        Timer resetTimer = new Timer();
        resetTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                resetGame();
            }
        }, 3000);
    }

    private ClientHandler getClientById(int clientId) {
        for (ClientHandler client : clients) {
            if (client.getClientId() == clientId) {
                return client;
            }
        }
        return null;
    }

    private void endDrawingPhase() {
        System.out.println("Завершение фазы рисования");
        isDrawingPhase = false;
        createFinalImage();

        broadcastToArtists(new Message(MessageType.STAGE_END,
                "Фаза рисования завершена! Ожидайте оценку судьи."));
    }

    private void createFinalImage() {
        try {
            if (artistDrawings.isEmpty()) return;

            BufferedImage finalImage = new BufferedImage(
                    canvasWidth, canvasHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = finalImage.createGraphics();

            g.setColor(Color.WHITE);
            g.fillRect(0, 0, canvasWidth, canvasHeight);

            long artistCount = clients.stream()
                    .filter(c -> c.getRole() == Role.ARTIST)
                    .count();

            int sectionWidth = canvasWidth / Math.max(1, (int) artistCount);
            int artistIndex = 0;

            for (ClientHandler client : clients) {
                if (client.getRole() == Role.ARTIST) {
                    byte[] drawing = artistDrawings.get(client.getClientId());
                    if (drawing != null && drawing.length > 0) {
                        try {
                            ByteArrayInputStream bais = new ByteArrayInputStream(drawing);
                            BufferedImage artistImage = ImageIO.read(bais);

                            if (artistImage != null) {
                                int x = artistIndex * sectionWidth;
                                g.drawImage(artistImage, x, 0, sectionWidth, canvasHeight, null);

                                g.setColor(Color.BLACK);
                                g.setFont(new Font("Arial", Font.BOLD, 14));
                                g.drawString(client.getPlayerName(), x + 10, 20);
                            }
                        } catch (Exception e) {
                            System.err.println("Ошибка загрузки изображения: " + e.getMessage());
                        }
                    }
                    artistIndex++;
                }
            }

            g.dispose();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(finalImage, "png", baos);
            byte[] finalImageBytes = baos.toByteArray();
            baos.close();

            if (judge != null) {
                judge.send(new Message(MessageType.FINAL_IMAGE, finalImageBytes));
            }

        } catch (Exception e) {
            System.err.println("Ошибка создания итогового изображения: " + e.getMessage());
        }
    }

    private void resetGame() {
        if (!gameCompletedSuccessfully) {
            for (ClientHandler client : clients) {
                PlayerStats stats = playerStats.get(client.getClientId());
                if (stats != null) {
                    stats.setCurrentScore(0);
                }
            }
        }

        gameCompletedSuccessfully = false;
        isDrawingPhase = false;
        artistDrawings.clear();
        artistScores.clear();
        judgeScore = -1;
        currentTheme = null;
        judge = null;
        currentScores.clear();

        if (timerTask != null) {
            timerTask.cancel();
            timerTask = null;
        }
        if (timer != null) {
            timer.cancel();
            timer = null;
        }

        for (ClientHandler client : clients) {
            client.setReady(false);
            client.setRole(null);

            client.send(new Message(MessageType.STATUS_UPDATE,
                    "✅ Игра завершена!\n\nНажмите 'Готов' для начала новой игры."));

            client.send(new Message(MessageType.RESET_READY, true));
        }

        broadcastPlayerList();
        broadcastLobbyInfo();
    }

    public void removeClient(ClientHandler client) {
        System.out.println("Отключение клиента: " + client.getPlayerName());

        if (isDrawingPhase || judgeScore != -1) {
            if (playerStats.containsKey(client.getClientId())) {
                PlayerStats stats = playerStats.get(client.getClientId());
                if (stats != null) {
                    stats.setCurrentScore(0);
                }
            }
        }

        if (!isDrawingPhase && judgeScore == -1 && !clients.isEmpty()) {
            savePlayerStats();
        }

        if (playerStats.containsKey(client.getClientId())) {
            playerStats.remove(client.getClientId());
            savePlayerStats();
        }

        clients.remove(client);

        if (isDrawingPhase || judgeScore != -1) {
            if (client.getRole() == Role.JUDGE) {
                resetGame();
            } else if (client.getRole() == Role.ARTIST) {
                long remainingArtists = clients.stream()
                        .filter(c -> c.getRole() == Role.ARTIST && c != client)
                        .count();

                if (remainingArtists < 1) {
                    resetGame();
                }
            }
        }

        broadcastPlayerList();
        broadcastLobbyInfo();
    }

    public List<ClientHandler> getClients() {
        return new ArrayList<>(clients);
    }

    static class PlayerStats implements Serializable {
        private static final long serialVersionUID = 1L;
        private int playerId;
        private String playerName;
        private int totalGames = 0;
        private int totalScore = 0;
        private int bestScore = 0;
        private double averageScore = 0;
        private int currentScore = 0;

        public PlayerStats(int playerId, String playerName) {
            this.playerId = playerId;
            this.playerName = playerName;
        }

        public void addGameScore(int score) {
            totalGames++;
            currentScore = score;
            totalScore += score;
            if (score > bestScore) {
                bestScore = score;
            }
            averageScore = (double) totalScore / totalGames;
        }

        public int getCurrentScore() { return currentScore; }
        public void setCurrentScore(int score) { this.currentScore = score; }
        public int getTotalGames() { return totalGames; }
        public int getTotalScore() { return totalScore; }
        public int getBestScore() { return bestScore; }
        public double getAverageScore() { return averageScore; }

        @Override
        public String toString() {
            return String.format("%s: %d игр, %d очков, лучший: %d, средний: %.1f",
                    playerName, totalGames, totalScore, bestScore, averageScore);
        }
    }

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--clear-stats")) {
            System.out.println("Очистка статистики...");
            File statsFile = new File("player_stats.dat");
            if (statsFile.delete()) {
                System.out.println("Статистика очищена!");
            }
            return;
        }
        new Server().start();
    }
}