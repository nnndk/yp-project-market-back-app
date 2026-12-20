package ru.yandex.practicum.mymarket.domain.dto.item;

import ru.yandex.practicum.mymarket.domain.model.item.Item;
import ru.yandex.practicum.mymarket.domain.model.order.OrderItem;

public record ItemDto(
        long id,
        String title,
        String description,
        String imgPath,
        long price,
        int count
) {
    private static final String IMG_DIR = "img/item-img/";

    public static ItemDto fromModel(Item model, int count, String imgBasePath) {
        return new ItemDto(
                model.getId(),
                model.getTitle(),
                model.getDescription(),
                imgBasePath + model.getImgPath(),
                model.getPrice(),
                count
        );
    }

    public static ItemDto fromOrderItemModel(OrderItem model, String imgBasePath) {
        Item itemModel = model.getItem();
        return fromModel(itemModel, model.getCount(), imgBasePath);
    }

    public ItemDto withCount(int newCount) {
        return new ItemDto(id, title, description, imgPath, price, newCount);
    }
}