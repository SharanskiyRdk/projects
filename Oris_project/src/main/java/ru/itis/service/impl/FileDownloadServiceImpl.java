package ru.itis.service.impl;

import ru.itis.dto.response.FileDownloadResult;
import ru.itis.model.TaskFile;
import ru.itis.repository.TaskFileRepository;
import ru.itis.service.FileDownloadService;

import javax.servlet.ServletContext;
import java.io.File;

public class FileDownloadServiceImpl implements FileDownloadService {
    private final TaskFileRepository taskFileRepository;
    private final ServletContext servletContext;
    private final String baseFilePath;

    public FileDownloadServiceImpl(TaskFileRepository taskFileRepository,
                                   ServletContext servletContext,
                                   String baseFilePath) {
        this.taskFileRepository = taskFileRepository;
        this.servletContext = servletContext;
        this.baseFilePath = baseFilePath;
    }

    @Override
    public FileDownloadResult prepareFileDownload(Long fileId) {
        if (fileId == null) {
            return FileDownloadResult.builder()
                    .errorMessage("File ID not specified")
                    .statusCode(400)
                    .build();
        }

        TaskFile taskFile = taskFileRepository.findById(fileId);
        if (taskFile == null) {
            return FileDownloadResult.builder()
                    .errorMessage("File not found in database")
                    .statusCode(404)
                    .build();
        }

        String filePath = getSafeFilePath(taskFile.getFilePath(), taskFile.getFileName());
        File physicalFile = new File(filePath); // Создаем File напрямую

        if (!physicalFile.exists()) {
            return FileDownloadResult.builder()
                    .taskFile(taskFile)
                    .errorMessage("File not found on server: " + taskFile.getFileName())
                    .statusCode(404)
                    .build();
        }

        if (!isFileAccessAllowed(physicalFile, baseFilePath)) {
            return FileDownloadResult.builder()
                    .taskFile(taskFile)
                    .errorMessage("Access denied")
                    .statusCode(403)
                    .build();
        }

        String mimeType = getMimeType(physicalFile.getName());

        return FileDownloadResult.builder()
                .taskFile(taskFile)
                .physicalFile(physicalFile)
                .mimeType(mimeType)
                .statusCode(200)
                .build();
    }

    @Override
    public boolean isFileAccessAllowed(File file, String basePath) {
        try {
            String canonicalFilePath = file.getCanonicalPath();
            String canonicalBasePath = new File(basePath).getCanonicalPath();
            return canonicalFilePath.startsWith(canonicalBasePath);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String getMimeType(String fileName) {
        String mimeType = servletContext.getMimeType(fileName);
        return mimeType != null ? mimeType : "application/octet-stream";
    }

    private String getSafeFilePath(String filePath, String fileName) {
        if (filePath != null && !filePath.trim().isEmpty()) {
            File absoluteFile = new File(filePath);
            if (absoluteFile.exists()) {
                return filePath;
            }
        }

        if (filePath != null && filePath.startsWith("/WEB-INF/")) {
            return servletContext.getRealPath(filePath);
        }

        String projectPath = baseFilePath + File.separator +
                fileName.replace("/files/inf/", "");
        File projectFile = new File(projectPath);
        if (projectFile.exists()) {
            return projectPath;
        }

        return servletContext.getRealPath("") + filePath;
    }
}