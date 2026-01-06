package ru.itis.repository;

import ru.itis.model.Video;
import java.util.List;

public interface VideoRepository {
    List<Video> findBySubject(String subject);
    Video findById(Long id);
}