package ru.yandex.practicum.mymarket.service.item.manager;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.mymarket.domain.dto.item.CreateItemDto;
import ru.yandex.practicum.mymarket.domain.model.item.Item;
import ru.yandex.practicum.mymarket.repository.ItemRepository;
import ru.yandex.practicum.mymarket.service.item.image.ItemImageStorageService;

@Service
@RequiredArgsConstructor
public class ItemManagerServiceImpl implements ItemManagerService {

    private final ItemImageStorageService imageStorageService;
    private final ItemRepository itemRepository;


    @Override
    public void create(CreateItemDto dto, MultipartFile image) {
        String imgPath = null;
        if (image != null && !image.isEmpty()) {
            imgPath = imageStorageService.save(image);
        }

        itemRepository.save(new Item(null, dto.title(), dto.description(), imgPath, dto.price()));
    }
}