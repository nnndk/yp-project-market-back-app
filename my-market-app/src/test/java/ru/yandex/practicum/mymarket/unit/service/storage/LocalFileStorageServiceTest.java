package ru.yandex.practicum.mymarket.unit.service.storage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.mymarket.domain.exception.storage.DirectoryNotFountException;
import ru.yandex.practicum.mymarket.service.storage.LocalFileStorageService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

@SpringBootTest
public class LocalFileStorageServiceTest {

    @TempDir
    Path tempDir;

    private LocalFileStorageService service;

    @BeforeEach
    void setUp() throws IOException {
        Files.createDirectories(tempDir.resolve("test-bucket"));
        service = new LocalFileStorageService(
                tempDir.toString(), "test-bucket");
    }

    @Nested
    class Constructor {

        @ParameterizedTest
        @ValueSource(strings = {"", " "})
        void nullOrBlankRoot_throws(String root) {
            assertThatThrownBy(() -> new LocalFileStorageService(
                    root, "test-bucket"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Storage root directory cannot be null or blank");
        }

        @ParameterizedTest
        @ValueSource(strings = {"", " ", "test/bucket", "test.bucket", "test bucket", "../test", "..", "."})
        void invalidBucketName_throws(String bucket) {
            assertThatThrownBy(() -> new LocalFileStorageService(
                    tempDir.toString(), bucket))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Invalid directory name in config");
        }

        @Test
        void missingBucketDir_throws() {
            assertThatThrownBy(() -> new LocalFileStorageService(
                    tempDir.toString(), "nonexistent-bucket"))
                    .isInstanceOf(DirectoryNotFountException.class)
                    .hasMessageContaining("nonexistent-bucket");
        }
    }

    @Nested
    class SaveFile {

        @Test
        void savesFile_returnsGeneratedName() throws IOException {
            MockMultipartFile file = new MockMultipartFile(
                    "file", "image.png", "image/png", "content".getBytes());

            String result = service.saveFile("fixed-file-name", file);

            assertThat(result).isEqualTo("fixed-file-name");
            Path saved = tempDir.resolve("test-bucket").resolve("fixed-file-name");
            assertThat(saved).exists();
            assertThat(Files.readAllBytes(saved)).isEqualTo("content".getBytes());
        }

        @Test
        void transferFails_throwsUnchecked() throws IOException {
            MultipartFile file = mock(MultipartFile.class);
            doThrow(new IOException("boom")).when(file).transferTo(any(Path.class));

            assertThatThrownBy(() -> service.saveFile("fixed-file-name", file))
                    .isInstanceOf(java.io.UncheckedIOException.class)
                    .hasMessageContaining("test-bucket")
                    .hasCauseInstanceOf(IOException.class);
        }
    }
}