package ru.yandex.practicum.mymarket.unit.service.order.provider;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.yandex.practicum.mymarket.domain.dto.item.CartItemDto;
import ru.yandex.practicum.mymarket.domain.dto.order.OrderDto;
import ru.yandex.practicum.mymarket.domain.exception.base.NotFoundException;
import ru.yandex.practicum.mymarket.domain.model.item.Item;
import ru.yandex.practicum.mymarket.domain.model.order.Order;
import ru.yandex.practicum.mymarket.domain.model.order.OrderItem;
import ru.yandex.practicum.mymarket.repository.OrderRepository;
import ru.yandex.practicum.mymarket.service.order.provider.OrderProviderServiceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@SpringBootTest
public class OrderProviderServiceImplTest {

    @MockitoBean
    private OrderRepository orderRepository;

    @Autowired
    private OrderProviderServiceImpl service;

    @Value("${app.storage.local.bucket.item-image}")
    private String basePath;


    private Order buildOrder(long id, long totalSum, List<OrderItem> items) {
        Order order = new Order();
        order.setId(id);
        order.setTotalSum(totalSum);
        order.setItems(items);
        return order;
    }

    private OrderItem buildOrderItem(Order order, Item item, int count) {
        return new OrderItem(order, item, count);
    }


    @Nested
    class GetAllOrders {

        @Test
        void empty_returnsEmpty() {
            when(orderRepository.findAll()).thenReturn(List.of());

            List<OrderDto> result = service.getAllOrders();

            assertThat(result).isEmpty();
        }

        @Test
        void singleOrder_mapsAllFields() {
            Order order = buildOrder(1L, 1300L, new ArrayList<>());
            Item item1 = new Item(1L, "Item 1", "Desc 1", "item1.png", 300L);
            Item item2 = new Item(2L, "Item 2", "Desc 2", "item2.png", 200L);
            order.getItems().add(buildOrderItem(order, item1, 3));
            order.getItems().add(buildOrderItem(order, item2, 2));
            when(orderRepository.findAll()).thenReturn(List.of(order));

            List<OrderDto> result = service.getAllOrders();

            assertThat(result).hasSize(1);
            OrderDto dto = result.getFirst();
            assertThat(dto.id()).isEqualTo(1L);
            assertThat(dto.totalSum()).isEqualTo(1300L);
            assertThat(dto.items()).hasSize(2);
        }

        @Test
        void singleOrder_itemsMappedWithCountAndImgPath() {
            Order order = buildOrder(1L, 1300L, new ArrayList<>());
            Item item = new Item(1L, "Item 1", "Desc 1", "item1.png", 300L);
            order.getItems().add(buildOrderItem(order, item, 3));
            when(orderRepository.findAll()).thenReturn(List.of(order));

            List<OrderDto> result = service.getAllOrders();

            CartItemDto itemDto = result.getFirst().items().getFirst();
            assertThat(itemDto.id()).isEqualTo(1L);
            assertThat(itemDto.title()).isEqualTo("Item 1");
            assertThat(itemDto.description()).isEqualTo("Desc 1");
            assertThat(itemDto.imgPath()).isEqualTo(basePath + "/"  +"item1.png");
            assertThat(itemDto.price()).isEqualTo(300L);
            assertThat(itemDto.count()).isEqualTo(3);
        }

        @Test
        void multipleOrders_mapsAll() {
            Order order1 = buildOrder(1L, 1300L, new ArrayList<>());
            Order order2 = buildOrder(2L, 600L, new ArrayList<>());
            when(orderRepository.findAll()).thenReturn(List.of(order1, order2));

            List<OrderDto> result = service.getAllOrders();

            assertThat(result).hasSize(2);
            assertThat(result).extracting(OrderDto::id)
                    .containsExactlyInAnyOrder(1L, 2L);
        }

        @Test
        void orderWithoutItems_returnsEmptyItems() {
            Order order = buildOrder(1L, 0L, new ArrayList<>());
            when(orderRepository.findAll()).thenReturn(List.of(order));

            List<OrderDto> result = service.getAllOrders();

            assertThat(result.getFirst().items()).isEmpty();
            assertThat(result.getFirst().totalSum()).isZero();
        }
    }


    @Nested
    class GetOrderById {

        @Test
        void found_returnsDtoWithItems() {
            Order order = buildOrder(66L, 1300L, new ArrayList<>());
            Item item = new Item(1L, "Item 1", "Desc 1", "item1.png", 300L);
            order.getItems().add(buildOrderItem(order, item, 3));
            when(orderRepository.findById(66L)).thenReturn(Optional.of(order));

            OrderDto result = service.getOrderById(66L);

            assertThat(result.id()).isEqualTo(66L);
            assertThat(result.totalSum()).isEqualTo(1300L);
            assertThat(result.items()).hasSize(1);
            assertThat(result.items().getFirst().count()).isEqualTo(3);
            assertThat(result.items().getFirst().imgPath()).isEqualTo(basePath + "/" + "item1.png");
        }

        @Test
        void notFound_throws() {
            when(orderRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.getOrderById(99L))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("99");
        }
    }
}