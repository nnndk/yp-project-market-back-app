package ru.yandex.practicum.mymarket.service.cart;

import jakarta.servlet.http.HttpSession;
import ru.yandex.practicum.mymarket.domain.dto.cart.CartResponseDto;
import ru.yandex.practicum.mymarket.domain.model.cart.Cart;
import ru.yandex.practicum.mymarket.domain.model.common.CartItemActionType;

public interface CartService {

    Cart getCart(HttpSession session);

    CartResponseDto getAllCartItems(Cart cart);

    void updateItemCount(Cart cart, long id, CartItemActionType actionType);
}
