package ru.itis.servlets.files;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.itis.dto.response.FileDownloadResult;
import ru.itis.repository.TaskFileRepository;
import ru.itis.repository.impl.TaskFileRepositoryImpl;
import ru.itis.service.FileDownloadService;
import ru.itis.service.impl.FileDownloadServiceImpl;
import ru.itis.utils.PropertyReader;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;

@WebServlet("/download-file")
public class FileDownloadServlet extends HttpServlet {
    private FileDownloadService fileDownloadService;

    @Override
    public void init() throws ServletException {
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
            TaskFileRepository taskFileRepository = new TaskFileRepositoryImpl(jdbcTemplate);

            String appPath = getServletContext().getRealPath("");
            String baseFilePath = appPath + File.separator + "files" + File.separator + "tasks";

            File baseDir = new File(baseFilePath);
            if (!baseDir.exists()) {
                baseDir.mkdirs();
            }

            fileDownloadService = new FileDownloadServiceImpl(
                    taskFileRepository, getServletContext(), baseFilePath
            );

        } catch (Exception e) {
            throw new ServletException("Error initializing FileDownloadServlet", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String fileIdParam = req.getParameter("id");
        Long fileId = parseFileId(fileIdParam);

        if (fileId == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "File ID not specified");
            return;
        }

        try {
            FileDownloadResult result = fileDownloadService.prepareFileDownload(fileId);

            if (result.errorMessage != null) {
                resp.sendError(result.statusCode, result.errorMessage);
                return;
            }

            sendFile(resp, result);

        } catch (Exception e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Error downloading file: " + e.getMessage());
        }
    }

    private Long parseFileId(String fileIdParam) {
        if (fileIdParam == null) return null;
        try {
            return Long.parseLong(fileIdParam);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void sendFile(HttpServletResponse resp, FileDownloadResult result)
            throws IOException {

        resp.setContentType(result.mimeType);
        resp.setHeader("Content-Disposition",
                "attachment; filename=\"" + encodeFileName(result.taskFile.getFileName()) + "\"");
        resp.setContentLength((int) result.physicalFile.length());
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        try (InputStream in = new FileInputStream(result.physicalFile);
             OutputStream out = resp.getOutputStream()) {

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            out.flush();
        }
    }

    private String encodeFileName(String fileName) {
        try {
            return new String(fileName.getBytes("UTF-8"), "ISO-8859-1");
        } catch (UnsupportedEncodingException e) {
            return fileName;
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "POST method is not supported");
    }
}