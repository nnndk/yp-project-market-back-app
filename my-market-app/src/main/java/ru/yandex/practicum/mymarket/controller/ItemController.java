package ru.yandex.practicum.mymarket.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.yandex.practicum.mymarket.domain.dto.common.PagedListDto;
import ru.yandex.practicum.mymarket.domain.dto.common.PaginationRequestDto;
import ru.yandex.practicum.mymarket.domain.dto.item.ItemDto;
import ru.yandex.practicum.mymarket.domain.model.common.ItemSortType;
import ru.yandex.practicum.mymarket.service.item.ItemProviderService;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

@Controller
@RequestMapping
@Validated
@RequiredArgsConstructor
public class ItemController {

    private final ItemProviderService itemService;


    @GetMapping(value = {
            "/",
            "/items"
    })
    public String getItems(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "NO") String sort,
            @RequestParam(defaultValue = "1") @Min(1) int pageNumber,
            @RequestParam(defaultValue = "5") @Min(1) @Max(100) int pageSize,
            Model model
    ) {
        ItemSortType sortType = ItemSortType.fromTypeName(sort);
        PaginationRequestDto pagingRequestDto = new PaginationRequestDto(pageSize, pageNumber);
        PagedListDto<ItemDto> itemsPaged = itemService.getItems(search, pagingRequestDto, sortType);

        model.addAttribute("sort", sortType.getTypeName());
        model.addAttribute("paging", itemsPaged.paging());
        model.addAttribute("items", itemsPaged.payload());

        return "items";
    }
}
