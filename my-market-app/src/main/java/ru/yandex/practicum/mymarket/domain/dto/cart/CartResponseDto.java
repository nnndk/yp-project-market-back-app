package ru.yandex.practicum.mymarket.domain.dto.cart;

import ru.yandex.practicum.mymarket.domain.dto.item.CartItemDto;

import java.util.List;

public record CartResponseDto(
        List<CartItemDto> items,
        long total
) {
    public static CartResponseDto empty() {
        return new CartResponseDto(
                List.of(),
                0
        );
    }
}
