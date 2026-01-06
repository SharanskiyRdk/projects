package ru.itis.servlets.main;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.itis.model.UserEntity;
import ru.itis.repository.UserTaskProgressRepository;
import ru.itis.repository.impl.UserTaskProgressRepositoryImpl;
import ru.itis.utils.PropertyReader;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

@WebServlet("/main")
public class MainServlet extends HttpServlet {
    private UserTaskProgressRepository progressRepository;
    private static final Logger logger = Logger.getLogger(MainServlet.class.getName());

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
            progressRepository = new UserTaskProgressRepositoryImpl(jdbcTemplate);

            logger.info("MainServlet initialized successfully");
        } catch (Exception e) {
            logger.severe("Error initializing MainServlet: " + e.getMessage());
            throw new RuntimeException("Failed to initialize MainServlet", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        Map<String, Integer> progressStats = new HashMap<>();

        // Инициализация статистики по умолчанию
        progressStats.put("attempted", 0);
        progressStats.put("completed", 0);
        progressStats.put("correct", 0);
        progressStats.put("inProgress", 0);
        progressStats.put("total", 0);

        if (session != null && session.getAttribute("user") != null) {
            UserEntity user = (UserEntity) session.getAttribute("user");
            try {
                // Используем обновленный метод
                Map<String, Integer> realStats = progressRepository.getProgressStatsByUser(user.getId());
                if (realStats != null && !realStats.isEmpty()) {
                    progressStats = realStats;
                    logger.info("Loaded real stats for user " + user.getEmail() +
                            ": " + progressStats.get("attempted") + " attempted tasks, " +
                            progressStats.get("correct") + " correct answers");
                } else {
                    logger.info("No stats found for user " + user.getEmail() + ", using defaults");
                }
            } catch (Exception e) {
                logger.warning("Error loading progress stats for user " +
                        (user != null ? user.getEmail() : "unknown") + ": " + e.getMessage());
                e.printStackTrace();
                // В случае ошибки используем значения по умолчанию
            }
        } else {
            logger.info("No user session found, using default stats");
        }

        req.setAttribute("progressStats", progressStats);

        RequestDispatcher dispatcher = req.getRequestDispatcher("/WEB-INF/views/main.jsp");
        dispatcher.forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        doGet(req, resp);
    }
}