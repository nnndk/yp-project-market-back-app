package ru.yandex.practicum.mymarket.domain.dto.common;

public record PaginationRequestDto(
        int pageSize,
        int pageNumber
) { }
