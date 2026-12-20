package ru.yandex.practicum.mymarket.service.order.provider;

import ru.yandex.practicum.mymarket.domain.dto.order.OrderDto;

import java.util.List;

public interface OrderProviderService {

    List<OrderDto> getAllOrders();

    OrderDto getOrderById(long id);
}
