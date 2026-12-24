package ru.yandex.practicum.mymarket.unit.service.item.image;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.mymarket.service.item.image.ItemImageStorageServiceImpl;
import ru.yandex.practicum.mymarket.service.storage.FileStorageService;
import ru.yandex.practicum.mymarket.service.storage.name.UniqueFileNameService;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
public class ItemImageStorageServiceImplTest {

    @MockitoBean
    private FileStorageService itemImageFileStorageService;

    @MockitoBean
    private UniqueFileNameService fileNameService;

    @Autowired
    private ItemImageStorageServiceImpl service;


    @Nested
    class GetItemImageBucketPath {

        @Test
        void returnsBucketDirNameWithTrailingSlash() {
            when(itemImageFileStorageService.getBucketDirName()).thenReturn("item-img");

            assertThat(service.getItemImageBucketPath()).isEqualTo("item-img/");
        }

        @Test
        void emptyBucketDirName_returnsSlashOnly() {
            when(itemImageFileStorageService.getBucketDirName()).thenReturn("");

            assertThat(service.getItemImageBucketPath()).isEqualTo("/");
        }

        @Test
        void delegatesToFileStorageService() {
            when(itemImageFileStorageService.getBucketDirName()).thenReturn("item-img");

            service.getItemImageBucketPath();

            verify(itemImageFileStorageService).getBucketDirName();
        }
    }


    @Nested
    class Save {

        @Test
        void nullOriginalFilename_usesGeneratedWithoutExtension() {
            when(fileNameService.generateFileName()).thenReturn("generated-uuid");
            MultipartFile file = mock(MultipartFile.class);
            when(file.getOriginalFilename()).thenReturn(null);

            String result = service.save(file);

            assertThat(result).isEqualTo("generated-uuid");
        }

        @Test
        void savesFileThroughStorageService() {
            when(fileNameService.generateFileName()).thenReturn("generated-uuid");
            MultipartFile file = new MockMultipartFile("image", "image.png", "image/png", new byte[0]);

            service.save(file);

            verify(fileNameService).generateFileName();
            verify(itemImageFileStorageService).saveFile(eq("generated-uuid.png"), eq(file));
        }

        @ParameterizedTest
        @MethodSource("extensionCases")
        void extensionExtraction(String originalFilename, String expectedFilename) {
            when(fileNameService.generateFileName()).thenReturn("generated-uuid");
            MultipartFile file = new MockMultipartFile(
                    "image", originalFilename, "application/octet-stream", new byte[0]);

            assertThat(service.save(file)).isEqualTo(expectedFilename);
        }

        static Stream<Arguments> extensionCases() {
            return Stream.of(
                    Arguments.of("image.png", "generated-uuid.png"),
                    Arguments.of("image.jpg", "generated-uuid.jpg"),
                    Arguments.of("image.PNG", "generated-uuid.PNG"),
                    Arguments.of("image", "generated-uuid"),
                    Arguments.of("archive.tar.gz", "generated-uuid.gz"),
                    Arguments.of("a.b.c.d", "generated-uuid.d"),
                    Arguments.of("image.", "generated-uuid"),
                    Arguments.of(".png", "generated-uuid.png"),
                    Arguments.of("", "generated-uuid")
            );
        }
    }
}