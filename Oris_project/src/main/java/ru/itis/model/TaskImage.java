package ru.itis.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskImage implements Serializable {
    private Long id;
    private Long taskId;
    private byte[] imageData;
    private String imageUrl;
    private String caption;
    private Integer imageOrder;
}
