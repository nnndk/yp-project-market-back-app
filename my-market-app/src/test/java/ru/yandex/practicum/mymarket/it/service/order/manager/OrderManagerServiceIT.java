package ru.yandex.practicum.mymarket.it.service.order.manager;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.mymarket.domain.dto.cart.CartResponseDto;
import ru.yandex.practicum.mymarket.domain.dto.item.CartItemDto;
import ru.yandex.practicum.mymarket.domain.model.order.Order;
import ru.yandex.practicum.mymarket.domain.model.order.OrderItem;
import ru.yandex.practicum.mymarket.repository.OrderRepository;
import ru.yandex.practicum.mymarket.service.order.manager.OrderManagerService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@Sql(statements = {
        "DELETE FROM order_items",
        "DELETE FROM orders",
        "DELETE FROM items",
        "INSERT INTO items(id, title, description, img_path, price) VALUES (1, 'Item 1', 'Desc 1', 'item1.png', 300)",
        "INSERT INTO items(id, title, description, img_path, price) VALUES (2, 'Item 2', 'Desc 2', 'item2.png', 200)"
})
public class OrderManagerServiceIT {

    @Autowired
    private OrderManagerService service;

    @Autowired
    private OrderRepository orderRepository;


    private CartItemDto cartItem(long id, String title, long price, int count) {
        return new CartItemDto(id, title, "Desc " + id, "img/item-img/item" + id + ".png", price, count);
    }


    @Nested
    class BuyAllCartItems {

        @Test
        void persistsOrderInDb() {
            CartResponseDto cart = new CartResponseDto(
                    List.of(cartItem(1L, "Item 1", 300L, 3)), 900L);

            long orderId = service.buyAllCartItems(cart);

            assertThat(orderRepository.findById(orderId)).isPresent();
            assertThat(orderRepository.findById(orderId).orElseThrow().getTotalSum()).isEqualTo(900L);
        }

        @Test
        void persistsOrderItemsWithCounts() {
            CartResponseDto cart = new CartResponseDto(
                    List.of(cartItem(1L, "Item 1", 300L, 3)), 900L);

            long orderId = service.buyAllCartItems(cart);
            Order saved = orderRepository.findById(orderId).orElseThrow();

            assertThat(saved.getItems()).hasSize(1);
            assertThat(saved.getItems().getFirst().getCount()).isEqualTo(3);
            assertThat(saved.getItems().getFirst().getItem().getId()).isEqualTo(1L);
        }

        @Test
        void multipleItems_allPersisted() {
            CartResponseDto cart = new CartResponseDto(
                    List.of(
                            cartItem(1L, "Item 1", 300L, 3),
                            cartItem(2L, "Item 2", 200L, 2)
                    ),
                    1300L);

            long orderId = service.buyAllCartItems(cart);
            Order saved = orderRepository.findById(orderId).orElseThrow();

            assertThat(saved.getTotalSum()).isEqualTo(1300L);
            assertThat(saved.getItems()).hasSize(2);
            assertThat(saved.getItems()).extracting(OrderItem::getCount)
                    .containsExactlyInAnyOrder(3, 2);
        }

        @Test
        void returnsIdOfPersistedOrder() {
            CartResponseDto cart = new CartResponseDto(
                    List.of(cartItem(1L, "Item 1", 300L, 3)), 900L);

            long orderId = service.buyAllCartItems(cart);

            assertThat(orderId).isPositive();
        }

        @Test
        void emptyCart_persistsOrderWithoutItems() {
            long orderId = service.buyAllCartItems(CartResponseDto.empty());
            Order saved = orderRepository.findById(orderId).orElseThrow();

            assertThat(saved.getTotalSum()).isZero();
            assertThat(saved.getItems()).isEmpty();
        }
    }
}