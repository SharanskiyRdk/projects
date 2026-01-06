package client;

import common.Message;
import common.MessageType;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;

public class JudgeRatingWindow extends JFrame {
    private Client client;
    private BufferedImage finalImage;
    private String theme;
    private JLabel imageLabel;
    private JSlider scoreSlider;
    private JLabel scoreValueLabel;
    private JLabel themeLabel;

    public JudgeRatingWindow(Client client, byte[] imageBytes, String theme) {
        this.client = client;
        this.theme = theme;
        try {
            this.finalImage = DrawingUtils.bytesToImage(imageBytes);
        } catch (Exception e) {
            e.printStackTrace();
        }

        initUI();
    }

    private void initUI() {
        setTitle("⚖️ Оценка рисунка - Судья");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(900, 700);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(220, 20, 60));
        topPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("⚖️ ВЫ - ОЦЕНЩИК");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);

        themeLabel = new JLabel("Тема: " + (theme != null ? theme : "Не назначена"));
        themeLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        themeLabel.setForeground(Color.WHITE);

        topPanel.add(titleLabel, BorderLayout.NORTH);
        topPanel.add(themeLabel, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        if (finalImage != null) {
            ImageIcon icon = new ImageIcon(finalImage.getScaledInstance(600, 400, Image.SCALE_SMOOTH));
            imageLabel = new JLabel(icon);
            imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        } else {
            imageLabel = new JLabel("Не удалось загрузить изображение", SwingConstants.CENTER);
            imageLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        }

        JScrollPane imageScroll = new JScrollPane(imageLabel);
        imageScroll.setBorder(BorderFactory.createTitledBorder("Итоговый рисунок"));

        centerPanel.add(imageScroll, BorderLayout.CENTER);

        // Панель оценки
        JPanel ratingPanel = new JPanel(new GridBagLayout());
        ratingPanel.setBorder(BorderFactory.createTitledBorder("Ваша оценка"));
        ratingPanel.setPreferredSize(new Dimension(300, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        JPanel themeInfoPanel = new JPanel(new BorderLayout());
        themeInfoPanel.setBackground(new Color(255, 255, 200));
        themeInfoPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JLabel themeInfoLabel = new JLabel("🎨 ТЕМА ДЛЯ ОЦЕНКИ:");
        themeInfoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        themeInfoLabel.setForeground(new Color(70, 130, 180));

        JLabel themeTextLabel = new JLabel(theme != null ? theme : "Тема не назначена");
        themeTextLabel.setFont(new Font("Arial", Font.BOLD, 16));
        themeTextLabel.setForeground(Color.BLACK);

        themeInfoPanel.add(themeInfoLabel, BorderLayout.NORTH);
        themeInfoPanel.add(themeTextLabel, BorderLayout.CENTER);

        ratingPanel.add(themeInfoPanel, gbc);

        JLabel instructionLabel = new JLabel("Оцените итоговый рисунок от 1 до 10:");
        instructionLabel.setFont(new Font("Arial", Font.BOLD, 16));
        instructionLabel.setHorizontalAlignment(SwingConstants.CENTER);
        ratingPanel.add(instructionLabel, gbc);

        // Слайдер оценки
        scoreSlider = new JSlider(1, 10, 5);
        scoreSlider.setMajorTickSpacing(1);
        scoreSlider.setMinorTickSpacing(1);
        scoreSlider.setPaintTicks(true);
        scoreSlider.setPaintLabels(true);
        scoreSlider.setFont(new Font("Arial", Font.PLAIN, 12));

        scoreSlider.addChangeListener(e -> {
            scoreValueLabel.setText("Оценка: " + scoreSlider.getValue() + "/10");
        });

        ratingPanel.add(scoreSlider, gbc);

        scoreValueLabel = new JLabel("Оценка: 5/10", SwingConstants.CENTER);
        scoreValueLabel.setFont(new Font("Arial", Font.BOLD, 18));
        scoreValueLabel.setForeground(new Color(220, 20, 60));
        ratingPanel.add(scoreValueLabel, gbc);

        JPanel buttonPanel = new JPanel(new GridLayout(5, 2, 5, 5));

        for (int i = 1; i <= 10; i++) {
            JButton scoreButton = new JButton(String.valueOf(i));
            scoreButton.setFont(new Font("Arial", Font.BOLD, 14));
            scoreButton.setBackground(getScoreColor(i));
            scoreButton.setForeground(Color.WHITE);

            final int score = i;
            scoreButton.addActionListener(e -> {
                scoreSlider.setValue(score);
                submitScore(score);
            });

            buttonPanel.add(scoreButton);
        }

        ratingPanel.add(buttonPanel, gbc);

        JPanel scoringInfoPanel = new JPanel(new BorderLayout());
        scoringInfoPanel.setBackground(new Color(240, 248, 255));
        scoringInfoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextArea scoringInfo = new JTextArea(
                "💡 СИСТЕМА ОЦЕНИВАНИЯ:\n" +
                        "• 10/10 = 100 очков для распределения\n" +
                        "• Каждый игрок получит свою долю\n" +
                        "• Чем выше оценка - тем больше всем!"
        );
        scoringInfo.setEditable(false);
        scoringInfo.setFont(new Font("Arial", Font.PLAIN, 12));
        scoringInfo.setBackground(new Color(240, 248, 255));
        scoringInfo.setLineWrap(true);
        scoringInfo.setWrapStyleWord(true);

        scoringInfoPanel.add(scoringInfo, BorderLayout.CENTER);
        ratingPanel.add(scoringInfoPanel, gbc);

        JButton submitButton = new JButton("✅ ПОДТВЕРДИТЬ ОЦЕНКУ");
        submitButton.setBackground(new Color(50, 150, 50));
        submitButton.setForeground(Color.WHITE);
        submitButton.setFont(new Font("Arial", Font.BOLD, 16));
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                submitScore(scoreSlider.getValue());
            }
        });

        ratingPanel.add(submitButton, gbc);

        // Комментарий (опционально)
        JTextArea commentArea = new JTextArea(3, 20);
        commentArea.setFont(new Font("Arial", Font.PLAIN, 14));
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentArea.setText("Ваш комментарий (опционально)...");
        commentArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        ratingPanel.add(new JScrollPane(commentArea), gbc);

        centerPanel.add(new JScrollPane(ratingPanel), BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private Color getScoreColor(int score) {
        if (score <= 3) return new Color(220, 50, 50);    // Красный
        if (score <= 5) return new Color(220, 120, 50);   // Оранжевый
        if (score <= 7) return new Color(220, 200, 50);   // Желтый
        if (score <= 9) return new Color(150, 220, 50);   // Светло-зеленый
        return new Color(50, 220, 50);                   // Зеленый
    }

    private void submitScore(int score) {
        int totalPoints = score * 10; // 10 очков за каждый балл

        String message = String.format(
                "<html><div style='font-size: 14px; text-align: center;'>" +
                        "<b>🎯 Ваша оценка отправлена: %d/10</b><br><br>" +
                        "💰 <b>Общий призовой фонд:</b> %d очков<br>" +
                        "👥 <b>Распределение между игроками:</b><br>" +
                        "   - Каждый игрок получит очки<br>" +
                        "   - Чем выше оценка, тем больше всем!<br><br>" +
                        "<i>Ожидайте результатов игры...</i>" +
                        "</div></html>",
                score, totalPoints
        );

        JOptionPane.showMessageDialog(this,
                message,
                "Оценка отправлена",
                JOptionPane.INFORMATION_MESSAGE);

        client.send(new Message(MessageType.JUDGE_SCORE, score));

        dispose();
    }
}