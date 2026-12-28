package ru.yandex.practicum.mymarket.domain.dto.cart;

import ru.yandex.practicum.mymarket.domain.dto.item.CartItemDto;

import java.util.List;

public record CartPayloadDto(
        List<CartItemDto> items,
        long total
) {
    public static CartPayloadDto empty() {
        return new CartPayloadDto(
                List.of(),
                0
        );
    }
}
