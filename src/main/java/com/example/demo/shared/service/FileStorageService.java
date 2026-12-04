package com.example.demo.shared.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path root;

    public FileStorageService(@Value("${app.upload-dir:uploads}") String uploadDir) throws IOException {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    public Path getRoot() {
        return root;
    }

    public StoredFile store(MultipartFile file) throws IOException {
        String original = file.getOriginalFilename() == null ? "archivo" : file.getOriginalFilename();
        original = Paths.get(original).getFileName().toString();
        String extension = "";
        int dot = original.lastIndexOf('.');
        if (dot >= 0) {
            extension = original.substring(dot).toLowerCase(Locale.ROOT).replaceAll("[^.a-z0-9]", "");
        }
        String stored = UUID.randomUUID().toString().replace("-", "") + extension;
        Path target = root.resolve(stored).normalize();
        if (!target.startsWith(root)) {
            throw new IOException("Ruta de archivo no válida");
        }
        try (InputStream input = file.getInputStream()) {
            Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return new StoredFile(original, stored, file.getContentType(), file.getSize());
    }

    public record StoredFile(String originalName, String storedName, String contentType, long size) {
    }
}
