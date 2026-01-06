package ru.itis.dto.request;

import lombok.Builder;

import java.util.Map;

@Builder
public class VariantCreationRequest {
    public final String subject;
    public final String difficultyMode;
    public final Map<String, String[]> parameters;
}