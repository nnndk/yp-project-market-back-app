package ru.yandex.practicum.mymarket.service.cart;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.mymarket.domain.dto.cart.CartPayloadDto;
import ru.yandex.practicum.mymarket.domain.model.cart.Cart;
import ru.yandex.practicum.mymarket.service.common.SessionManagerService;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartSessionService {

    private final SessionManagerService sessionManagerService;
    private final CartService cartService;


    public Cart getOrCreateCart(HttpSession session) {
        return findCart(session).orElseGet(() -> {
            Cart cart = cartService.createCart();
            sessionManagerService.setCartId(session, cart.getId());
            return cart;
        });
    }

    public CartPayloadDto getCartPayload(HttpSession session) {
        return findCart(session)
                .map(cartService::getCartPayload)
                .orElseGet(CartPayloadDto::empty);
    }

    private Optional<Cart> findCart(HttpSession session) {
        return sessionManagerService.getCartId(session)
                .map(cartService::getCartById);
    }
}