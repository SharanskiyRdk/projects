package ru.itis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;

@Builder
@AllArgsConstructor
public class FieldErrorDto {
    public final String field;
    public final String message;
}