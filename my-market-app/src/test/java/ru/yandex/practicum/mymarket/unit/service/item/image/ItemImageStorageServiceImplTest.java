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
import ru.yandex.practicum.mymarket.service.item.image.ItemImageStorageServiceImpl;
import ru.yandex.practicum.mymarket.service.storage.FileStorageService;
import ru.yandex.practicum.mymarket.service.storage.name.UniqueFileNameService;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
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


    private byte[] imageBytes(String format) throws IOException {
        BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, format, out);
        return out.toByteArray();
    }

    private MockMultipartFile file(String originalFilename, byte[] content) {
        return new MockMultipartFile("image", originalFilename, "application/octet-stream", content);
    }


    @Nested
    class GetItemImageBucketPath {

        @Test
        void returnsBucketDirNameWithTrailingSlash() {
            when(itemImageFileStorageService.getBucketDirName()).thenReturn("item-img");

            assertThat(service.getItemImageBucketPath()).isEqualTo("item-img/");
        }
    }


    @Nested
    class Save {

        @Test
        void pngImage_savedWithPngExtension() throws IOException {
            when(fileNameService.generateFileName()).thenReturn("generated-uuid");

            String result = service.save(file("image.png", imageBytes("png")));

            assertThat(result).isEqualTo("generated-uuid.png");
        }

        @ParameterizedTest
        @MethodSource("validFormats")
        void validImageFormats_detectedFromContent(String format, String expectedExtension) throws IOException {
            when(fileNameService.generateFileName()).thenReturn("generated-uuid");

            String result = service.save(file("image." + format, imageBytes(format)));

            assertThat(result).isEqualTo("generated-uuid." + expectedExtension);
        }

        static Stream<Arguments> validFormats() {
            return Stream.of(
                    Arguments.of("png", "png"),
                    Arguments.of("jpeg", "jpg"),
                    Arguments.of("gif", "gif"),
                    Arguments.of("bmp", "bmp")
            );
        }

        @Test
        void extensionFromContent_notFromOriginalFilename() throws IOException {
            when(fileNameService.generateFileName()).thenReturn("generated-uuid");

            String result = service.save(file("evil.html", imageBytes("png")));

            assertThat(result).isEqualTo("generated-uuid.png");
        }

        @Test
        void savesFileThroughStorageService() throws IOException {
            when(fileNameService.generateFileName()).thenReturn("generated-uuid");
            MockMultipartFile file = file("image.png", imageBytes("png"));

            service.save(file);

            verify(fileNameService).generateFileName();
            verify(itemImageFileStorageService).saveFile(eq("generated-uuid.png"), eq(file));
        }

        @Test
        void svgContent_rejected() {
            byte[] svg = "<svg xmlns=\"http://www.w3.org/2000/svg\"><script>alert(1)</script></svg>"
                    .getBytes(StandardCharsets.UTF_8);

            assertThatThrownBy(() -> service.save(file("image.svg", svg)))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void htmlContent_rejected() {
            byte[] html = "<html><script>alert(1)</script></html>".getBytes(StandardCharsets.UTF_8);

            assertThatThrownBy(() -> service.save(file("image.png", html)))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void plainTextContent_rejected() {
            byte[] text = "just some text".getBytes(StandardCharsets.UTF_8);

            assertThatThrownBy(() -> service.save(file("image.png", text)))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void emptyImage_rejected() {
            assertThatThrownBy(() -> service.save(file("image.png", new byte[0])))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void nullImage_rejected() {
            assertThatThrownBy(() -> service.save(null))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void corruptedPng_rejected() throws IOException {
            byte[] validPng = imageBytes("png");
            byte[] corrupted = new byte[validPng.length / 2];
            System.arraycopy(validPng, 0, corrupted, 0, corrupted.length);

            assertThatThrownBy(() -> service.save(file("image.png", corrupted)))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}