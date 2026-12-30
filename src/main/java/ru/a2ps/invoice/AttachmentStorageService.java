package ru.a2ps.invoice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class AttachmentStorageService {

    private final Path storageLocation;

    public AttachmentStorageService(
            @Value("${app.upload.dir}") String uploadDir) throws IOException {

        this.storageLocation = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(this.storageLocation);
    }

    public String storeFile(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();

        String extension = "";

        if (originalFilename != null) {
            int dotIndex = originalFilename.lastIndexOf('.');
            if (dotIndex >= 0) {
                extension = originalFilename.substring(dotIndex);
            }
        }

        String storedFilename = UUID.randomUUID() + extension;

        Path targetLocation = this.storageLocation
                .resolve(storedFilename)
                .normalize();

        if (!targetLocation.getParent().equals(this.storageLocation)) {
            throw new IOException("Invalid file path");
        }

        Files.copy(
                file.getInputStream(),
                targetLocation,
                StandardCopyOption.REPLACE_EXISTING
        );

        return storedFilename;
    }

    public Path loadFile(String filename) throws IOException {
        Path filePath = storageLocation.resolve(filename).normalize();

        if (!filePath.startsWith(storageLocation)) {
            throw new IOException("Invalid file path.");
        }

        return filePath;
    }

    public void deleteFile(String filename) throws IOException {
        Files.deleteIfExists(loadFile(filename));
    }
}