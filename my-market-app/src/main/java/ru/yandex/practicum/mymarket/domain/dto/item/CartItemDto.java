package ru.yandex.practicum.mymarket.domain.dto.item;

import ru.yandex.practicum.mymarket.domain.model.item.Item;
import ru.yandex.practicum.mymarket.domain.model.order.OrderItem;

public record CartItemDto(
        long id,
        String title,
        String description,
        String imgPath,
        long price,
        int count
) {
    public static CartItemDto fromModel(Item model, int count, String imgBasePath) {
        return new CartItemDto(
                model.getId(),
                model.getTitle(),
                model.getDescription(),
                imgBasePath + model.getImgPath(),
                model.getPrice(),
                count
        );
    }

    public static CartItemDto fromItemDto(ItemDto dto, int count) {
        return new CartItemDto(
                dto.id(),
                dto.title(),
                dto.description(),
                dto.imgPath(),
                dto.price(),
                count
        );
    }

    public static CartItemDto fromOrderItemModel(OrderItem model, String imgBasePath) {
        Item itemModel = model.getItem();
        return fromModel(itemModel, model.getCount(), imgBasePath);
    }

    public static Item toModel(CartItemDto dto) {
        return new Item(
                dto.id(),
                dto.title(),
                dto.description(),
                dto.imgPath(),
                dto.price()
        );
    }
}
