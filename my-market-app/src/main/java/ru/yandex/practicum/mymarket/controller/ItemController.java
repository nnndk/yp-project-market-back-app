package ru.yandex.practicum.mymarket.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.mymarket.domain.dto.cart.CartPayloadDto;
import ru.yandex.practicum.mymarket.domain.dto.common.PagedListDto;
import ru.yandex.practicum.mymarket.domain.dto.common.PaginationRequestDto;
import ru.yandex.practicum.mymarket.domain.dto.item.CartItemDto;
import ru.yandex.practicum.mymarket.domain.dto.item.CreateItemDto;
import ru.yandex.practicum.mymarket.domain.dto.item.ItemDto;
import ru.yandex.practicum.mymarket.domain.model.cart.Cart;
import ru.yandex.practicum.mymarket.domain.model.common.CartItemActionType;
import ru.yandex.practicum.mymarket.domain.model.common.ItemActionType;
import ru.yandex.practicum.mymarket.domain.model.item.ItemSortType;
import ru.yandex.practicum.mymarket.service.cart.CartService;
import ru.yandex.practicum.mymarket.service.cart.CartSessionService;
import ru.yandex.practicum.mymarket.service.item.manager.ItemManagerService;
import ru.yandex.practicum.mymarket.service.item.provider.ItemProviderService;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping
@Validated
@RequiredArgsConstructor
public class ItemController {

    private final CartSessionService cartSessionService;
    private final ItemProviderService itemProviderService;
    private final ItemManagerService itemManagerService;
    private final CartService cartService;


    @GetMapping(value = {
            "/",
            "/items"
    })
    public String getItems(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "NO") String sort,
            @RequestParam(defaultValue = "1") @Min(1) int pageNumber,
            @RequestParam(defaultValue = "5") @Min(1) int pageSize,
            Model model,
            HttpSession session
    ) {
        ItemSortType sortType = ItemSortType.fromTypeName(sort);
        PaginationRequestDto pagingRequestDto = new PaginationRequestDto(pageSize, pageNumber);
        PagedListDto<ItemDto> itemsPaged = itemProviderService.getItems(search, pagingRequestDto, sortType);
        CartPayloadDto cartPayload = cartSessionService.getCartPayload(session);

        Map<Long, Integer> itemsCountInCart = cartPayload.items().stream().collect(
                Collectors.toMap(CartItemDto::id, CartItemDto::count));
        List<CartItemDto> cartItems = itemsPaged.payload().stream()
                .map(dto -> CartItemDto.fromItemDto(dto, itemsCountInCart.getOrDefault(dto.id(), 0)))
                .toList();

        model.addAttribute("search", search);
        model.addAttribute("sort", sortType.getTypeName());
        model.addAttribute("paging", itemsPaged.paging());
        model.addAttribute("items", cartItems);

        return "items";
    }

    @GetMapping("/items/{id}")
    public String getItemById(
            @PathVariable("id") @Min(1) long id,
            Model model,
            HttpSession session
    ) {
        ItemDto item = itemProviderService.findItemById(id);
        CartPayloadDto cartPayload = cartSessionService.getCartPayload(session);
        CartItemDto cartItem = cartPayload.items().stream().filter(x -> x.id() == id).findFirst()
                .orElse(CartItemDto.fromItemDto(item, 0));

        model.addAttribute("item", cartItem);
        return "item";
    }

    @PostMapping("/items")
    public String updateItemCount(
            @RequestParam @Min(1) long id,
            @RequestParam String action,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "NO") String sort,
            @RequestParam(defaultValue = "1") @Min(1) int pageNumber,
            @RequestParam(defaultValue = "5") @Min(1) int pageSize,
            HttpSession session
    ) {
        ItemActionType actionType = ItemActionType.fromTypeName(action);
        Cart cart = cartSessionService.getOrCreateCart(session);
        cartService.updateItemCount(cart, id, CartItemActionType.fromItemActionType(actionType));

        return String.format("redirect:/items?search=%s&sort=%s&pageNumber=%d&pageSize=%d",
                search, sort, pageNumber, pageSize);
    }

    @PostMapping("/items/{id}")
    public String updateItemCountById(
            @PathVariable("id") @Min(1) long id,
            @RequestParam String action,
            HttpSession session
    ) {
        ItemActionType actionType = ItemActionType.fromTypeName(action);
        Cart cart = cartSessionService.getOrCreateCart(session);
        cartService.updateItemCount(cart, id, CartItemActionType.fromItemActionType(actionType));

        return String.format("redirect:/items/%d", id);
    }

    @GetMapping("/items/add")
    public String addItemPage() {
            return "add-item";
    }

    @PostMapping(value = "/items/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String addItem(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam @Min(1) long price,
            @RequestParam(required = false) MultipartFile image
    ) {
        itemManagerService.create(new CreateItemDto(title, description, price), image);
        return "redirect:/items";
    }
}