package ru.itis.servlets.auth;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.itis.dto.request.SignUpRequest;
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

@WebServlet("/register")
public class SignUpServlet extends HttpServlet {
    private static final Logger logger = Logger.getLogger(SignUpServlet.class.getName());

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
            this.userRepository = new UserRepositoryImpl(jdbcTemplate);

            AuthDataValidationService validationService = new RegexpAuthDataValidationServiceImpl();
            PasswordEncoder passwordEncoder = new Argon2PasswordEncoder();

            this.authService = new AuthServiceImpl(userRepository, validationService, passwordEncoder);

            logger.info("SignUpServlet initialized successfully");
        } catch (Exception e) {
            logger.severe("Error initializing SignUpServlet: " + e.getMessage());
            throw new RuntimeException("Failed to initialize SignUpServlet", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.removeAttribute("errors");
        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        String nickname = req.getParameter("nickname");

        logger.info("Registration attempt for email: " + (email != null ? email : "null"));

        try {
            // Создаем запрос на регистрацию
            SignUpRequest request = SignUpRequest.builder()
                    .email(email)
                    .password(password)
                    .confirmPassword(confirmPassword)
                    .nickname(nickname)
                    .build();

            AuthResponse response = authService.signUp(request);

            if (response.success) {
                // Регистрация успешна
                Optional<UserEntity> userOpt = userRepository.findByEmail(email);
                if (userOpt.isPresent()) {
                    HttpSession session = req.getSession(true);
                    session.setAttribute("user", userOpt.get());
                    session.setMaxInactiveInterval(60 * 60);

                    logger.info("Successful registration and auto-login for user: " + email);

                    resp.sendRedirect(req.getContextPath() + "/main?message=registration_success");
                    return;
                } else {
                    logger.warning("User not found after successful registration: " + email);
                    req.setAttribute("error", "Регистрация успешна, но произошла ошибка автоматического входа. Пожалуйста, войдите вручную.");
                    req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
                    return;
                }
            } else {
                logger.warning("Failed registration attempt for email: " + email);
                if (response.errors != null && !response.errors.isEmpty()) {
                    req.setAttribute("errors", response.errors);
                } else {
                    req.setAttribute("error", "Ошибка регистрации. Попробуйте еще раз.");
                }
            }
        } catch (Exception e) {
            logger.severe("Unexpected error during registration for email " + email + ": " + e.getMessage());
            e.printStackTrace();
            req.setAttribute("error", "Внутренняя ошибка сервера. Попробуйте позже.");
        }

        req.setAttribute("email", email);
        req.setAttribute("nickname", nickname);

        RequestDispatcher dispatcher = req.getRequestDispatcher("/WEB-INF/views/register.jsp");
        dispatcher.forward(req, resp);
    }
}