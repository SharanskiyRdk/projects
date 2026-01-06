package ru.itis.listeners;

import org.springframework.jdbc.core.JdbcTemplate;
import ru.itis.config.DatabaseConfig;
import ru.itis.repository.*;
import ru.itis.repository.impl.*;
import ru.itis.service.*;
import ru.itis.service.impl.*;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class ProjectStartupListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();

        JdbcTemplate jdbcTemplate = DatabaseConfig.getJdbcTemplate();

        UserRepository userRepository = new UserRepositoryImpl(jdbcTemplate);
        TaskRepository taskRepository = new TaskRepositoryImpl(jdbcTemplate);
        TaskTypeRepository taskTypeRepository = new TaskTypeRepositoryImpl(jdbcTemplate);
        VideoRepository videoRepository = new VideoRepositoryImpl(jdbcTemplate);
        UserTaskProgressRepository progressRepository = new UserTaskProgressRepositoryImpl(jdbcTemplate);
        TaskFileRepository taskFileRepository = new TaskFileRepositoryImpl(jdbcTemplate);

        AuthDataValidationService validationService = new RegexpAuthDataValidationServiceImpl();
        PasswordEncoder passwordEncoder = new Argon2PasswordEncoder();
        AuthService authService = new AuthServiceImpl(userRepository, validationService, passwordEncoder);

        SelfCheckService selfCheckService = new SelfCheckService(taskRepository, taskTypeRepository);

        context.setAttribute("authService", authService);
        context.setAttribute("userRepository", userRepository);
        context.setAttribute("taskRepository", taskRepository);
        context.setAttribute("taskTypeRepository", taskTypeRepository);
        context.setAttribute("videoRepository", videoRepository);
        context.setAttribute("progressRepository", progressRepository);
        context.setAttribute("taskFileRepository", taskFileRepository);
        context.setAttribute("selfCheckService", selfCheckService);

        System.out.println("Application started - all services initialized");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("Application shutdown");
    }
}