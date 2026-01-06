package ru.itis.service;

import ru.itis.dto.response.VariantCheckResult;
import ru.itis.model.Task;

import java.util.List;
import java.util.Map;

public interface VariantCheckingService {
    VariantCheckResult checkVariant(List<Task> variantTasks,
                                    Map<String, String[]> parameters,
                                    Long userId);
}