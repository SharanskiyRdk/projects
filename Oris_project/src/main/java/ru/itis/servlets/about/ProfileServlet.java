package ru.itis.servlets.about;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.itis.model.UserEntity;
import ru.itis.model.UserTaskProgress;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private UserTaskProgressRepository progressRepository;
    private static final Logger logger = Logger.getLogger(ProfileServlet.class.getName());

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

            logger.info("ProfileServlet initialized successfully");
        } catch (Exception e) {
            logger.severe("Error initializing ProfileServlet: " + e.getMessage());
            throw new RuntimeException("Failed to initialize ProfileServlet", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        UserEntity user = (UserEntity) session.getAttribute("user");
        logger.info("Loading profile for user: " + user.getEmail());

        try {
            Map<String, Integer> progressStats = progressRepository.getProgressStatsByUser(user.getId());
            double averageScore = progressRepository.getAverageScoreByUser(user.getId());

            List<UserTaskProgress> allProgress = progressRepository.findByUserId(user.getId());

            List<UserTaskProgress> completedProgress = new ArrayList<>();
            List<UserTaskProgress> inProgress = new ArrayList<>();

            for (UserTaskProgress progress : allProgress) {
                if ("completed".equals(progress.getStatus())) {
                    completedProgress.add(progress);
                } else {
                    inProgress.add(progress);
                }
            }

            logger.info("User " + user.getEmail() + " - Attempted: " + progressStats.get("attempted") +
                    ", Completed: " + completedProgress.size() +
                    ", In Progress: " + inProgress.size());

            req.setAttribute("progressStats", progressStats);
            req.setAttribute("averageScore", averageScore);
            req.setAttribute("recentProgress", completedProgress);
            req.setAttribute("allProgress", allProgress);
            req.setAttribute("inProgress", inProgress);
            req.setAttribute("user", user);

            // Рассчитываем процент успеха
            int successRate = 0;
            if (progressStats.get("attempted") > 0) {
                successRate = (int) Math.round((double) progressStats.get("correct") / progressStats.get("attempted") * 100);
            }
            req.setAttribute("successRate", successRate);

            RequestDispatcher dispatcher = req.getRequestDispatcher("/WEB-INF/views/profile.jsp");
            dispatcher.forward(req, resp);

        } catch (Exception e) {
            logger.severe("Error loading profile for user " + user.getEmail() + ": " + e.getMessage());
            e.printStackTrace();
            req.setAttribute("error", "Ошибка загрузки данных профиля");
            RequestDispatcher dispatcher = req.getRequestDispatcher("/WEB-INF/views/profile.jsp");
            dispatcher.forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        doGet(req, resp);
    }
}