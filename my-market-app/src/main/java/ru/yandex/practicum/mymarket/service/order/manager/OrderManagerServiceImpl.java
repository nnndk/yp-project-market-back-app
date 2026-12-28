package ru.yandex.practicum.mymarket.service.order.manager;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.mymarket.domain.dto.cart.CartPayloadDto;
import ru.yandex.practicum.mymarket.domain.dto.item.CartItemDto;
import ru.yandex.practicum.mymarket.domain.model.order.Order;
import ru.yandex.practicum.mymarket.domain.model.order.OrderItem;
import ru.yandex.practicum.mymarket.repository.OrderRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderManagerServiceImpl implements OrderManagerService {

    private final OrderRepository orderRepository;


    @Override
    public long buyAllCartItems(CartPayloadDto cartDto) {
        Order order = initOrder(cartDto.total());
        List<OrderItem> items = getOrderItems(order, cartDto.items());
        populateOrderWithCartItems(order, items);

        return order.getId();
    }

    private Order initOrder(long totalOrderSum) {
        Order order = new Order();
        order.setTotalSum(totalOrderSum);
        order = orderRepository.save(order);

        return order;
    }

    private List<OrderItem> getOrderItems(Order order, List<CartItemDto> cartItems) {
        List<OrderItem> items = new ArrayList<>();

        for (CartItemDto item : cartItems) {
            OrderItem orderItem = new OrderItem(
                    order,
                    CartItemDto.toModel(item),
                    item.count()
            );
            items.add(orderItem);
        }

        return items;
    }

    private void populateOrderWithCartItems(Order order, List<OrderItem> items) {
        order.getItems().addAll(items);
        orderRepository.save(order);
    }
}