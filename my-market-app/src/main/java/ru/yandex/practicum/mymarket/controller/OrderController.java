package ru.yandex.practicum.mymarket.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.mymarket.domain.dto.cart.CartPayloadDto;
import ru.yandex.practicum.mymarket.domain.dto.order.OrderDto;
import ru.yandex.practicum.mymarket.domain.model.cart.Cart;
import ru.yandex.practicum.mymarket.service.cart.CartService;
import ru.yandex.practicum.mymarket.service.cart.CartSessionService;
import ru.yandex.practicum.mymarket.service.order.manager.OrderManagerService;
import ru.yandex.practicum.mymarket.service.order.provider.OrderProviderService;

import java.util.List;

@Controller
@RequestMapping("/")
@Validated
@RequiredArgsConstructor
public class OrderController {

    private final CartSessionService cartSessionService;
    private final OrderProviderService orderProviderService;
    private final CartService cartService;

    private final OrderManagerService orderManagerService;


    @GetMapping("/orders")
    public String getOrders(
            Model model
    ) {
        List<OrderDto> orders = orderProviderService.getAllOrders();
        model.addAttribute("orders", orders);

        return "orders";
    }

    @GetMapping("/orders/{id}")
    public String getOrderById(
            @PathVariable("id") @Min(1) long id,
            @RequestParam(defaultValue = "false") boolean newOrder,
            Model model
    ) {
        OrderDto order = orderProviderService.getOrderById(id);

        model.addAttribute("order", order);
        model.addAttribute("newOrder", newOrder);

        return "order";
    }

    @PostMapping("/buy")
    public String buy(
            HttpSession session
    ) {
        Cart cart = cartSessionService.getOrCreateCart(session);
        CartPayloadDto cartPayload = cartService.getCartPayload(cart);

        long orderId = orderManagerService.buyAllCartItems(cartPayload);
        cartService.clearCart(cart);

        return String.format("redirect:/orders/%d?newOrder=true", orderId);
    }
}