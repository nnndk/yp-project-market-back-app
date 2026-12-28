package ru.yandex.practicum.mymarket.service.item.image;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.mymarket.service.storage.FileStorageService;
import ru.yandex.practicum.mymarket.service.storage.name.UniqueFileNameService;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

@Service
public class ItemImageStorageServiceImpl implements ItemImageStorageService {

    private static final Map<String, String> ALLOWED_EXTENSIONS_CONTENT_TYPES_MAP = Map.of(
            "png", "png",
            "jpeg", "jpg",
            "jpg", "jpg",
            "gif", "gif",
            "bmp", "bmp"
    );

    private final UniqueFileNameService fileNameService;
    private final FileStorageService fileStorageService;


    public ItemImageStorageServiceImpl(
            @Qualifier("itemImageFileStorageService") FileStorageService fileStorageService,
            UniqueFileNameService fileNameService
    ) {
        this.fileStorageService = fileStorageService;
        this.fileNameService = fileNameService;
    }


    @Override
    public String getItemImageBucketPath() {
        return String.format("%s/", fileStorageService.getBucketDirName());
    }

    @Override
    public String save(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("Image is empty");
        }

        byte[] bytes;
        try {
            bytes = image.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read uploaded image", e);
        }

        String extension = detectExtension(bytes);
        String filename = fileNameService.generateFileName() + "." + extension;
        fileStorageService.saveFile(filename, image);

        return filename;
    }

    private String detectExtension(byte[] bytes) {
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            if (input == null) {
                throw new IllegalArgumentException("Unsupported image format");
            }

            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw new IllegalArgumentException("Unsupported image format");
            }

            ImageReader reader = readers.next();
            String format = reader.getFormatName().toLowerCase(Locale.ROOT);
            String extension = ALLOWED_EXTENSIONS_CONTENT_TYPES_MAP.get(format);

            if (extension == null) {
                throw new IllegalArgumentException("Unsupported image format: " + format);
            }

            reader.setInput(input);
            reader.read(0);

            return extension;
        } catch (IOException e) {
            throw new IllegalArgumentException("Invalid image content", e);
        }
    }
}