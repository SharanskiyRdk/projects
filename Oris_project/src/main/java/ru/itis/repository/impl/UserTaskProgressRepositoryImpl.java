package ru.itis.repository.impl;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import ru.itis.model.UserTaskProgress;
import ru.itis.repository.UserTaskProgressRepository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;
import java.util.logging.Logger;

public class UserTaskProgressRepositoryImpl implements UserTaskProgressRepository {
    private final JdbcTemplate jdbcTemplate;
    private static final Logger logger = Logger.getLogger(UserTaskProgressRepositoryImpl.class.getName());

    private final RowMapper<UserTaskProgress> progressRowMapper = (rs, rowNum) ->
            UserTaskProgress.builder()
                    .id(rs.getLong("id"))
                    .userId(rs.getLong("user_id"))
                    .taskId(rs.getLong("task_id"))
                    .status(rs.getString("status"))
                    .score(rs.getInt("score"))
                    .attempts(rs.getInt("attempts"))
                    .lastAttemptAt(rs.getTimestamp("last_attempt_at") != null ?
                            rs.getTimestamp("last_attempt_at").toLocalDateTime() : null)
                    .completedAt(rs.getTimestamp("completed_at") != null ?
                            rs.getTimestamp("completed_at").toLocalDateTime() : null)
                    .userAnswer(rs.getString("user_answer"))
                    .isCorrect(rs.getBoolean("is_correct"))
                    .build();

    public UserTaskProgressRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void saveProgress(UserTaskProgress progress) {
        logger.info("Saving progress for user " + progress.getUserId() + ", task " + progress.getTaskId());

        String sql = """
            INSERT INTO user_task_progress 
            (user_id, task_id, status, score, attempts, last_attempt_at, completed_at, user_answer, is_correct)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (user_id, task_id) 
            DO UPDATE SET 
                status = EXCLUDED.status,
                score = EXCLUDED.score,
                attempts = EXCLUDED.attempts,
                last_attempt_at = EXCLUDED.last_attempt_at,
                completed_at = EXCLUDED.completed_at,
                user_answer = EXCLUDED.user_answer,
                is_correct = EXCLUDED.is_correct
        """;

        try {
            int rowsAffected = jdbcTemplate.update(sql,
                    progress.getUserId(),
                    progress.getTaskId(),
                    progress.getStatus(),
                    progress.getScore(),
                    progress.getAttempts(),
                    progress.getLastAttemptAt() != null ? Timestamp.valueOf(progress.getLastAttemptAt()) : Timestamp.valueOf(LocalDateTime.now()),
                    progress.getCompletedAt() != null ? Timestamp.valueOf(progress.getCompletedAt()) : null,
                    progress.getUserAnswer(),
                    progress.getIsCorrect()
            );

            logger.info("Progress saved successfully. Rows affected: " + rowsAffected);

        } catch (Exception e) {
            logger.severe("Error saving progress: " + e.getMessage());
            throw e;
        }
    }

    @Override
    public Optional<UserTaskProgress> findByUserAndTask(Long userId, Long taskId) {
        String sql = "SELECT * FROM user_task_progress WHERE user_id = ? AND task_id = ?";
        try {
            UserTaskProgress progress = jdbcTemplate.queryForObject(sql, progressRowMapper, userId, taskId);
            return Optional.ofNullable(progress);
        } catch (Exception e) {
            logger.info("No progress found for user " + userId + ", task " + taskId);
            return Optional.empty();
        }
    }

