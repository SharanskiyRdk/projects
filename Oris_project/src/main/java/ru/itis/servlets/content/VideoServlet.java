package ru.itis.servlets.content;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.itis.model.Video;
import ru.itis.repository.impl.VideoRepositoryImpl;
import ru.itis.utils.PropertyReader;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/video")
public class VideoServlet extends HttpServlet {
    private VideoRepositoryImpl repository;

    @Override
    public void init() {
        initializeRepository();
    }

    private void initializeRepository() {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(PropertyReader.get("db.url"));
        dataSource.setUsername(PropertyReader.get("db.username"));
        dataSource.setPassword(PropertyReader.get("db.password"));
        dataSource.setDriverClassName(PropertyReader.get("db.driver"));

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        repository = new VideoRepositoryImpl(jdbcTemplate);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        String id = req.getParameter("id");

        List<Video> videos = repository.findAll();
        req.setAttribute("videos", videos);
        req.getRequestDispatcher("/WEB-INF/views/video.jsp").forward(req, resp);
    }
}