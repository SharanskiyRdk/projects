package ru.itis.model;

import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskFile implements Serializable {
    private Long id;
    private Long taskId;
    private String fileName;
    private String filePath;
    private String fileType; // data, program, input, output
    private String description;
    private LocalDateTime uploadDate;
}