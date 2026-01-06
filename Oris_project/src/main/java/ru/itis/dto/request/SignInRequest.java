package ru.itis.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SignInRequest {
    public final String email;
    public final String password;
}