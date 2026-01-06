package ru.itis.dto.response;

import lombok.Builder;
import ru.itis.model.TaskFile;
import java.io.File;

@Builder
public class FileDownloadResult {
    public final TaskFile taskFile;
    public final File physicalFile;
    public final String mimeType;
    public final String errorMessage;
    public final int statusCode;
}