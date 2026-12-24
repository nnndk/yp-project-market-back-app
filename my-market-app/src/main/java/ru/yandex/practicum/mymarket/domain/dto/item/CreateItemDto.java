package ru.yandex.practicum.mymarket.domain.dto.item;

public record CreateItemDto(
        String title,
        String description,
        long price
) {
}