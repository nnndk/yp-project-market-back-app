package ru.yandex.practicum.mymarket.domain.dto.item;

import ru.yandex.practicum.mymarket.domain.model.item.Item;
import ru.yandex.practicum.mymarket.domain.model.order.OrderItem;

public record ItemDto(
        long id,
        String title,
        String description,
        String imgPath,
        long price
) {
    public static Item toModel(ItemDto dto) {
        return new Item(
                dto.id(),
                dto.title(),
                dto.description(),
                dto.imgPath(),
                dto.price()
        );
    }

    public static ItemDto fromModel(Item model, String imgBasePath) {
        return new ItemDto(
                model.getId(),
                model.getTitle(),
                model.getDescription(),
                imgBasePath + model.getImgPath(),
                model.getPrice()
        );
    }
}
