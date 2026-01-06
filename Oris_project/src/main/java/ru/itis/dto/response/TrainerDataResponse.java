package ru.itis.dto.response;

import lombok.Builder;
import ru.itis.model.TaskType;
import java.util.List;
import java.util.Map;

@Builder
public class TrainerDataResponse {
    public final String subject;
    public final List<TaskType> tasks;
    public final Map<Long, Map<String, Integer>> difficultyStats;
    public final Map<Long, String> mostFrequentDifficulty;
    public final Map<String, Integer> overallStats;
}