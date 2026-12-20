package ru.yandex.practicum.mymarket.domain.dto.order;

import ru.yandex.practicum.mymarket.domain.dto.item.ItemDto;
import ru.yandex.practicum.mymarket.domain.model.order.Order;

import java.util.List;

public record OrderDto(
        long id,
        List<ItemDto> items,
        long totalSum
) {
    public static OrderDto fromModel(Order model, String imgBasePath) {
        return new OrderDto(
                model.getId(),
                model.getItems().stream().map(x -> ItemDto.fromOrderItemModel(x, imgBasePath)).toList(),
                model.getTotalSum()
        );
    }
}