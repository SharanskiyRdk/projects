package ru.itis.service.impl;

import ru.itis.dto.request.SignInRequest;
import ru.itis.dto.request.SignUpRequest;
import ru.itis.dto.response.AuthResponse;
import ru.itis.model.UserEntity;
import ru.itis.repository.UserRepository;
import ru.itis.service.AuthDataValidationService;
import ru.itis.service.AuthService;
import ru.itis.service.PasswordEncoder;
import ru.itis.service.impl.RegexpAuthDataValidationServiceImpl;
import ru.itis.service.impl.Argon2PasswordEncoder;

import java.util.List;
import java.util.Optional;

public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final AuthDataValidationService validationService;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepository userRepository,
                           AuthDataValidationService validationService,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.validationService = validationService;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.validationService = new RegexpAuthDataValidationServiceImpl();
        this.passwordEncoder = new Argon2PasswordEncoder();
    }

    @Override
    public AuthResponse signIn(SignInRequest request) {
        // Валидация
        List<ru.itis.dto.FieldErrorDto> errors = validationService.validateSignIn(request);
        if (!errors.isEmpty()) {
            return AuthResponse.builder()
                    .success(false)
                    .errors(errors)
                    .build();
        }

        // Поиск пользователя
        Optional<UserEntity> userOpt = userRepository.findByEmail(request.email);
        if (userOpt.isEmpty()) {
            return AuthResponse.builder()
                    .success(false)
                    .errors(List.of(new ru.itis.dto.FieldErrorDto("email", "Пользователь с таким email не найден")))
                    .build();
        }

        // Проверка пароля
        UserEntity user = userOpt.get();
        if (!passwordEncoder.matches(request.password, user.getPassword())) {
            return AuthResponse.builder()
                    .success(false)
                    .errors(List.of(new ru.itis.dto.FieldErrorDto("password", "Неверный пароль")))
                    .build();
        }

        return AuthResponse.builder()
                .success(true)
                .build();
    }

    @Override
    public AuthResponse signUp(SignUpRequest request) {
        List<ru.itis.dto.FieldErrorDto> errors = validationService.validateSignUp(request);
        if (!errors.isEmpty()) {
            return AuthResponse.builder()
                    .success(false)
                    .errors(errors)
                    .build();
        }

        Optional<UserEntity> existingUser = userRepository.findByEmail(request.email);
        if (existingUser.isPresent()) {
            return AuthResponse.builder()
                    .success(false)
                    .errors(List.of(new ru.itis.dto.FieldErrorDto("email", "Пользователь с таким email уже существует")))
                    .build();
        }

        UserEntity newUser = UserEntity.builder()
                .email(request.email)
                .password(passwordEncoder.encode(request.password))
                .nickname(request.nickname)
                .build();

        userRepository.save(newUser);

        return AuthResponse.builder()
                .success(true)
                .build();
    }
}