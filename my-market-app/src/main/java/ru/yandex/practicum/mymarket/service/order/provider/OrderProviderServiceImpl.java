package ru.yandex.practicum.mymarket.service.order.provider;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.mymarket.domain.dto.order.OrderDto;
import ru.yandex.practicum.mymarket.domain.exception.base.NotFoundException;
import ru.yandex.practicum.mymarket.domain.model.order.Order;
import ru.yandex.practicum.mymarket.repository.OrderRepository;
import ru.yandex.practicum.mymarket.service.item.image.ItemImageStorageService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderProviderServiceImpl implements OrderProviderService {

    private final ItemImageStorageService itemImageStorageService;
    private final OrderRepository orderRepository;


    @Override
    public List<OrderDto> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        return orders.stream().map(x -> OrderDto.fromModel(x, itemImageStorageService.getItemImageBucketPath())).toList();
    }

    @Override
    public OrderDto getOrderById(long id) {
        Order order = orderRepository.findById(id).orElseThrow(
                () -> new NotFoundException(String.format("Order with id = %d not found", id)));
        return OrderDto.fromModel(order, itemImageStorageService.getItemImageBucketPath());
    }
}
