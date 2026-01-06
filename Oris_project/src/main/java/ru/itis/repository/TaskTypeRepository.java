package ru.itis.repository;

import ru.itis.model.TaskType;
import java.util.List;

public interface TaskTypeRepository {
    List<TaskType> findAll();
    List<TaskType> findBySubject(String subjectCode);
    List<TaskType> findBySubjectId(int subjectId);
    TaskType findById(Long id);
    void save(TaskType taskType);
    void update(TaskType taskType);
    void delete(Long id);
}