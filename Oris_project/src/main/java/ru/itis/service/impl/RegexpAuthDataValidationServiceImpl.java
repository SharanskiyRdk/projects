package ru.itis.service.impl;

import ru.itis.dto.FieldErrorDto;
import ru.itis.dto.request.SignInRequest;
import ru.itis.dto.request.SignUpRequest;
import ru.itis.service.AuthDataValidationService;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class RegexpAuthDataValidationServiceImpl implements AuthDataValidationService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("\\S+@\\S+\\.\\S+");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9]).*");

    @Override
    public List<FieldErrorDto> validateSignIn(SignInRequest request) {
        List<FieldErrorDto> errors = new ArrayList<>();

        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            errors.add(new FieldErrorDto("email", "Email обязателен"));
        } else if (!EMAIL_PATTERN.matcher(request.getEmail()).matches()) {
            errors.add(new FieldErrorDto("email", "Неверный формат email"));
        }

        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            errors.add(new FieldErrorDto("password", "Пароль обязателен"));
        } else if (!PASSWORD_PATTERN.matcher(request.getPassword()).matches()) {
            errors.add(new FieldErrorDto("password", "Неверный формат пароля(заглавные и обычные буквы, цифры"));
        } else if (request.getPassword().length() < 8) {
            errors.add(new FieldErrorDto("password", "Password too short"));
        }

        return errors;
    }

    @Override
    public List<FieldErrorDto> validateSignUp(SignUpRequest request) {
        List<FieldErrorDto> errors = new ArrayList<>();

        // Валидация email
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            errors.add(new FieldErrorDto("email", "Email обязателен"));
        } else if (!EMAIL_PATTERN.matcher(request.getEmail()).matches()) {
            errors.add(new FieldErrorDto("email", "Неверный формат email"));
        }

        // Валидация пароля
        if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            errors.add(new FieldErrorDto("password", "Пароль обязателен"));
        } else if (!PASSWORD_PATTERN.matcher(request.getPassword()).matches()) {
            errors.add(new FieldErrorDto("password", "Пароль должен содержать минимум 6 символов"));
        }

        // Валидация подтверждения пароля
        if (request.getConfirmPassword() == null || request.getConfirmPassword().trim().isEmpty()) {
            errors.add(new FieldErrorDto("confirmPassword", "Подтверждение пароля обязательно"));
        } else if (!request.getPassword().equals(request.getConfirmPassword())) {
            errors.add(new FieldErrorDto("confirmPassword", "Пароли не совпадают"));
        }
        return errors;
    }
}