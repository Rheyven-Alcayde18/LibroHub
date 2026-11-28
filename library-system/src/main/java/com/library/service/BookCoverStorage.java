package com.library.service;

import java.io.IOException;
import java.nio.file.*;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class BookCoverStorage {
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private final Path uploadDir = Paths.get("uploads", "books").toAbsolutePath().normalize();

    public String store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) return null;
        if (file.getSize() > MAX_BYTES) throw new IllegalArgumentException("Book cover must be 5 MB or smaller.");
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!ALLOWED_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Only JPG, PNG, and WEBP book cover images are allowed.");
        }
        String extension = switch (contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> throw new IllegalArgumentException("Unsupported image type.");
        };
        Files.createDirectories(uploadDir);
        String filename = UUID.randomUUID() + extension;
        Path destination = uploadDir.resolve(filename).normalize();
        if (!destination.startsWith(uploadDir)) throw new IllegalArgumentException("Invalid upload path.");
        file.transferTo(destination);
        return "/uploads/books/" + filename;
    }

    public void delete(String imagePath) {
        if (imagePath == null || !imagePath.startsWith("/uploads/books/")) return;
        String filename = imagePath.substring("/uploads/books/".length());
        if (filename.isEmpty() || filename.contains("/") || filename.contains("\\") || filename.contains("..")) return;
        try { Files.deleteIfExists(uploadDir.resolve(filename).normalize()); }
        catch (IOException ignored) { }
    }
}
