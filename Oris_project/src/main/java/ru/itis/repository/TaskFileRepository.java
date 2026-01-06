package ru.itis.repository;

import ru.itis.model.TaskFile;
import java.util.List;

public interface TaskFileRepository {
    List<TaskFile> findByTaskId(Long taskId);
    List<TaskFile> findByTaskIdAndType(Long taskId, String fileType);
    TaskFile findById(Long id);
    void save(TaskFile taskFile);
    void delete(Long id);
    void deleteByTaskId(Long taskId);
}