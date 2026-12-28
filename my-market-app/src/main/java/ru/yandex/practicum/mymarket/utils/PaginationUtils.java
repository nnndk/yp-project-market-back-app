package ru.yandex.practicum.mymarket.utils;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.mymarket.domain.dto.common.PaginationRequestDto;
import ru.yandex.practicum.mymarket.domain.dto.common.PaginationResponseDto;

@Component
public class PaginationUtils {

    public Pageable getPageSettingsByPaginationRequest(PaginationRequestDto paginationDto, Sort sort) {
        if (paginationDto.pageNumber() < 1) {
            throw new IllegalArgumentException(
                    "pageNumber must be >= 1, got: " + paginationDto.pageNumber());
        }
        if (paginationDto.pageSize() < 1) {
            throw new IllegalArgumentException(
                    "pageSize must be >= 1, got: " + paginationDto.pageSize());
        }

        return PageRequest.of(paginationDto.pageNumber() - 1, paginationDto.pageSize(), sort);
    }

    public PaginationResponseDto getPagingResponse(Page<?> pagedItems) {
        return new PaginationResponseDto(
                pagedItems.getSize(),
                pagedItems.getNumber() + 1,
                pagedItems.hasPrevious(),
                pagedItems.hasNext()
        );
    }
}
