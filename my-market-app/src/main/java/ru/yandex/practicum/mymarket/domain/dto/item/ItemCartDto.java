package ru.yandex.practicum.mymarket.domain.dto.item;

public record ItemCartDto(
        long id,
        String title,
        String description,
        String imgPath,
        long price,
        int count
) {
    public static ItemCartDto fromItemDto(ItemDto dto) {
        return new ItemCartDto(
                dto.id(),
                dto.title(),
                dto.description(),
                dto.imgPath(),
                dto.price(),
                dto.count()
        );
    }
}
