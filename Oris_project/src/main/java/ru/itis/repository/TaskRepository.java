package ru.itis.repository;

import ru.itis.model.Task;
import ru.itis.model.TaskImage;
import java.util.List;
import java.util.Map;

public interface TaskRepository {
    List<Task> findAll();
    List<Task> findByTaskTypeId(Long taskTypeId);
    Task findById(Long id);
    Task save(Task task);
    void delete(Long id);

    List<Task> findRandomTasksByTaskType(Long taskTypeId, int count);
    List<Task> findRandomTasksByTaskTypeAndDifficulty(Long taskTypeId, String difficulty, int count);
    List<Task> findRandomTasksByTaskTypeWithDifficultyDistribution(Long taskTypeId, int count);

    int countByTaskType(Long taskTypeId);
    int countByTaskTypeAndDifficulty(Long taskTypeId, String difficulty);

    Map<String, Integer> getDifficultyStatsByTaskType(Long taskTypeId);

    List<TaskImage> findImagesByTaskId(Long taskId);
}