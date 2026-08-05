package iuh.fit.ktpm18a.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

@Component
@Slf4j
public class FileStorageUtil {

    private final Path storageDirectory = Paths.get("uploads", "signatures");

    public FileStorageUtil() {
        try {
            Files.createDirectories(storageDirectory);
        } catch (IOException e) {
            log.error("Could not initialize storage directory: {}", e.getMessage());
            throw new RuntimeException("Could not initialize storage directory", e);
        }
    }

    public String saveFile(byte[] content, String filenamePrefix, String fileExtension) {
        String filename = filenamePrefix + "_" + UUID.randomUUID() + fileExtension;
        Path targetPath = storageDirectory.resolve(filename);
        try {
            Files.write(targetPath, content, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            log.info("Saved file successfully to: {}", targetPath.toAbsolutePath());
            return targetPath.toAbsolutePath().toString();
        } catch (IOException e) {
            log.error("Failed to write file to {}: {}", targetPath, e.getMessage());
            throw new RuntimeException("Failed to store file", e);
        }
    }

    public byte[] loadFile(String absolutePath) {
        Path path = Paths.get(absolutePath);
        try {
            return Files.readAllBytes(path);
        } catch (IOException e) {
            log.error("Failed to read file from path {}: {}", absolutePath, e.getMessage());
            throw new RuntimeException("Failed to read file", e);
        }
    }
}
