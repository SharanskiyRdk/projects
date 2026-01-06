package client;

import common.Message;
import common.MessageType;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class DrawingWindow extends JFrame {
    private Client client;
    private DrawingPanel drawingPanel;
    private Color currentColor = Color.BLACK;
    private int brushSize = 3;
    private String currentTheme;
    private JLabel themeLabel;
    private JLabel timerLabel;
    private int totalTime;
    private int timeLeft = 30;
    private javax.swing.Timer countdownTimer;
    private List<BufferedImage> history = new ArrayList<>();
    private int historyIndex = -1;

    public DrawingWindow(Client client, String theme, String stageInfo, int totalTimeSeconds) {
        this.client = client;
        this.currentTheme = theme;
        this.totalTime = totalTimeSeconds;
        this.timeLeft = totalTimeSeconds;

        setTitle("Рисование - Художник");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());

        // Верхняя панель с темой и таймером
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(240, 248, 255));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        themeLabel = new JLabel("Тема: " + theme, SwingConstants.LEFT);
        themeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        themeLabel.setForeground(new Color(70, 130, 180));

        timerLabel = new JLabel(formatTime(timeLeft), SwingConstants.RIGHT);
        timerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        timerLabel.setForeground(new Color(0, 100, 0));

        topPanel.add(themeLabel, BorderLayout.WEST);
        topPanel.add(timerLabel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Панель рисования
        drawingPanel = new DrawingPanel(600, 400);
        add(drawingPanel, BorderLayout.CENTER);

        // Панель инструментов
        JPanel toolPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolPanel.setBackground(new Color(245, 245, 245));

        // Кнопки цветов
        String[] colors = {"Черный", "Красный", "Зеленый", "Синий", "Желтый", "Розовый", "Ластик"};
        Color[] colorValues = {Color.BLACK, Color.RED, Color.GREEN,
                Color.BLUE, Color.YELLOW, Color.PINK, Color.WHITE};

        for (int i = 0; i < colors.length; i++) {
            JButton colorButton = createColorButton(colors[i], colorValues[i]);
            toolPanel.add(colorButton);
        }

        // Слайдер размера кисти
        JLabel sizeLabel = new JLabel("Размер:");
        toolPanel.add(sizeLabel);

        JSlider sizeSlider = new JSlider(1, 20, brushSize);
        sizeSlider.setMajorTickSpacing(5);
        sizeSlider.setMinorTickSpacing(1);
        sizeSlider.setPaintTicks(true);
        sizeSlider.addChangeListener(e -> {
            brushSize = sizeSlider.getValue();
            drawingPanel.setBrushSize(brushSize);
        });
        toolPanel.add(sizeSlider);

        // Кнопки отмены и очистки
        JButton undoButton = new JButton("Отмена");
        undoButton.addActionListener(e -> drawingPanel.undo());
        toolPanel.add(undoButton);

        JButton clearButton = new JButton("Очистить");
        clearButton.addActionListener(e -> {
            drawingPanel.clear();
            saveToHistory();
        });
        toolPanel.add(clearButton);

        // Кнопка завершения (станет доступной через 60 секунд)
        JButton finishButton = new JButton("Завершить досрочно");
        finishButton.setBackground(Color.GRAY);
        finishButton.setForeground(Color.WHITE);
        finishButton.setEnabled(false);
        finishButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Завершить рисование досрочно?",
                    "Подтверждение",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                finishDrawing();
            }
        });
        toolPanel.add(finishButton);

        add(toolPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);

        startCountdownTimer(finishButton);
    }

    private String formatTime(int seconds) {
        int minutes = seconds / 60;
        int remainingSeconds = seconds % 60;
        return String.format("%02d:%02d", minutes, remainingSeconds);
    }

    private void startCountdownTimer(JButton finishButton) {
        countdownTimer = new javax.swing.Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                timeLeft--;
                if (timeLeft >= 0) {
                    timerLabel.setText(formatTime(timeLeft));

                    if (timeLeft <= 30) {
                        timerLabel.setForeground(Color.RED);
                        timerLabel.setFont(new Font("Arial", Font.BOLD, 20));
                    } else if (timeLeft <= 60) {
                        timerLabel.setForeground(Color.ORANGE);
                    } else {
                        timerLabel.setForeground(new Color(0, 100, 0));
                    }

                    if (timeLeft <= (totalTime - 60)) {
                        if (!finishButton.isEnabled()) {
                            finishButton.setEnabled(true);
                            finishButton.setBackground(new Color(50, 150, 50));
                            finishButton.setForeground(Color.WHITE);
                        }
                    }
                } else {
                    countdownTimer.stop();
                    timeUp();
                }
            }
        });
        countdownTimer.start();
    }

    private void timeUp() {
        JOptionPane.showMessageDialog(this,
                "Время вышло! Рисунок будет отправлен автоматически.",
                "Время истекло",
                JOptionPane.WARNING_MESSAGE);
        finishDrawing();
    }

    private JButton createColorButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(color.equals(Color.BLACK) || color.equals(Color.BLUE) ? Color.WHITE : Color.BLACK);
        button.setPreferredSize(new Dimension(80, 30));

        button.addActionListener(e -> {
            currentColor = color;
            drawingPanel.setDrawingColor(color);
        });

        return button;
    }

    private void finishDrawing() {
        try {
            BufferedImage image = drawingPanel.getImage();
            byte[] imageBytes = DrawingUtils.imageToBytes(image, "png");

            client.send(new Message(MessageType.DRAW_DATA, imageBytes));

            drawingPanel.setEnabled(false);
            Component[] components = getContentPane().getComponents();
            for (Component comp : components) {
                comp.setEnabled(false);
            }

            if (countdownTimer != null && countdownTimer.isRunning()) {
                countdownTimer.stop();
            }

            JOptionPane.showMessageDialog(this,
                    "Ваш рисунок отправлен! Ожидайте следующий этап.",
                    "Рисунок отправлен",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Ошибка при отправке: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveToHistory() {
        BufferedImage copy = new BufferedImage(
                drawingPanel.canvas.getWidth(),
                drawingPanel.canvas.getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = copy.createGraphics();
        g.drawImage(drawingPanel.canvas, 0, 0, null);
        g.dispose();

        while (history.size() > historyIndex + 1) {
            history.remove(history.size() - 1);
        }

        history.add(copy);
        historyIndex++;
    }

    private void undo() {
        if (historyIndex > 0) {
            historyIndex--;
            BufferedImage previous = history.get(historyIndex);
            drawingPanel.setImage(previous);
            drawingPanel.repaint();
        }
    }

    class DrawingPanel extends JPanel {
        private BufferedImage canvas;
        private Graphics2D g2d;
        private int lastX, lastY;
        private Color drawingColor = Color.BLACK;
        private int brushSize = 3;

        public DrawingPanel(int width, int height) {
            canvas = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            g2d = canvas.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            clear();

            setPreferredSize(new Dimension(width, height));
            setBackground(Color.WHITE);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    lastX = e.getX();
                    lastY = e.getY();
                    saveToHistory();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    saveToHistory();
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseDragged(MouseEvent e) {
                    int x = e.getX();
                    int y = e.getY();

                    g2d.setColor(drawingColor);
                    g2d.setStroke(new BasicStroke(brushSize,
                            BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2d.drawLine(lastX, lastY, x, y);

                    lastX = x;
                    lastY = y;
                    repaint();
                }
            });
        }

        public void clear() {
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
            g2d.setColor(drawingColor);
            repaint();
        }

        public BufferedImage getImage() {
            return canvas;
        }

        public void setImage(BufferedImage image) {
            g2d.drawImage(image, 0, 0, null);
        }

        public void setDrawingColor(Color color) {
            this.drawingColor = color;
        }

        public void setBrushSize(int size) {
            this.brushSize = size;
        }

        public void undo() {
            DrawingWindow.this.undo();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(canvas, 0, 0, null);

            g.setColor(Color.GRAY);
            g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
        }
    }
}