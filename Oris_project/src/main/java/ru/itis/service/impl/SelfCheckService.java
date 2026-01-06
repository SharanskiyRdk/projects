package ru.itis.service.impl;

import ru.itis.model.Task;
import ru.itis.repository.TaskRepository;
import ru.itis.repository.TaskTypeRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SelfCheckService {

    private final TaskRepository taskRepository;
    private final TaskTypeRepository taskTypeRepository;

    public SelfCheckService(TaskRepository taskRepository, TaskTypeRepository taskTypeRepository) {
        this.taskRepository = taskRepository;
        this.taskTypeRepository = taskTypeRepository;
    }

    public TaskWithSolution getTaskWithSolution(Long taskId) {
        Task task = taskRepository.findById(taskId);
        if (task == null) {
            throw new IllegalArgumentException("Задание не найдено");
        }

        return new TaskWithSolution(task);
    }

    public int calculateTotalScore(List<Long> taskIds) {
        int totalScore = 0;
        for (Long taskId : taskIds) {
            Task task = taskRepository.findById(taskId);
            if (task != null) {
                totalScore += task.getMaxScore();
            }
        }
        return totalScore;
    }

    public Map<String, Object> getProgressStats(List<Long> completedTaskIds) {
        Map<String, Object> stats = new HashMap<>();
        int totalScore = calculateTotalScore(completedTaskIds);
        int maxPossibleScore = 100; // Можно вычислить динамически

        stats.put("completedTasks", completedTaskIds.size());
        stats.put("totalScore", totalScore);
        stats.put("percentage", (totalScore * 100) / maxPossibleScore);
        stats.put("message", String.format("Выполнено %d заданий на %d баллов",
                completedTaskIds.size(), totalScore));

        return stats;
    }

    // DTO для задания с решением
    public static class TaskWithSolution {
        private final Long taskId;
        private final String content;
        private final Integer taskNumber;
        private final Integer maxScore;
        private final String solutionText;
        private final String correctAnswer;
        private final String difficulty;

        public TaskWithSolution(Task task) {
            this.taskId = task.getId();
            this.content = task.getContent();
            this.maxScore = task.getMaxScore();
            this.solutionText = task.getSolutionText();
            this.correctAnswer = task.getCorrectAnswer();
            this.difficulty = task.getDifficultyLevel();
            this.taskNumber = task.getTaskType().getNumber();
        }

        public Long getTaskId() { return taskId; }
        public String getContent() { return content; }
        public Integer getTaskNumber() { return taskNumber; }
        public Integer getMaxScore() { return maxScore; }
        public String getSolutionText() { return solutionText; }
        public String getCorrectAnswer() { return correctAnswer; }
        public String getDifficulty() { return difficulty; }

        public boolean hasSolution() {
            return solutionText != null && !solutionText.trim().isEmpty();
        }
    }
}