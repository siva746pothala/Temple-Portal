package com.temple.web.service;

import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class LocalMediaStorageService {

    private static final Set<String> ALLOWED_CATEGORIES = Set.of("gallery", "offerings", "rooms", "hero", "logo");
    private static final Map<String, String> ALLOWED_MIME_TO_EXT = Map.of(
        "image/jpeg", ".jpg",
        "image/png", ".png",
        "image/webp", ".webp"
    );

    private final Path baseUploadPath;
    private final Tika tika = new Tika();

    public LocalMediaStorageService(@Value("${app.upload.dir:./temple-uploads}") String uploadDir) throws IOException {
        this.baseUploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        for (String category : ALLOWED_CATEGORIES) {
            Files.createDirectories(this.baseUploadPath.resolve(category));
        }
    }

    public String storeImage(MultipartFile file, String category) throws IOException {
        if (!ALLOWED_CATEGORIES.contains(category)) {
            throw new IllegalArgumentException("Invalid upload category");
        }
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file is empty");
        }

        String detectedMime;
        try (InputStream is = file.getInputStream()) {
            detectedMime = tika.detect(is);
        }

        String extension = ALLOWED_MIME_TO_EXT.get(detectedMime);
        if (extension == null) {
            throw new IllegalArgumentException("Unsupported image format. Only JPEG, PNG, and WebP are allowed.");
        }

        String safeFilename = UUID.randomUUID() + extension;
        Path categoryDir = baseUploadPath.resolve(category).normalize();
        Path targetFile = categoryDir.resolve(safeFilename).normalize();

        if (!targetFile.startsWith(categoryDir)) {
            throw new SecurityException("Invalid file path detected");
        }

        try (InputStream is = file.getInputStream()) {
            Files.copy(is, targetFile, StandardCopyOption.REPLACE_EXISTING);
        }
        return safeFilename;
    }

    public Resource loadAsResource(String category, String filename) throws IOException {
        if (!ALLOWED_CATEGORIES.contains(category) || !filename.matches("^[a-zA-Z0-9._-]+$")) {
            throw new SecurityException("Invalid media path");
        }

        Path categoryDir = baseUploadPath.resolve(category).normalize();
        Path filePath = categoryDir.resolve(filename).normalize();

        if (!filePath.startsWith(categoryDir) || !Files.exists(filePath)) {
            throw new NoSuchFileException("Media file not found");
        }

        return new UrlResource(filePath.toUri());
    }

    public void deleteFile(String category, String filename) {
        if (filename == null || filename.isBlank() || !ALLOWED_CATEGORIES.contains(category)) {
            return;
        }
        if (!filename.matches("^[a-zA-Z0-9._-]+$")) {
            return;
        }
        try {
            Path categoryDir = baseUploadPath.resolve(category).normalize();
            Path filePath = categoryDir.resolve(filename).normalize();
            if (filePath.startsWith(categoryDir)) {
                Files.deleteIfExists(filePath);
            }
        } catch (IOException ignored) {
            // Best-effort cleanup
        }
    }

    public long countFiles(String category) {
        if (!ALLOWED_CATEGORIES.contains(category)) {
            return 0;
        }
        Path categoryDir = baseUploadPath.resolve(category).normalize();
        try (var stream = Files.list(categoryDir)) {
            return stream.filter(Files::isRegularFile).count();
        } catch (IOException e) {
            return 0;
        }
    }

    public java.util.List<String> listFilenames(String category) {
        if (!ALLOWED_CATEGORIES.contains(category)) {
            return java.util.List.of();
        }
        Path categoryDir = baseUploadPath.resolve(category).normalize();
        try (var stream = Files.list(categoryDir)) {
            return stream.filter(Files::isRegularFile)
                    .map(p -> p.getFileName().toString())
                    .sorted()
                    .toList();
        } catch (IOException e) {
            return java.util.List.of();
        }
    }
}
