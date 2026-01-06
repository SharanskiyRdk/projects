package ru.itis.service;

import ru.itis.dto.response.FileDownloadResult;
import ru.itis.model.TaskFile;

import java.io.File;

public interface FileDownloadService {
    FileDownloadResult prepareFileDownload(Long fileId);
    boolean isFileAccessAllowed(File file, String basePath);
    String getMimeType(String fileName);
}