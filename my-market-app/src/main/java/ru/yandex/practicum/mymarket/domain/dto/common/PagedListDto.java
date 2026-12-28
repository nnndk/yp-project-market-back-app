package ru.yandex.practicum.mymarket.domain.dto.common;

import java.util.List;

public record PagedListDto<T>(
        PaginationResponseDto paging,
        List<T> payload
) { }
