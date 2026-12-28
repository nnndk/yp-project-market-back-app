package ru.yandex.practicum.mymarket.domain.dto.order;

import ru.yandex.practicum.mymarket.domain.dto.item.CartItemDto;
import ru.yandex.practicum.mymarket.domain.model.order.Order;

import java.util.List;

public record OrderDto(
        long id,
        List<CartItemDto> items,
        long totalSum
) {
    public static OrderDto fromModel(Order model, String imgBasePath) {
        return new OrderDto(
                model.getId(),
                model.getItems().stream().map(x -> CartItemDto.fromOrderItemModel(x, imgBasePath)).toList(),
                model.getTotalSum()
        );
    }
}