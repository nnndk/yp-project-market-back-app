package ru.yandex.practicum.mymarket.service.item.image;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.mymarket.service.storage.FileStorageService;
import ru.yandex.practicum.mymarket.service.storage.name.UniqueFileNameService;

@Service
public class ItemImageStorageServiceImpl implements ItemImageStorageService {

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
        String filename = getFilename(image.getOriginalFilename());
        fileStorageService.saveFile(filename, image);

        return filename;
    }

    private String getFilename(String originalFilename) {
        String generatedFilename = fileNameService.generateFileName();
        if (originalFilename == null) {
            return generatedFilename;
        }

        String[] fileNameParts = originalFilename.split("\\.");
        if (fileNameParts.length > 1) {
            String extension = fileNameParts[fileNameParts.length - 1];
            return String.format("%s.%s", generatedFilename, extension);
        }

        return generatedFilename;
    }
}
