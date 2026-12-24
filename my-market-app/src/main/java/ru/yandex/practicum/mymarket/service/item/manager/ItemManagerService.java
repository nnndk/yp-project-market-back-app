package ru.yandex.practicum.mymarket.service.item.manager;

import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.mymarket.domain.dto.item.CreateItemDto;

public interface ItemManagerService {

    void create(CreateItemDto dto, MultipartFile image);
}
