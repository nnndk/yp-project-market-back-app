package ru.yandex.practicum.mymarket.domain.dto.common;

public record PaginationResponseDto(
        int pageSize,
        int pageNumber,
        boolean hasPrevious,
        boolean hasNext
) { }
