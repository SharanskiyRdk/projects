package ru.itis.repository.impl;

import org.springframework.jdbc.core.JdbcTemplate;
import ru.itis.model.TaskFile;
import ru.itis.repository.TaskFileRepository;
import java.sql.Timestamp;
import java.util.List;

public class TaskFileRepositoryImpl implements TaskFileRepository {
    private final JdbcTemplate jdbcTemplate;

    public TaskFileRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<TaskFile> findByTaskId(Long taskId) {
        String sql = "SELECT * FROM task_files WHERE task_id = ? ORDER BY file_type, file_name";
        return jdbcTemplate.query(sql, (rs, rowNum) -> TaskFile.builder()
                .id(rs.getLong("id"))
                .taskId(rs.getLong("task_id"))
                .fileName(rs.getString("file_name"))
                .filePath(rs.getString("file_path"))
                .fileType(rs.getString("file_type"))
                .description(rs.getString("description"))
                .uploadDate(rs.getTimestamp("upload_date").toLocalDateTime())
                .build(), taskId);
    }

    @Override
    public List<TaskFile> findByTaskIdAndType(Long taskId, String fileType) {
        String sql = "SELECT * FROM task_files WHERE task_id = ? AND file_type = ? ORDER BY file_name";
        return jdbcTemplate.query(sql, (rs, rowNum) -> TaskFile.builder()
                .id(rs.getLong("id"))
                .taskId(rs.getLong("task_id"))
                .fileName(rs.getString("file_name"))
                .filePath(rs.getString("file_path"))
                .fileType(rs.getString("file_type"))
                .description(rs.getString("description"))
                .uploadDate(rs.getTimestamp("upload_date").toLocalDateTime())
                .build(), taskId, fileType);
    }

    @Override
    public TaskFile findById(Long id) {
        String sql = "SELECT * FROM task_files WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> TaskFile.builder()
                .id(rs.getLong("id"))
                .taskId(rs.getLong("task_id"))
                .fileName(rs.getString("file_name"))
                .filePath(rs.getString("file_path"))
                .fileType(rs.getString("file_type"))
                .description(rs.getString("description"))
                .uploadDate(rs.getTimestamp("upload_date").toLocalDateTime())
                .build(), id);
    }

    @Override
    public void save(TaskFile taskFile) {
        String sql = """
            INSERT INTO task_files (task_id, file_name, file_path, file_type, description, upload_date)
            VALUES (?, ?, ?, ?, ?, ?)
        """;
        jdbcTemplate.update(sql,
                taskFile.getTaskId(),
                taskFile.getFileName(),
                taskFile.getFilePath(),
                taskFile.getFileType(),
                taskFile.getDescription(),
                Timestamp.valueOf(taskFile.getUploadDate()));
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM task_files WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    @Override
    public void deleteByTaskId(Long taskId) {
        String sql = "DELETE FROM task_files WHERE task_id = ?";
        jdbcTemplate.update(sql, taskId);
    }
}