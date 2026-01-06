package ru.itis.servlets.auth;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.itis.dto.request.SignInRequest;
import ru.itis.dto.response.AuthResponse;
import ru.itis.model.UserEntity;
import ru.itis.repository.UserRepository;
import ru.itis.repository.impl.UserRepositoryImpl;
import ru.itis.service.AuthDataValidationService;
import ru.itis.service.AuthService;
import ru.itis.service.PasswordEncoder;
import ru.itis.service.impl.Argon2PasswordEncoder;
import ru.itis.service.impl.AuthServiceImpl;
import ru.itis.service.impl.RegexpAuthDataValidationServiceImpl;
import ru.itis.utils.PropertyReader;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;
import java.util.logging.Logger;

@WebServlet("/login")
public class SignInServlet extends HttpServlet {
    private static final Logger logger = Logger.getLogger(SignInServlet.class.getName());

    private AuthService authService;
    private UserRepository userRepository;

    @Override
    public void init() {
        try {
            HikariDataSource dataSource = new HikariDataSource();
            dataSource.setJdbcUrl(PropertyReader.get("db.url"));
            dataSource.setUsername(PropertyReader.get("db.username"));
            dataSource.setPassword(PropertyReader.get("db.password"));
            dataSource.setDriverClassName(PropertyReader.get("db.driver"));
            dataSource.setMaximumPoolSize(10);
            dataSource.setMinimumIdle(2);
            dataSource.setIdleTimeout(300000);
            dataSource.setConnectionTimeout(2000);

            JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);

            userRepository = new UserRepositoryImpl(jdbcTemplate);

            AuthDataValidationService validationService = new RegexpAuthDataValidationServiceImpl();
            PasswordEncoder passwordEncoder = new Argon2PasswordEncoder();

            authService = new AuthServiceImpl(userRepository, validationService, passwordEncoder);

            logger.info("SignInServlet initialized successfully");
        } catch (Exception e) {
            logger.severe("Error initializing SignInServlet: " + e.getMessage());
            throw new RuntimeException("Failed to initialize SignInServlet", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.removeAttribute("errors");

        String message = req.getParameter("message");
        if ("logout_success".equals(message)) {
            req.setAttribute("successMessage", "Вы успешно вышли из системы");
        }

        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String email = req.getParameter("email");
        String password = req.getParameter("password");

        logger.info("Login attempt for email: " + (email != null ? email : "null"));

        try {
            SignInRequest request = SignInRequest.builder()
                    .email(email)
                    .password(password)
                    .build();

            AuthResponse response = authService.signIn(request);

            if (response.success) {
                Optional<UserEntity> userOpt = userRepository.findByEmail(email);
                if (userOpt.isPresent()) {
                    HttpSession session = req.getSession(true);
                    session.setAttribute("user", userOpt.get());
                    session.setMaxInactiveInterval(60 * 60); // 1 час

                    logger.info("Successful login for user: " + email);

                    String redirectUrl = (String) session.getAttribute("redirectAfterLogin");
                    if (redirectUrl != null && !redirectUrl.isEmpty()) {
                        session.removeAttribute("redirectAfterLogin");
                        resp.sendRedirect(redirectUrl);
                    } else {
                        resp.sendRedirect(req.getContextPath() + "/main");
                    }
                    return;
                } else {
                    logger.warning("User not found in database after successful auth: " + email);
                    req.setAttribute("errors", java.util.List.of(
                            new ru.itis.dto.FieldErrorDto("email", "Пользователь не найден")
                    ));
                }
            } else {
                logger.warning("Failed login attempt for email: " + email);
                if (response.errors != null && !response.errors.isEmpty()) {
                    req.setAttribute("errors", response.errors);
                } else {
                    req.setAttribute("errors", java.util.List.of(
                            new ru.itis.dto.FieldErrorDto("email", "Неверный email или пароль")
                    ));
                }
            }
        } catch (Exception e) {
            logger.severe("Unexpected error during login for email " + email + ": " + e.getMessage());
            e.printStackTrace();

            req.setAttribute("errors", java.util.List.of(
                    new ru.itis.dto.FieldErrorDto("system", "Внутренняя ошибка сервера. Попробуйте позже.")
            ));
        }

        RequestDispatcher dispatcher = req.getRequestDispatcher("/WEB-INF/views/login.jsp");
        dispatcher.forward(req, resp);
    }
}