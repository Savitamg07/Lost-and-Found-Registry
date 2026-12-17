package com.lostfound.util;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import javax.servlet.ServletContext;
import javax.servlet.http.Part;

/**
 * Validates and stores uploaded item images safely.
 */
public class FileUploadUtil {

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024; // 5 MB
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(".jpg", ".jpeg", ".png", ".gif", ".webp");

    private FileUploadUtil() {}

    /**
     * Validates and saves an uploaded image Part into /uploads.
     * Returns null if no file was uploaded, or throws IllegalArgumentException on invalid type/size.
     */
    public static String saveImage(Part filePart, ServletContext context) throws IOException {
        if (filePart == null || filePart.getSize() == 0) {
            return null;
        }

        if (filePart.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Image size must not exceed 5 MB.");
        }

        String contentType = filePart.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
            throw new IllegalArgumentException("Only image files (JPG, PNG, GIF, WEBP) are allowed.");
        }

        String submittedName = extractFileName(filePart);
        String ext = getExtension(submittedName).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("Invalid image format. Allowed: JPG, JPEG, PNG, GIF, WEBP.");
        }

        String uploadRoot = context.getRealPath("/uploads");
        if (uploadRoot == null) {
            uploadRoot = System.getProperty("java.io.tmpdir") + File.separator + "lostfound_uploads";
        }
        Path uploadDir = Paths.get(uploadRoot);
        Files.createDirectories(uploadDir);

        String uniqueName = UUID.randomUUID().toString() + ext;
        Path target = uploadDir.resolve(uniqueName);

        try (InputStream in = filePart.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }

        return "uploads/" + uniqueName;
    }

    private static String extractFileName(Part part) {
        String header = part.getHeader("content-disposition");
        if (header == null) {
            return "";
        }
        for (String token : header.split(";")) {
            if (token.trim().startsWith("filename")) {
                String name = token.substring(token.indexOf('=') + 1).trim().replace("\"", "");
                return Paths.get(name).getFileName().toString();
            }
        }
        return "";
    }

    private static String getExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return (dot >= 0) ? filename.substring(dot) : "";
    }
}
