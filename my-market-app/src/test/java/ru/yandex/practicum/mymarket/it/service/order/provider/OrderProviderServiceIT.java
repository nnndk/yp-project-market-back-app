package ru.yandex.practicum.mymarket.it.service.order.provider;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.mymarket.domain.dto.item.CartItemDto;
import ru.yandex.practicum.mymarket.domain.dto.item.ItemDto;
import ru.yandex.practicum.mymarket.domain.dto.order.OrderDto;
import ru.yandex.practicum.mymarket.domain.exception.base.NotFoundException;
import ru.yandex.practicum.mymarket.service.order.provider.OrderProviderService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
@Sql(statements = {
        "DELETE FROM order_items",
        "DELETE FROM orders",
        "DELETE FROM items",
        "INSERT INTO items(id, title, description, img_path, price) VALUES (1, 'Item 1', 'Desc 1', 'item1.png', 300)",
        "INSERT INTO items(id, title, description, img_path, price) VALUES (2, 'Item 2', 'Desc 2', 'item2.png', 200)",
        "INSERT INTO orders(id, total_sum) VALUES (1, 1300)",
        "INSERT INTO orders(id, total_sum) VALUES (2, 600)",
        "INSERT INTO order_items(order_id, item_id, count) VALUES (1, 1, 3)",
        "INSERT INTO order_items(order_id, item_id, count) VALUES (1, 2, 2)",
        "INSERT INTO order_items(order_id, item_id, count) VALUES (2, 1, 2)"
})
public class OrderProviderServiceIT {

    @Autowired
    private OrderProviderService service;

    @Value("${app.storage.local.bucket.item-image}")
    private String basePath;


    @Nested
    class GetAllOrders {

        @Test
        void returnsAllOrders() {
            List<OrderDto> result = service.getAllOrders();

            assertThat(result).hasSize(2);
            assertThat(result).extracting(OrderDto::id)
                    .containsExactlyInAnyOrder(1L, 2L);
        }

        @Test
        void orderWithTwoItems_loadedWithCounts() {
            List<OrderDto> result = service.getAllOrders();

            OrderDto order1 = result.stream().filter(o -> o.id() == 1L).findFirst().orElseThrow();
            assertThat(order1.totalSum()).isEqualTo(1300L);
            assertThat(order1.items()).hasSize(2);
            assertThat(order1.items()).extracting(CartItemDto::count)
                    .containsExactlyInAnyOrder(3, 2);
        }

        @Test
        void orderWithOneItem_loaded() {
            List<OrderDto> result = service.getAllOrders();

            OrderDto order2 = result.stream().filter(o -> o.id() == 2L).findFirst().orElseThrow();
            assertThat(order2.totalSum()).isEqualTo(600L);
            assertThat(order2.items()).hasSize(1);
            assertThat(order2.items().getFirst().count()).isEqualTo(2);
        }

        @Test
        void itemsImgPathPrefixedWithBasePath() {
            List<OrderDto> result = service.getAllOrders();

            assertThat(result)
                    .flatExtracting(OrderDto::items)
                    .allMatch(item -> item.imgPath().startsWith(basePath));
        }
    }


    @Nested
    class GetOrderById {

        @Test
        void found_returnsOrderWithItems() {
            OrderDto result = service.getOrderById(1L);

            assertThat(result.id()).isEqualTo(1L);
            assertThat(result.totalSum()).isEqualTo(1300L);
            assertThat(result.items()).hasSize(2);
        }

        @Test
        void found_itemFieldsMapped() {
            OrderDto result = service.getOrderById(1L);

            CartItemDto itemDto = result.items().stream()
                    .filter(i -> i.id() == 1L)
                    .findFirst()
                    .orElseThrow();
            assertThat(itemDto.title()).isEqualTo("Item 1");
            assertThat(itemDto.description()).isEqualTo("Desc 1");
            assertThat(itemDto.imgPath()).isEqualTo(basePath + "/" + "item1.png");
            assertThat(itemDto.price()).isEqualTo(300L);
            assertThat(itemDto.count()).isEqualTo(3);
        }

        @Test
        void notFound_throws() {
            assertThatThrownBy(() -> service.getOrderById(99L))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("99");
        }
    }
}