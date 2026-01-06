package ru.itis.repository.impl;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import ru.itis.model.Task;
import ru.itis.model.TaskImage;
import ru.itis.model.TaskFile;
import ru.itis.repository.TaskRepository;
import ru.itis.repository.TaskFileRepository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.*;

public class TaskRepositoryImpl implements TaskRepository {
    private final JdbcTemplate jdbcTemplate;
    private final TaskFileRepository taskFileRepository;

    private final RowMapper<Task> taskRowMapper = (rs, rowNum) -> {
        Task task = new Task();
        task.setId(rs.getLong("id"));
        task.setTaskTypeId(rs.getLong("task_type_id"));
        task.setContent(rs.getString("content"));
        task.setCorrectAnswer(rs.getString("correct_answer"));
        task.setHasImage(rs.getBoolean("has_image"));
        task.setImageUrl(rs.getString("image_url"));
        task.setRequiresFiles(rs.getBoolean("requires_files"));
        task.setDifficultyLevel(rs.getString("difficulty_level"));
        task.setSolutionText(rs.getString("solution_text"));
        return task;
    };

    private final RowMapper<TaskImage> taskImageRowMapper = (rs, rowNum) -> {
        TaskImage image = new TaskImage();
        image.setId(rs.getLong("id"));
        image.setTaskId(rs.getLong("task_id"));
        image.setImageData(rs.getBytes("image_data"));
        image.setImageUrl(rs.getString("image_url"));
        image.setCaption(rs.getString("caption"));
        image.setImageOrder(rs.getInt("image_order"));
        return image;
    };

