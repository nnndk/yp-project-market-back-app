package ru.yandex.practicum.mymarket.service.storage;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    String getBucketDirName();

    String saveFile(String uniqueFileName, MultipartFile file);
}