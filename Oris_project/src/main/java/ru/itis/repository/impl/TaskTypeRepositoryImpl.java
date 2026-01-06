package ru.itis.repository.impl;

import org.springframework.jdbc.core.JdbcTemplate;
import ru.itis.model.TaskType;
import ru.itis.repository.TaskTypeRepository;

import java.util.List;

public class TaskTypeRepositoryImpl implements TaskTypeRepository {

    private final JdbcTemplate jdbcTemplate;

    public TaskTypeRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<TaskType> findAll() {
        String sql = "SELECT * FROM task_types ORDER BY subject_id, number";
        return jdbcTemplate.query(sql, (rs, rowNum) -> new TaskType(
                rs.getLong("id"),
                rs.getInt("subject_id"),
                rs.getInt("number"),
                rs.getString("topic"),
                rs.getString("answer_type"),
                rs.getInt("exercise_count")
        ));
    }

    @Override
    public List<TaskType> findBySubject(String subjectCode) {
        String sql = """
            SELECT t.id, t.subject_id, t.number, t.topic, t.answer_type, t.exercise_count
            FROM task_types t
            JOIN subjects s ON t.subject_id = s.id
            WHERE s.code = ?
            ORDER BY t.number
        """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new TaskType(
                rs.getLong("id"),
                rs.getInt("subject_id"),
                rs.getInt("number"),
                rs.getString("topic"),
                rs.getString("answer_type"),
                rs.getInt("exercise_count")
        ), subjectCode);
    }

    @Override
    public List<TaskType> findBySubjectId(int subjectId) {
        String sql = """
            SELECT * FROM task_types
            WHERE subject_id = ?
            ORDER BY number
        """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> new TaskType(
                rs.getLong("id"),
                rs.getInt("subject_id"),
                rs.getInt("number"),
                rs.getString("topic"),
                rs.getString("answer_type"),
                rs.getInt("exercise_count")
        ), subjectId);
    }

    @Override
    public TaskType findById(Long id) {
        String sql = "SELECT * FROM task_types WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> new TaskType(
                rs.getLong("id"),
                rs.getInt("subject_id"),
                rs.getInt("number"),
                rs.getString("topic"),
                rs.getString("answer_type"),
                rs.getInt("exercise_count")
        ), id);
    }

    @Override
    public void save(TaskType taskType) {
        String sql = """
            INSERT INTO task_types (subject_id, number, topic, answer_type, exercise_count)
            VALUES (?, ?, ?, ?, ?)
        """;
        jdbcTemplate.update(sql,
                taskType.getSubjectId(),
                taskType.getNumber(),
                taskType.getTopic(),
                taskType.getAnswerType(),
                taskType.getExerciseCount());
    }

    @Override
    public void update(TaskType taskType) {
        String sql = """
            UPDATE task_types
            SET subject_id = ?, number = ?, topic = ?, answer_type = ?, exercise_count = ?
            WHERE id = ?
        """;
        jdbcTemplate.update(sql,
                taskType.getSubjectId(),
                taskType.getNumber(),
                taskType.getTopic(),
                taskType.getAnswerType(),
                taskType.getExerciseCount(),
                taskType.getId());
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM task_types WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }
}