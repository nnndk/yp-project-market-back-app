package ru.yandex.practicum.mymarket.domain.dto.item;

import ru.yandex.practicum.mymarket.domain.model.item.Item;

public record ItemDto(
        long id,
        String title,
        String description,
        String imgPath,
        long price,
        int count
) {
    public static ItemDto fromModel(Item model, int count) {
        return new ItemDto(
                model.getId(),
                model.getTitle(),
                model.getDescription(),
                model.getImgPath(),
                model.getPrice(),
                count
        );
    }

    public ItemDto withCount(int newCount) {
        return new ItemDto(id, title, description, imgPath, price, newCount);
    }
}
