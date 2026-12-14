package ru.yandex.practicum.mymarket.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.yandex.practicum.mymarket.domain.dto.common.PagedListDto;
import ru.yandex.practicum.mymarket.domain.dto.common.PaginationRequestDto;
import ru.yandex.practicum.mymarket.domain.dto.item.ItemDto;
import ru.yandex.practicum.mymarket.domain.model.common.ActionType;
import ru.yandex.practicum.mymarket.domain.model.item.ItemSortType;
import ru.yandex.practicum.mymarket.service.item.provider.ItemProviderService;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping
@Validated
@RequiredArgsConstructor
public class ItemController {

    private static final String CART_ATTR = "cart";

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
            Model model,
            HttpSession session
    ) {
        ItemSortType sortType = ItemSortType.fromTypeName(sort);
        PaginationRequestDto pagingRequestDto = new PaginationRequestDto(pageSize, pageNumber);
        PagedListDto<ItemDto> itemsPaged = itemService.getItems(search, pagingRequestDto, sortType);

        Map<Long, Integer> cart = getCart(session);
        List<ItemDto> itemsWithCount = itemsPaged.payload().stream()
                .map(dto -> dto.withCount(cart.getOrDefault(dto.id(), 0)))
                .toList();

        model.addAttribute("search", search);
        model.addAttribute("sort", sortType.getTypeName());
        model.addAttribute("paging", itemsPaged.paging());
        model.addAttribute("items", itemsWithCount);

        return "items";
    }

    @PostMapping("/items")
    public String updateItemsCount(
            @RequestParam @Min(1) long id,
            @RequestParam String action,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "NO") String sort,
            @RequestParam(defaultValue = "1") @Min(1) int pageNumber,
            @RequestParam(defaultValue = "5") @Min(1) @Max(100) int pageSize,
            HttpSession session
    ) {
        ActionType actionType = ActionType.fromTypeName(action);
        Map<Long, Integer> cart = getCart(session);

        int current = cart.getOrDefault(id, 0);
        int updated = switch (actionType) {
            case PLUS -> current + 1;
            case MINUS -> Math.max(0, current - 1);
        };

        if (updated == 0) {
            cart.remove(id);
        } else {
            cart.put(id, updated);
        }

        return String.format("redirect:/items?search=%s&sort=%s&pageNumber=%d&pageSize=%d",
                search, sort, pageNumber, pageSize);
    }

    @SuppressWarnings("unchecked")
    private Map<Long, Integer> getCart(HttpSession session) {
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute(CART_ATTR);
        if (cart == null) {
            cart = new HashMap<>();
            session.setAttribute(CART_ATTR, cart);
        }

        return cart;
    }
}
