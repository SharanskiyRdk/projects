package ru.itis.dto.response;

import lombok.Builder;
import ru.itis.model.Task;
import java.util.Map;

@Builder
public class VariantCheckResult {
    public final Map<Task, Boolean> results;
    public final int correctCount;
    public final int totalCount;
}