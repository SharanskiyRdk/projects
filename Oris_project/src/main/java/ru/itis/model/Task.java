package ru.itis.model;

import lombok.*;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Task implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long taskTypeId;
    private String content;
    private String correctAnswer;
    private Boolean hasImage;
    private String imageUrl;
    private Boolean requiresFiles;
    private String difficultyLevel;
    private List<TaskFile> files;
    private String solutionText;
    private TaskType taskType;

    public String getDifficultyDisplay() {
        switch (difficultyLevel) {
            case "easy": return "Легкая";
            case "medium": return "Средняя";
            case "hard": return "Сложная";
            default: return difficultyLevel;
        }
    }

    /**
     * Получает максимальный балл за задание
     * Если taskType не загружен, возвращает 1 по умолчанию
     */
    public Integer getMaxScore() {
        if (taskType != null && taskType.getMaxScore() != null) {
            return taskType.getMaxScore();
        }
        return 1; // По умолчанию 1 балл
    }

    /**
     * Проверяет, требует ли задание развернутого ответа
     */
    public boolean requiresDetailedAnswer() {
        if (taskType != null && taskType.getAnswerType() != null) {
            return "long".equals(taskType.getAnswerType());
        }
        return getMaxScore() > 1; // Если баллов больше 1, значит развернутый ответ
    }

    /**
     * Проверяет, есть ли решение для задания
     */
    public boolean hasSolution() {
        return solutionText != null && !solutionText.trim().isEmpty();
    }

    /**
     * Получает номер задания из taskType
     */
    public Integer getTaskNumber() {
        return taskType != null ? taskType.getNumber() : null;
    }

    /**
     * Получает тему задания из taskType
     */
    public String getTopic() {
        return taskType != null ? taskType.getTopic() : null;
    }
}