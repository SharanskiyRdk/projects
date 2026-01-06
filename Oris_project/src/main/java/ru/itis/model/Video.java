package ru.itis.model;

import lombok.*;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Video implements Serializable {
    private Long id;
    private String subject;
    private String topic;
    private String title;
    private String description;
    private String videoUrl;
    private String yandexDiskUrl;

    public boolean hasYandexDisk() {
        return yandexDiskUrl != null && !yandexDiskUrl.trim().isEmpty();
    }
}
