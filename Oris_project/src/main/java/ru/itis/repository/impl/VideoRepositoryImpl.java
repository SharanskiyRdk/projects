package ru.itis.repository.impl;

import org.springframework.jdbc.core.JdbcTemplate;
import ru.itis.model.Video;
import ru.itis.repository.VideoRepository;

import java.util.List;

public class VideoRepositoryImpl implements VideoRepository {
    private final JdbcTemplate jdbcTemplate;

    public VideoRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Video> findBySubject(String subject) {
        String sql = "SELECT * FROM videos WHERE subject = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> Video.builder()
                .id(rs.getLong("id"))
                .subject(rs.getString("subject"))
                .topic(rs.getString("topic"))
                .title(rs.getString("title"))
                .description(rs.getString("description"))
                .videoUrl(rs.getString("video_url"))
                .yandexDiskUrl(rs.getString("yandex_disk_url"))
                .build(), subject);
    }

    @Override
    public Video findById(Long id) {
        String sql = "SELECT * FROM videos WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> Video.builder()
                .id(rs.getLong("id"))
                .subject(rs.getString("subject"))
                .topic(rs.getString("topic"))
                .title(rs.getString("title"))
                .description(rs.getString("description"))
                .videoUrl(rs.getString("video_url"))
                .yandexDiskUrl(rs.getString("yandex_disk_url"))
                .build(), id);
    }

    public List<Video> findAll() {
        String sql = "SELECT * FROM videos ORDER BY subject, topic";
        return jdbcTemplate.query(sql, (rs, rowNum) -> Video.builder()
                .id(rs.getLong("id"))
                .subject(rs.getString("subject"))
                .topic(rs.getString("topic"))
                .title(rs.getString("title"))
                .description(rs.getString("description"))
                .videoUrl(rs.getString("video_url"))
                .yandexDiskUrl(rs.getString("yandex_disk_url"))
                .build());
    }
}