package ru.yandex.practicum.mymarket.service.item.provider;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.mymarket.domain.dto.common.PagedListDto;
import ru.yandex.practicum.mymarket.domain.dto.common.PaginationRequestDto;
import ru.yandex.practicum.mymarket.domain.dto.item.ItemDto;
import ru.yandex.practicum.mymarket.domain.exception.base.NotFoundException;
import ru.yandex.practicum.mymarket.domain.model.item.Item;
import ru.yandex.practicum.mymarket.domain.model.item.ItemSortType;
import ru.yandex.practicum.mymarket.repository.ItemRepository;
import ru.yandex.practicum.mymarket.service.item.image.ItemImageStorageService;
import ru.yandex.practicum.mymarket.utils.PaginationUtils;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ItemProviderServiceImpl implements ItemProviderService {

    private final ItemImageStorageService itemImageStorageService;
    private final ItemRepository itemRepository;
    private final PaginationUtils paginationUtils;


    @Override
    public PagedListDto<ItemDto> getItems(String search, PaginationRequestDto paginationDto, ItemSortType sortType) {
        Sort sort = getSortSettingsBySortType(sortType);
        Pageable pageSettings = paginationUtils.getPageSettingsByPaginationRequest(paginationDto, sort);

        Page<Item> pagedItems;
        boolean needSearch = search != null && !search.isBlank();

        if (needSearch) {
            pagedItems = itemRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                    search, search, pageSettings);
        } else {
            pagedItems = itemRepository.findAll(pageSettings);
        }

        return new PagedListDto<>(
                paginationUtils.getPagingResponse(pagedItems),
                pagedItems.stream().map(x -> ItemDto.fromModel(x, 0,
                                itemImageStorageService.getItemImageBucketPath())
                ).toList()
        );
    }

    @Override
    public ItemDto findItemById(long id) {
        Item item = itemRepository.findById(id).orElseThrow(
                () -> new NotFoundException(String.format("Item with id = %d not found", id)));

        return ItemDto.fromModel(item, 0, itemImageStorageService.getItemImageBucketPath());
    }

    @Override
    public List<ItemDto> findItemsByIds(Map<Long, Integer> mapIdCount) {
        List<Item> items = itemRepository.findAllById(mapIdCount.keySet());

        return items.stream().map(
                x -> ItemDto.fromModel(x, mapIdCount.getOrDefault(x.getId(), 0),
                        itemImageStorageService.getItemImageBucketPath())
                ).toList();
    }

    private Sort getSortSettingsBySortType(ItemSortType sortType) {
        return switch (sortType) {
            case ItemSortType.NO -> Sort.by("id").ascending();
            case ItemSortType.ALPHA -> Sort.by("title").ascending();
            case ItemSortType.PRICE -> Sort.by("price").ascending();
        };
    }
}