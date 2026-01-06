package ru.itis.repository;

import ru.itis.model.UserTaskProgress;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface UserTaskProgressRepository {
    void saveProgress(UserTaskProgress progress);
    Optional<UserTaskProgress> findByUserAndTask(Long userId, Long taskId);
    List<UserTaskProgress> findByUserId(Long userId);
    List<UserTaskProgress> findByUserIdAndStatus(Long userId, String status);
    void updateProgress(UserTaskProgress progress);
    void markAsCompleted(Long userId, Long taskId, Integer score, String userAnswer, Boolean isCorrect);
    void incrementAttempts(Long userId, Long taskId);

    int countCompletedTasksByUser(Long userId);
    int countCorrectAnswersByUser(Long userId);
    int countAttemptedTasksByUser(Long userId); // Добавляем новый метод
    double getAverageScoreByUser(Long userId);
    Map<String, Integer> getProgressStatsByUser(Long userId);

    default int countCompletedTasks(Long userId) {
        return countCompletedTasksByUser(userId);
    }

    default int countCorrectAnswers(Long userId) {
        return countCorrectAnswersByUser(userId);
    }

    default Map<String, Integer> getUserStats(Long userId) {
        Map<String, Integer> stats = getProgressStatsByUser(userId);
        Map<String, Integer> result = new HashMap<>();
        result.put("completed", stats.getOrDefault("completed", 0));
        result.put("correct", stats.getOrDefault("correct", 0));
        result.put("attempted", stats.getOrDefault("attempted", 0)); // Добавляем attempted
        result.put("total", stats.getOrDefault("total", 0));
        return result;
    }
}