package ru.yandex.practicum.mymarket.service.item.provider;

import ru.yandex.practicum.mymarket.domain.dto.common.PagedListDto;
import ru.yandex.practicum.mymarket.domain.dto.common.PaginationRequestDto;
import ru.yandex.practicum.mymarket.domain.dto.item.ItemDto;
import ru.yandex.practicum.mymarket.domain.model.item.ItemSortType;

import java.util.List;
import java.util.Map;

public interface ItemProviderService {

    PagedListDto<ItemDto> getItems(String search, PaginationRequestDto paginationDto, ItemSortType sortType);

    ItemDto findItemById(long id);

    List<ItemDto> findItemsByIds(Map<Long, Integer> mapIdCount);
}
