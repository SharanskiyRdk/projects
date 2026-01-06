package ru.itis.servlets.training;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.itis.dto.response.VariantCheckResult;
import ru.itis.model.Task;
import ru.itis.model.UserEntity;
import ru.itis.repository.TaskRepository;
import ru.itis.repository.UserTaskProgressRepository;
import ru.itis.repository.impl.TaskRepositoryImpl;
import ru.itis.repository.impl.UserTaskProgressRepositoryImpl;
import ru.itis.service.VariantCheckingService;
import ru.itis.service.impl.VariantCheckingServiceImpl;
import ru.itis.utils.PropertyReader;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@WebServlet("/check-variant")
public class CheckVariantServlet extends HttpServlet {
    private VariantCheckingService variantCheckingService;

    @Override
    public void init() {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(PropertyReader.get("db.url"));
        dataSource.setUsername(PropertyReader.get("db.username"));
        dataSource.setPassword(PropertyReader.get("db.password"));
        dataSource.setDriverClassName(PropertyReader.get("db.driver"));

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        TaskRepository taskRepository = new TaskRepositoryImpl(jdbcTemplate);
        UserTaskProgressRepository progressRepository = new UserTaskProgressRepositoryImpl(jdbcTemplate);

        variantCheckingService = new VariantCheckingServiceImpl(taskRepository, progressRepository);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null) {
            resp.sendRedirect(req.getContextPath() + "/trainer");
            return;
        }

        try {
            @SuppressWarnings("unchecked")
            List<Task> variantTasks = (List<Task>) session.getAttribute("variantTasks");

            if (variantTasks == null || variantTasks.isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/trainer");
                return;
            }

            Long userId = getUserIdFromSession(session);
            VariantCheckResult result = variantCheckingService.checkVariant(
                    variantTasks, req.getParameterMap(), userId
            );

            clearVariantSession(session);
            setResultAttributes(req, result);

            req.getRequestDispatcher("/WEB-INF/views/result.jsp").forward(req, resp);

        } catch (Exception e) {
            clearVariantSession(session);
            throw new ServletException("Ошибка при проверке варианта", e);
        }
    }

    private Long getUserIdFromSession(HttpSession session) {
        Object user = session.getAttribute("user");
        return (user instanceof UserEntity) ? ((UserEntity) user).getId() : null;
    }

    private void clearVariantSession(HttpSession session) {
        if (session != null) {
            session.removeAttribute("variantTasks");
            session.removeAttribute("variantDifficultyMode");
            session.setAttribute("variantFinished", true);
        }
    }

    private void setResultAttributes(HttpServletRequest req, VariantCheckResult result) {
        req.setAttribute("results", result.results);
        req.setAttribute("correctCount", result.correctCount);
        req.setAttribute("totalCount", result.totalCount);
    }

}