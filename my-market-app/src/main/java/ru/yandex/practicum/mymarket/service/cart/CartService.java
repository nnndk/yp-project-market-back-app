package ru.yandex.practicum.mymarket.service.cart;

import ru.yandex.practicum.mymarket.domain.dto.cart.CartPayloadDto;
import ru.yandex.practicum.mymarket.domain.model.cart.Cart;
import ru.yandex.practicum.mymarket.domain.model.common.CartItemActionType;

public interface CartService {

    Cart getCartById(long id);

    CartPayloadDto getCartPayload(Cart cart);

    Cart createCart();

    void updateItemCount(Cart cart, long itemId, CartItemActionType actionType);

    void clearCart(Cart cart);
}
