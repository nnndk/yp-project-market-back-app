package ru.yandex.practicum.mymarket.service.storage;

import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.mymarket.domain.exception.storage.DirectoryNotFountException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class LocalFileStorageService implements FileStorageService {

    private final String bucketDirName;
    private final Path bucketPath;


    public LocalFileStorageService(
            String storageRootDirName,
            String bucketDirName
    ) {
        if (storageRootDirName == null || storageRootDirName.isBlank()) {
            throw new IllegalArgumentException("Storage root directory cannot be null or blank");
        }

        Path storageRootPath = Paths.get(storageRootDirName).toAbsolutePath().normalize();
        validateDirName(bucketDirName);
        this.bucketDirName = bucketDirName;
        this.bucketPath = storageRootPath.resolve(bucketDirName).normalize();
        ensureDirectoryExists(bucketPath, bucketDirName);
    }

    private void validateDirName(String dirName) {
        if (dirName == null || !dirName.matches("[a-zA-Z0-9_-]+")) {
            throw new IllegalArgumentException(
                    "Invalid directory name in config: " + dirName);
        }
    }

    private void ensureDirectoryExists(Path path, String dirName) {
        if (!Files.isDirectory(path)) {
            throw new DirectoryNotFountException(dirName, path.toAbsolutePath().toString());
        }
    }

    @Override
    public String getBucketDirName() {
        return bucketDirName;
    }

    @Override
    public String saveFile(String uniqueFileName, MultipartFile file) {
        Path pathToSaveFile =  bucketPath.resolve(uniqueFileName).normalize();

        try {
            file.transferTo(pathToSaveFile);
            return uniqueFileName;
        } catch (IOException e) {
            throw new UncheckedIOException(String.format("Failed to save file to bucket `%s`", bucketDirName), e);
        }
    }
}
