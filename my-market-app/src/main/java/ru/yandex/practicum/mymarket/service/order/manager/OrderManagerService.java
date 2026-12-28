package ru.yandex.practicum.mymarket.service.order.manager;

import ru.yandex.practicum.mymarket.domain.dto.cart.CartPayloadDto;

public interface OrderManagerService {

    long buyAllCartItems(CartPayloadDto cartDto);
}
