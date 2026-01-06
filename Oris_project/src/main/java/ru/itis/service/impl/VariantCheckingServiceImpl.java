package ru.itis.service.impl;

import ru.itis.dto.response.VariantCheckResult;
import ru.itis.model.Task;
import ru.itis.model.UserTaskProgress;
import ru.itis.repository.TaskRepository;
import ru.itis.repository.UserTaskProgressRepository;
import ru.itis.service.VariantCheckingService;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VariantCheckingServiceImpl implements VariantCheckingService {
    private final TaskRepository taskRepository;
    private final UserTaskProgressRepository progressRepository;

    public VariantCheckingServiceImpl(TaskRepository taskRepository,
                                      UserTaskProgressRepository progressRepository) {
        this.taskRepository = taskRepository;
        this.progressRepository = progressRepository;
    }

    @Override
    public VariantCheckResult checkVariant(List<Task> variantTasks,
                                           Map<String, String[]> parameters,
                                           Long userId) {
        Map<Task, Boolean> results = new HashMap<>();
        int correctCount = 0;

        for (Task task : variantTasks) {
            String userAnswer = getAnswerFromParameters(parameters, task.getId());
            boolean isCorrect = checkAnswer(task, userAnswer);

            results.put(task, isCorrect);
            if (isCorrect) {
                correctCount++;
            }

            if (userId != null) {
                saveUserProgress(userId, task, userAnswer, isCorrect);
            }
        }

        return VariantCheckResult.builder()
                .results(results)
                .correctCount(correctCount)
                .totalCount(variantTasks.size())
                .build();
    }

    private String getAnswerFromParameters(Map<String, String[]> parameters, Long taskId) {
        String[] answers = parameters.get("answer_" + taskId);
        return answers != null && answers.length > 0 ? answers[0] : null;
    }

    private boolean checkAnswer(Task task, String userAnswer) {
        System.out.println("=== DEBUG: Checking Answer ===");
        System.out.println("Task ID: " + task.getId());
        System.out.println("User Answer: " + userAnswer);
        System.out.println("Correct Answer: " + task.getCorrectAnswer());

        if (userAnswer == null || userAnswer.trim().isEmpty()) {
            System.out.println("Result: FALSE (empty answer)");
            return false;
        }

        String correctAnswer = task.getCorrectAnswer();
        if (correctAnswer == null) {
            System.out.println("Result: FALSE (no correct answer)");
            return false;
        }

        String normalizedUserAnswer = userAnswer.trim().toLowerCase().replace(",", ".");
        String normalizedCorrectAnswer = correctAnswer.trim().toLowerCase().replace(",", ".");

        boolean result = normalizedUserAnswer.equals(normalizedCorrectAnswer);
        System.out.println("Normalized User: '" + normalizedUserAnswer + "'");
        System.out.println("Normalized Correct: '" + normalizedCorrectAnswer + "'");
        System.out.println("Result: " + result);

        return result;
    }

    private void saveUserProgress(Long userId, Task task, String userAnswer, boolean isCorrect) {
        try {
            System.out.println("=== DEBUG: Saving User Progress ===");
            System.out.println("User ID: " + userId);
            System.out.println("Task ID: " + task.getId());
            System.out.println("User Answer: " + userAnswer);
            System.out.println("Correct Answer: " + task.getCorrectAnswer());
            System.out.println("Is Correct: " + isCorrect);
            System.out.println("Status: " + (isCorrect ? "completed" : "in_progress"));

            UserTaskProgress progress = UserTaskProgress.builder()
                    .userId(userId)
                    .taskId(task.getId())
                    .status(isCorrect ? "completed" : "in_progress")
                    .score(isCorrect ? (task.getMaxScore() != null ? task.getMaxScore() : 1) : 0)
                    .attempts(1)
                    .lastAttemptAt(LocalDateTime.now())
                    .completedAt(isCorrect ? LocalDateTime.now() : null)
                    .userAnswer(userAnswer)
                    .isCorrect(isCorrect)
                    .build();

            progressRepository.saveProgress(progress);
            System.out.println("=== Progress saved successfully ===");

        } catch (Exception e) {
            System.err.println("=== ERROR saving user progress ===");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}