package ru.yandex.practicum.mymarket.unit.service.order.manager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.yandex.practicum.mymarket.domain.dto.cart.CartPayloadDto;
import ru.yandex.practicum.mymarket.domain.dto.item.CartItemDto;
import ru.yandex.practicum.mymarket.domain.model.order.Order;
import ru.yandex.practicum.mymarket.domain.model.order.OrderItem;
import ru.yandex.practicum.mymarket.repository.OrderRepository;
import ru.yandex.practicum.mymarket.service.order.manager.OrderManagerServiceImpl;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
public class OrderManagerServiceImplTest {

    @MockitoBean
    private OrderRepository orderRepository;

    @Autowired
    private OrderManagerServiceImpl service;


    @BeforeEach
    void setUp() {
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            if (order.getId() == null) {
                order.setId(66L);
            }
            return order;
        });
    }

    private CartItemDto cartItem(long id, String title, long price, int count) {
        return new CartItemDto(id, title, "Desc " + id, "img/item-img/item" + id + ".png", price, count);
    }

    private Order capturedSave() {
        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository, times(1)).save(captor.capture());
        return captor.getValue();
    }


    @Nested
    class BuyAllCartItems {

        @Test
        void returnsGeneratedOrderId() {
            CartPayloadDto cart = new CartPayloadDto(
                    List.of(cartItem(1L, "Item 1", 300L, 3)), 900L);

            long orderId = service.buyAllCartItems(cart);

            assertThat(orderId).isEqualTo(66L);
        }

        @Test
        void savesOrderOnce() {
            CartPayloadDto cart = new CartPayloadDto(
                    List.of(cartItem(1L, "Item 1", 300L, 3)), 900L);

            service.buyAllCartItems(cart);

            verify(orderRepository, times(1)).save(any(Order.class));
        }

        @Test
        void orderHasCorrectTotalSum() {
            CartPayloadDto cart = new CartPayloadDto(
                    List.of(cartItem(1L, "Item 1", 300L, 3)), 900L);

            service.buyAllCartItems(cart);

            assertThat(capturedSave().getTotalSum()).isEqualTo(900L);
        }

        @Test
        void orderItemHasCorrectCount() {
            CartPayloadDto cart = new CartPayloadDto(
                    List.of(cartItem(1L, "Item 1", 300L, 3)), 900L);

            service.buyAllCartItems(cart);

            Order saved = capturedSave();
            assertThat(saved.getItems()).hasSize(1);
            assertThat(saved.getItems().getFirst().getCount()).isEqualTo(3);
        }

        @Test
        void orderItemReferencesItemById() {
            CartPayloadDto cart = new CartPayloadDto(
                    List.of(cartItem(1L, "Item 1", 300L, 3)), 900L);

            service.buyAllCartItems(cart);

            Order saved = capturedSave();
            assertThat(saved.getItems().getFirst().getItem().getId()).isEqualTo(1L);
        }

        @Test
        void multipleCartItems_allSavedWithCounts() {
            CartPayloadDto cart = new CartPayloadDto(
                    List.of(
                            cartItem(1L, "Item 1", 300L, 3),
                            cartItem(2L, "Item 2", 200L, 2)
                    ),
                    1300L);

            service.buyAllCartItems(cart);

            Order saved = capturedSave();
            assertThat(saved.getTotalSum()).isEqualTo(1300L);
            assertThat(saved.getItems()).hasSize(2);
            assertThat(saved.getItems()).extracting(OrderItem::getCount)
                    .containsExactlyInAnyOrder(3, 2);
            assertThat(saved.getItems()).extracting(oi -> oi.getItem().getId())
                    .containsExactlyInAnyOrder(1L, 2L);
        }

        @Test
        void emptyCart_savesOrderWithoutItems() {
            CartPayloadDto cart = CartPayloadDto.empty();

            long orderId = service.buyAllCartItems(cart);

            assertThat(orderId).isEqualTo(66L);
            Order saved = capturedSave();
            assertThat(saved.getItems()).isEmpty();
            assertThat(saved.getTotalSum()).isZero();
        }

        @Test
        void itemsAreAttachedBeforeSave() {
            CartPayloadDto cart = new CartPayloadDto(
                    List.of(cartItem(1L, "Item 1", 300L, 3)), 900L);

            service.buyAllCartItems(cart);

            Order saved = capturedSave();
            assertThat(saved.getItems()).isNotEmpty();
            assertThat(saved.getItems())
                    .allMatch(oi -> oi.getOrder() == saved);
        }
    }
}