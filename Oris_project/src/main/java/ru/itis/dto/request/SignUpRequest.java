package ru.itis.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SignUpRequest {
    public final String email;
    public final String password;
    public final String nickname;
    public final String confirmPassword;
}