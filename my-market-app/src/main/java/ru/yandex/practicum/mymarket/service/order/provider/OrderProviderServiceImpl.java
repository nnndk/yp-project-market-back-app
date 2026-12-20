package ru.yandex.practicum.mymarket.service.order.provider;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.mymarket.domain.dto.order.OrderDto;
import ru.yandex.practicum.mymarket.domain.exception.NotFoundException;
import ru.yandex.practicum.mymarket.domain.model.order.Order;
import ru.yandex.practicum.mymarket.repository.OrderRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderProviderServiceImpl implements OrderProviderService {

    @Value("${app.img.item.base-path}")
    private final String itemImgBasePath;

    private final OrderRepository orderRepository;


    @Override
    public List<OrderDto> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        return orders.stream().map(x -> OrderDto.fromModel(x, itemImgBasePath)).toList();
    }

    @Override
    public OrderDto getOrderById(long id) {
        Order order = orderRepository.findById(id).orElseThrow(
                () -> new NotFoundException(String.format("Order with id = %d not found", id)));
        return OrderDto.fromModel(order, itemImgBasePath);
    }
}
