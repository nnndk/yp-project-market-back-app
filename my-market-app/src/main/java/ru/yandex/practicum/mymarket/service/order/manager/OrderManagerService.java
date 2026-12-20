package ru.yandex.practicum.mymarket.service.order.manager;

import ru.yandex.practicum.mymarket.domain.dto.cart.CartResponseDto;

public interface OrderManagerService {

    long buyAllCartItems(CartResponseDto cartDto);
}
