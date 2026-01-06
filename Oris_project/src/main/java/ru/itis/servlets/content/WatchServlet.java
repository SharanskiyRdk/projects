package ru.itis.servlets.content;

import ru.itis.model.Video;
import ru.itis.repository.VideoRepository;
import ru.itis.repository.impl.VideoRepositoryImpl;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/watch")
public class WatchServlet extends HttpServlet {
    private VideoRepository repository;

    @Override
    public void init() {
        repository = (VideoRepository) getServletContext().getAttribute("videoRepository");

        if (repository == null) {
            repository = new VideoRepositoryImpl(ru.itis.config.DatabaseConfig.getJdbcTemplate());
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String idParam = req.getParameter("id");
        if (idParam == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Не указан id видео");
            return;
        }

        try {
            Long id = Long.parseLong(idParam);
            Video video = repository.findById(id);

            if (video == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Видео не найдено");
                return;
            }

            req.setAttribute("video", video);
            RequestDispatcher dispatcher = req.getRequestDispatcher("/WEB-INF/views/watch.jsp");
            dispatcher.forward(req, resp);

        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Неверный формат id");
        }
    }
}