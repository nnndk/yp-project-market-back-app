package ru.yandex.practicum.mymarket.service.item;

import ru.yandex.practicum.mymarket.domain.dto.common.PagedListDto;
import ru.yandex.practicum.mymarket.domain.dto.common.PaginationRequestDto;
import ru.yandex.practicum.mymarket.domain.dto.item.ItemDto;
import ru.yandex.practicum.mymarket.domain.model.common.ItemSortType;

public interface ItemProviderService {

    PagedListDto<ItemDto> getItems(String search, PaginationRequestDto paginationDto, ItemSortType sortType);
}
