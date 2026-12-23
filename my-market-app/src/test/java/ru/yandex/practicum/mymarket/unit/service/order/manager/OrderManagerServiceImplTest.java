package ru.yandex.practicum.mymarket.unit.service.order.manager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.yandex.practicum.mymarket.domain.dto.cart.CartResponseDto;
import ru.yandex.practicum.mymarket.domain.dto.item.CartItemDto;
import ru.yandex.practicum.mymarket.domain.model.order.Order;
import ru.yandex.practicum.mymarket.domain.model.order.OrderItem;
import ru.yandex.practicum.mymarket.repository.OrderRepository;
import ru.yandex.practicum.mymarket.service.order.manager.OrderManagerServiceImpl;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

    private Order capturedSecondSave() {
        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository, times(2)).save(captor.capture());
        return captor.getAllValues().get(1);
    }


    @Nested
    class BuyAllCartItems {

        @Test
        void returnsGeneratedOrderId() {
            CartResponseDto cart = new CartResponseDto(
                    List.of(cartItem(1L, "Item 1", 300L, 3)), 900L);

            long orderId = service.buyAllCartItems(cart);

            assertThat(orderId).isEqualTo(66L);
        }

        @Test
        void savesOrderTwice() {
            CartResponseDto cart = new CartResponseDto(
                    List.of(cartItem(1L, "Item 1", 300L, 3)), 900L);

            service.buyAllCartItems(cart);

            verify(orderRepository, times(2)).save(any(Order.class));
        }

        @Test
        void orderHasCorrectTotalSum() {
            CartResponseDto cart = new CartResponseDto(
                    List.of(cartItem(1L, "Item 1", 300L, 3)), 900L);

            service.buyAllCartItems(cart);

            assertThat(capturedSecondSave().getTotalSum()).isEqualTo(900L);
        }

        @Test
        void orderItemHasCorrectCount() {
            CartResponseDto cart = new CartResponseDto(
                    List.of(cartItem(1L, "Item 1", 300L, 3)), 900L);

            service.buyAllCartItems(cart);

            Order saved = capturedSecondSave();
            assertThat(saved.getItems()).hasSize(1);
            assertThat(saved.getItems().getFirst().getCount()).isEqualTo(3);
        }

        @Test
        void orderItemReferencesItemById() {
            CartResponseDto cart = new CartResponseDto(
                    List.of(cartItem(1L, "Item 1", 300L, 3)), 900L);

            service.buyAllCartItems(cart);

            Order saved = capturedSecondSave();
            assertThat(saved.getItems().getFirst().getItem().getId()).isEqualTo(1L);
        }

        @Test
        void multipleCartItems_allSavedWithCounts() {
            CartResponseDto cart = new CartResponseDto(
                    List.of(
                            cartItem(1L, "Item 1", 300L, 3),
                            cartItem(2L, "Item 2", 200L, 2)
                    ),
                    1300L);

            service.buyAllCartItems(cart);

            Order saved = capturedSecondSave();
            assertThat(saved.getTotalSum()).isEqualTo(1300L);
            assertThat(saved.getItems()).hasSize(2);
            assertThat(saved.getItems()).extracting(OrderItem::getCount)
                    .containsExactlyInAnyOrder(3, 2);
            assertThat(saved.getItems()).extracting(oi -> oi.getItem().getId())
                    .containsExactlyInAnyOrder(1L, 2L);
        }

        @Test
        void emptyCart_savesOrderWithoutItems() {
            CartResponseDto cart = CartResponseDto.empty();

            long orderId = service.buyAllCartItems(cart);

            assertThat(orderId).isEqualTo(66L);
            Order saved = capturedSecondSave();
            assertThat(saved.getItems()).isEmpty();
            assertThat(saved.getTotalSum()).isZero();
        }
    }
}