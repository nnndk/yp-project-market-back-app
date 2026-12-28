package ru.yandex.practicum.mymarket.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.yandex.practicum.mymarket.domain.dto.cart.CartPayloadDto;
import ru.yandex.practicum.mymarket.domain.model.cart.Cart;
import ru.yandex.practicum.mymarket.domain.model.common.CartItemActionType;
import ru.yandex.practicum.mymarket.service.cart.CartService;
import ru.yandex.practicum.mymarket.service.cart.CartSessionService;

@Controller
@RequestMapping("/cart")
@Validated
@RequiredArgsConstructor
public class CartController {

    private final CartSessionService cartSessionService;
    private final CartService cartService;


    @GetMapping("/items")
    public String getItems(
            Model model,
            HttpSession session
    ) {
        CartPayloadDto cartPayload = cartSessionService.getCartPayload(session);

        model.addAttribute("items", cartPayload.items());
        model.addAttribute("total", cartPayload.total());

        return "cart";
    }

    @PostMapping("/items")
    public String updateItemsCount(
            @RequestParam @Min(1) long id,
            @RequestParam String action,
            HttpSession session
    ) {
        CartItemActionType actionType = CartItemActionType.fromTypeName(action);

        Cart cart = cartSessionService.getOrCreateCart(session);
        cartService.updateItemCount(cart, id, actionType);

        return "redirect:/cart/items";
    }
}