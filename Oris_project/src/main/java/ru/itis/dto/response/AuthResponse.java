package ru.itis.dto.response;

import lombok.Builder;
import ru.itis.dto.FieldErrorDto;

import java.util.List;

@Builder
public class AuthResponse {
    public final boolean success;
    public final List<FieldErrorDto> errors;
}