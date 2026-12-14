package ru.yandex.practicum.mymarket.utils;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.mymarket.domain.dto.common.PaginationRequestDto;
import ru.yandex.practicum.mymarket.domain.dto.common.PaginationResponseDto;
import ru.yandex.practicum.mymarket.domain.model.item.Item;

@Component
public class PaginationUtils {

    public Pageable getPageSettingsByPaginationRequest(PaginationRequestDto paginationDto, Sort sort) {
        return PageRequest.of(paginationDto.pageNumber() - 1, paginationDto.pageSize(), sort);
    }

    public PaginationResponseDto getPagingResponse(Page<Item> pagedItems) {
        return new PaginationResponseDto(
                pagedItems.getSize(),
                pagedItems.getNumber() + 1,
                pagedItems.hasPrevious(),
                pagedItems.hasNext()
        );
    }
}
