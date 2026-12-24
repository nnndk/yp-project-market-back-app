package ru.yandex.practicum.mymarket.domain.dto.item;

import ru.yandex.practicum.mymarket.domain.model.item.Item;

public record CartItemDto(
        long id,
        String title,
        String description,
        String imgPath,
        long price,
        int count
) {
    public static CartItemDto fromItemDto(ItemDto dto) {
        return new CartItemDto(
                dto.id(),
                dto.title(),
                dto.description(),
                dto.imgPath(),
                dto.price(),
                dto.count()
        );
    }

    public Item toModel() {
        return new Item(
                id,
                title,
                description,
                imgPath,
                price
        );
    }
}
