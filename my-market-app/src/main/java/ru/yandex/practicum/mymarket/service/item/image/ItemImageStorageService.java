package ru.yandex.practicum.mymarket.service.item.image;

import org.springframework.web.multipart.MultipartFile;

public interface ItemImageStorageService {

    String getItemImageBucketPath();

    String save(MultipartFile image);
}
