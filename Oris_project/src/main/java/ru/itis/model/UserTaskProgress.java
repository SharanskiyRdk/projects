package ru.itis.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserTaskProgress implements Serializable {
    private Long id;
    private Long userId;
    private Long taskId;
    private String status; // not_started, in_progress, completed
    private Integer score;
    private Integer attempts;
    private LocalDateTime lastAttemptAt;
    private LocalDateTime completedAt;
    private String userAnswer;
    private Boolean isCorrect;
    private Task task;
    private UserEntity user;

    public boolean isCompleted() {
        return "completed".equals(status);
    }

    public boolean isInProgress() {
        return "in_progress".equals(status);
    }

    public boolean isNotStarted() {
        return "not_started".equals(status) || status == null;
    }
}