    public TaskRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.taskFileRepository = new TaskFileRepositoryImpl(jdbcTemplate);
    }

    @Override
    public List<Task> findAll() {
        String sql = "SELECT * FROM tasks ORDER BY task_type_id";
        List<Task> tasks = jdbcTemplate.query(sql, taskRowMapper);
        loadFilesForTasks(tasks);
        return tasks;
    }

    @Override
    public List<Task> findByTaskTypeId(Long taskTypeId) {
        String sql = "SELECT * FROM tasks WHERE task_type_id = ?";
        List<Task> tasks = jdbcTemplate.query(sql, taskRowMapper, taskTypeId);
        loadFilesForTasks(tasks);
        return tasks;
    }

    @Override
    public Task findById(Long id) {
        String sql = "SELECT * FROM tasks WHERE id = ?";
        Task task = jdbcTemplate.queryForObject(sql, taskRowMapper, id);

        if (task != null) {
            // Загружаем файлы, если задание требует работы с файлами
            if (task.getRequiresFiles() != null && task.getRequiresFiles()) {
                List<TaskFile> files = taskFileRepository.findByTaskId(id);
                task.setFiles(files);
            }
        }

        return task;
    }

    @Override
    public Task save(Task task) {
        if (task.getId() == null) {
            return insert(task);
        } else {
            return update(task);
        }
    }

    private Task insert(Task task) {
        String sql = """
            INSERT INTO tasks (task_type_id, content, correct_answer, has_image, image_url, requires_files, difficulty_level)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, task.getTaskTypeId());
            ps.setString(2, task.getContent());
            ps.setString(3, task.getCorrectAnswer());
            ps.setBoolean(4, task.getHasImage() != null ? task.getHasImage() : false);
            ps.setString(5, task.getImageUrl());
            ps.setBoolean(6, task.getRequiresFiles() != null ? task.getRequiresFiles() : false);
            ps.setString(7, task.getDifficultyLevel() != null ? task.getDifficultyLevel() : "medium");
            return ps;
        }, keyHolder);

        task.setId(keyHolder.getKey().longValue());
        return task;
    }

    private Task update(Task task) {
        String sql = """
            UPDATE tasks
            SET task_type_id = ?, content = ?, correct_answer = ?, has_image = ?, image_url = ?, requires_files = ?, difficulty_level = ?
            WHERE id = ?
        """;
        jdbcTemplate.update(sql,
                task.getTaskTypeId(),
                task.getContent(),
                task.getCorrectAnswer(),
                task.getHasImage(),
                task.getImageUrl(),
                task.getRequiresFiles(),
                task.getDifficultyLevel(),
                task.getId());
        return task;
    }

    @Override
    public void delete(Long id) {
        // Удаляем связанные файлы
        taskFileRepository.deleteByTaskId(id);

        // Удаляем изображения
        String deleteImagesSql = "DELETE FROM task_images WHERE task_id = ?";
        jdbcTemplate.update(deleteImagesSql, id);

        // Удаляем задание
        String deleteTaskSql = "DELETE FROM tasks WHERE id = ?";
        jdbcTemplate.update(deleteTaskSql, id);
    }

    @Override
    public List<Task> findRandomTasksByTaskType(Long taskTypeId, int count) {
        String sql = "SELECT * FROM tasks WHERE task_type_id = ? ORDER BY RANDOM() LIMIT ?";
        List<Task> tasks = jdbcTemplate.query(sql, taskRowMapper, taskTypeId, count);
        loadFilesForTasks(tasks);
        return tasks;
    }

    @Override
    public List<Task> findRandomTasksByTaskTypeAndDifficulty(Long taskTypeId, String difficulty, int count) {
        String sql = """
            SELECT * FROM tasks 
            WHERE task_type_id = ? AND difficulty_level = ? 
            ORDER BY RANDOM() 
            LIMIT ?
        """;
        List<Task> tasks = jdbcTemplate.query(sql, taskRowMapper, taskTypeId, difficulty, count);
        loadFilesForTasks(tasks);
        return tasks;
    }

    @Override
    public List<Task> findRandomTasksByTaskTypeWithDifficultyDistribution(Long taskTypeId, int count) {
        // Распределение: 40% легких, 40% средних, 20% сложных
        int easyCount = (int) Math.round(count * 0.4);
        int mediumCount = (int) Math.round(count * 0.4);
        int hardCount = count - easyCount - mediumCount;

        List<Task> result = new ArrayList<>();

        if (easyCount > 0) {
            List<Task> easyTasks = findRandomTasksByTaskTypeAndDifficulty(taskTypeId, "easy", easyCount);
            result.addAll(easyTasks);
        }

        if (mediumCount > 0) {
            List<Task> mediumTasks = findRandomTasksByTaskTypeAndDifficulty(taskTypeId, "medium", mediumCount);
            result.addAll(mediumTasks);
        }

        if (hardCount > 0) {
            List<Task> hardTasks = findRandomTasksByTaskTypeAndDifficulty(taskTypeId, "hard", hardCount);
            result.addAll(hardTasks);
        }

        Collections.shuffle(result);
        return result;
    }

    @Override
    public int countByTaskType(Long taskTypeId) {
        String sql = "SELECT COUNT(*) FROM tasks WHERE task_type_id = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, taskTypeId);
    }

    @Override
    public int countByTaskTypeAndDifficulty(Long taskTypeId, String difficulty) {
        String sql = "SELECT COUNT(*) FROM tasks WHERE task_type_id = ? AND difficulty_level = ?";
        return jdbcTemplate.queryForObject(sql, Integer.class, taskTypeId, difficulty);
    }

    @Override
    public Map<String, Integer> getDifficultyStatsByTaskType(Long taskTypeId) {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("easy", countByTaskTypeAndDifficulty(taskTypeId, "easy"));
        stats.put("medium", countByTaskTypeAndDifficulty(taskTypeId, "medium"));
        stats.put("hard", countByTaskTypeAndDifficulty(taskTypeId, "hard"));
        return stats;
    }

    @Override
    public List<TaskImage> findImagesByTaskId(Long taskId) {
        String sql = "SELECT * FROM task_images WHERE task_id = ? ORDER BY image_order";
        return jdbcTemplate.query(sql, taskImageRowMapper, taskId);
    }

    private void loadFilesForTasks(List<Task> tasks) {
        for (Task task : tasks) {
            if (task.getRequiresFiles() != null && task.getRequiresFiles()) {
                List<TaskFile> files = taskFileRepository.findByTaskId(task.getId());
                task.setFiles(files);
            }
        }
    }
}