package com.tourbooking.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

@Service
public class ImageStorageService {

    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final Map<String, String> TYPES =
            Map.of("image/jpeg", ".jpg", "image/png", ".png", "image/webp", ".webp");

    private final Path dir;

    public ImageStorageService(@Value("${app.upload-dir:uploads}") String uploadDir) {
        this.dir = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create the upload folder: " + dir, e);
        }
    }

    public Path getDir() {
        return dir;
    }

    /**
     * Saves an uploaded photo and returns its web path (for example /uploads/abc.jpg).
     * Returns null when no file was chosen. The file name is generated here, so the
     * name sent by the browser is never used.
     */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        if (file.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("The photo must be 5 MB or smaller");
        }
        String type = file.getContentType();
        String extension = type == null ? null : TYPES.get(type.toLowerCase());
        if (extension == null) {
            throw new IllegalArgumentException("Only JPG, PNG or WebP photos are allowed");
        }
        String name = UUID.randomUUID().toString().replace("-", "") + extension;
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, dir.resolve(name));
        } catch (IOException e) {
            throw new IllegalArgumentException("The photo could not be saved, please try again");
        }
        return "/uploads/" + name;
    }
}
