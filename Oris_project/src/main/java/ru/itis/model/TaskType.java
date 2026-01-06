package ru.itis.model;

import lombok.*;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskType implements Serializable {
    private Long id;
    private Integer subjectId;
    private Integer number;
    private String topic;
    private String answerType;
    private Integer exerciseCount;
    private Integer maxScore;

    public TaskType(Long id, Integer subjectId, Integer number, String topic,
                    String answerType, Integer exerciseCount) {
        this.id = id;
        this.subjectId = subjectId;
        this.number = number;
        this.topic = topic;
        this.answerType = answerType;
        this.exerciseCount = exerciseCount;
        this.maxScore = null;
    }

    /**
     * Получает отображаемое название типа ответа
     */
    public String getAnswerTypeDisplay() {
        switch (answerType) {
            case "short": return "Краткий ответ";
            case "long": return "Развернутый ответ";
            default: return answerType;
        }
    }

    /**
     * Проверяет, требует ли тип задания развернутого ответа
     */
    public boolean requiresDetailedAnswer() {
        return "long".equals(answerType);
    }
}