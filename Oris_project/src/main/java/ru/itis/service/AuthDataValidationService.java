package ru.itis.service;

import ru.itis.dto.FieldErrorDto;
import ru.itis.dto.request.SignInRequest;
import ru.itis.dto.request.SignUpRequest;

import java.util.List;

public interface AuthDataValidationService {
    List<FieldErrorDto> validateSignIn(SignInRequest request);
    List<FieldErrorDto> validateSignUp(SignUpRequest request);
}