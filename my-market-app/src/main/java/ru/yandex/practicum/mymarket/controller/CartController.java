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
import ru.yandex.practicum.mymarket.domain.dto.cart.CartResponseDto;
import ru.yandex.practicum.mymarket.domain.model.cart.Cart;
import ru.yandex.practicum.mymarket.domain.model.common.CartItemActionType;
import ru.yandex.practicum.mymarket.domain.model.common.ItemActionType;
import ru.yandex.practicum.mymarket.service.cart.CartService;

@Controller
@RequestMapping("/cart")
@Validated
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;


    @GetMapping("/items")
    public String getItems(
            Model model,
            HttpSession session
    ) {
        Cart cart = cartService.getCart(session);
        CartResponseDto cartDto = cartService.getAllCartItems(cart);

        model.addAttribute("items", cartDto.items());
        model.addAttribute("total", cartDto.total());

        return "cart";
    }

    @PostMapping("/items")
    public String updateItemsCount(
            @RequestParam @Min(1) long id,
            @RequestParam String action,
            HttpSession session
    ) {
        CartItemActionType actionType = CartItemActionType.fromTypeName(action);

        Cart cart = cartService.getCart(session);
        cartService.updateItemCount(cart, id, actionType);

        return "redirect:/cart/items";
    }
}
