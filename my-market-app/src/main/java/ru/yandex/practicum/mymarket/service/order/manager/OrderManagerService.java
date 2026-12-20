package ru.yandex.practicum.mymarket.service.order.manager;

import ru.yandex.practicum.mymarket.domain.dto.cart.CartResponseDto;
import ru.yandex.practicum.mymarket.domain.model.cart.Cart;

public interface OrderManagerService {

    long buyAllCartItems(CartResponseDto cartDto);
}