    @Override
    public List<UserTaskProgress> findByUserId(Long userId) {
        String sql = "SELECT * FROM user_task_progress WHERE user_id = ? ORDER BY last_attempt_at DESC";
        try {
            List<UserTaskProgress> progressList = jdbcTemplate.query(sql, progressRowMapper, userId);
            logger.info("Found " + progressList.size() + " progress records for user " + userId);
            return progressList;
        } catch (Exception e) {
            logger.warning("Error finding progress for user " + userId + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public List<UserTaskProgress> findByUserIdAndStatus(Long userId, String status) {
        String sql = "SELECT * FROM user_task_progress WHERE user_id = ? AND status = ? ORDER BY last_attempt_at DESC";
        try {
            return jdbcTemplate.query(sql, progressRowMapper, userId, status);
        } catch (Exception e) {
            logger.warning("Error finding progress for user " + userId + " with status " + status + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public void updateProgress(UserTaskProgress progress) {
        saveProgress(progress); // Используем тот же метод
    }

    @Override
    public void markAsCompleted(Long userId, Long taskId, Integer score, String userAnswer, Boolean isCorrect) {
        logger.info("Marking task as completed: user=" + userId + ", task=" + taskId + ", correct=" + isCorrect);

        String sql = """
            INSERT INTO user_task_progress 
            (user_id, task_id, status, score, attempts, last_attempt_at, completed_at, user_answer, is_correct)
            VALUES (?, ?, 'completed', ?, 1, ?, ?, ?, ?)
            ON CONFLICT (user_id, task_id) 
            DO UPDATE SET 
                status = 'completed',
                score = EXCLUDED.score,
                attempts = user_task_progress.attempts + 1,
                last_attempt_at = EXCLUDED.last_attempt_at,
                completed_at = EXCLUDED.completed_at,
                user_answer = EXCLUDED.user_answer,
                is_correct = EXCLUDED.is_correct
        """;

        Timestamp now = Timestamp.valueOf(LocalDateTime.now());
        try {
            jdbcTemplate.update(sql, userId, taskId, score, now, now, userAnswer, isCorrect);
            logger.info("Task marked as completed successfully");
        } catch (Exception e) {
            logger.severe("Error marking task as completed: " + e.getMessage());
            throw e;
        }
    }

    @Override
    public void incrementAttempts(Long userId, Long taskId) {
        String sql = """
            INSERT INTO user_task_progress 
            (user_id, task_id, status, attempts, last_attempt_at)
            VALUES (?, ?, 'in_progress', 1, ?)
            ON CONFLICT (user_id, task_id) 
            DO UPDATE SET 
                attempts = user_task_progress.attempts + 1,
                last_attempt_at = EXCLUDED.last_attempt_at,
                status = 'in_progress'
        """;

        try {
            jdbcTemplate.update(sql, userId, taskId, Timestamp.valueOf(LocalDateTime.now()));
        } catch (Exception e) {
            logger.severe("Error incrementing attempts: " + e.getMessage());
            throw e;
        }
    }

    @Override
    public int countCompletedTasksByUser(Long userId) {
        String sql = "SELECT COUNT(*) FROM user_task_progress WHERE user_id = ? AND status = 'completed'";
        try {
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId);
            return count != null ? count : 0;
        } catch (Exception e) {
            logger.warning("Error counting completed tasks for user " + userId + ": " + e.getMessage());
            return 0;
        }
    }

    @Override
    public int countCorrectAnswersByUser(Long userId) {
        String sql = "SELECT COUNT(*) FROM user_task_progress WHERE user_id = ? AND is_correct = true";
        try {
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId);
            return count != null ? count : 0;
        } catch (Exception e) {
            logger.warning("Error counting correct answers for user " + userId + ": " + e.getMessage());
            return 0;
        }
    }

    @Override
    public double getAverageScoreByUser(Long userId) {
        String sql = "SELECT AVG(score) FROM user_task_progress WHERE user_id = ? AND score IS NOT NULL";
        try {
            Double avg = jdbcTemplate.queryForObject(sql, Double.class, userId);
            return avg != null ? Math.round(avg * 100.0) / 100.0 : 0.0;
        } catch (Exception e) {
            logger.warning("Error calculating average score for user " + userId + ": " + e.getMessage());
            return 0.0;
        }
    }

    @Override
    public int countAttemptedTasksByUser(Long userId) {
        String sql = "SELECT COUNT(DISTINCT task_id) FROM user_task_progress WHERE user_id = ?";
        try {
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId);
            return count != null ? count : 0;
        } catch (Exception e) {
            logger.warning("Error counting attempted tasks for user " + userId + ": " + e.getMessage());
            return 0;
        }
    }

    @Override
    public Map<String, Integer> getProgressStatsByUser(Long userId) {
        Map<String, Integer> stats = new HashMap<>();

        try {
            String totalSql = "SELECT COUNT(*) FROM user_task_progress WHERE user_id = ?";
            String completedSql = "SELECT COUNT(*) FROM user_task_progress WHERE user_id = ? AND status = 'completed'";
            String correctSql = "SELECT COUNT(*) FROM user_task_progress WHERE user_id = ? AND is_correct = true";
            String inProgressSql = "SELECT COUNT(*) FROM user_task_progress WHERE user_id = ? AND status = 'in_progress'";
            String attemptedSql = "SELECT COUNT(DISTINCT task_id) FROM user_task_progress WHERE user_id = ?";

            stats.put("total", jdbcTemplate.queryForObject(totalSql, Integer.class, userId));
            stats.put("completed", jdbcTemplate.queryForObject(completedSql, Integer.class, userId));
            stats.put("correct", jdbcTemplate.queryForObject(correctSql, Integer.class, userId));
            stats.put("inProgress", jdbcTemplate.queryForObject(inProgressSql, Integer.class, userId));
            stats.put("attempted", jdbcTemplate.queryForObject(attemptedSql, Integer.class, userId));

            logger.info("Stats for user " + userId + ": " + stats);

        } catch (Exception e) {
            stats.put("total", 0);
            stats.put("completed", 0);
            stats.put("correct", 0);
            stats.put("inProgress", 0);
            stats.put("attempted", 0);
            logger.warning("Error getting progress stats for user " + userId + ": " + e.getMessage());
        }

        return stats;
    }

    public int countCompletedTasks(Long userId) {
        return countCompletedTasksByUser(userId);
    }

    public int countCorrectAnswers(Long userId) {
        return countCorrectAnswersByUser(userId);
    }

    public Map<String, Integer> getUserStats(Long userId) {
        Map<String, Integer> stats = getProgressStatsByUser(userId);
        Map<String, Integer> result = new HashMap<>();
        result.put("completed", stats.getOrDefault("completed", 0));
        result.put("correct", stats.getOrDefault("correct", 0));
        result.put("total", stats.getOrDefault("total", 0));
        return result;
    }

    public int countTotalAttempts(Long userId) {
        String sql = "SELECT COALESCE(SUM(attempts), 0) FROM user_task_progress WHERE user_id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, Integer.class, userId);
        } catch (Exception e) {
            logger.warning("Error counting total attempts for user " + userId + ": " + e.getMessage());
            return 0;
        }
    }

    public double getSuccessRate(Long userId) {
        int totalAttempts = countTotalAttempts(userId);
        int correctAnswers = countCorrectAnswersByUser(userId);

        if (totalAttempts == 0) {
            return 0.0;
        }

        return (double) correctAnswers / totalAttempts * 100;
    }

    public List<UserTaskProgress> findRecentCompletedProgressByUserId(Long userId, int limit) {
        String sql = """
            SELECT * FROM user_task_progress 
            WHERE user_id = ? AND status = 'completed' 
            ORDER BY completed_at DESC 
            LIMIT ?
        """;
        try {
            return jdbcTemplate.query(sql, progressRowMapper, userId, limit);
        } catch (Exception e) {
            logger.warning("Error finding recent completed progress for user " + userId + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }
}