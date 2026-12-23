package ru.yandex.practicum.mymarket.unit.repository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import ru.yandex.practicum.mymarket.domain.model.item.Item;
import ru.yandex.practicum.mymarket.domain.model.order.Order;
import ru.yandex.practicum.mymarket.domain.model.order.OrderItem;
import ru.yandex.practicum.mymarket.repository.ItemRepository;
import ru.yandex.practicum.mymarket.repository.OrderRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Sql(statements = {
        "DELETE FROM order_items",
        "DELETE FROM orders",
        "DELETE FROM items"
}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;


    private Item persistItem(String title, long price) {
        return itemRepository.saveAndFlush(new Item(null, title, "Desc " + title, "img.png", price));
    }

    private Order persistOrder(long totalSum, Item... items) {
        Order order = new Order();
        order.setTotalSum(totalSum);
        for (Item item : items) {
            order.getItems().add(new OrderItem(order, item, 1));
        }
        return orderRepository.saveAndFlush(order);
    }

    private OrderItem buildOrderItem(Order order, Item item, int count) {
        return new OrderItem(order, item, count);
    }

    private int orderItemsCount(long orderId) {
        return jdbcTemplate.queryForObject(
                "select count(*) from order_items where order_id = ?",
                Integer.class, orderId);
    }


    @Nested
    class Save {

        @Test
        void emptyOrder() {
            Order saved = orderRepository.saveAndFlush(new Order());

            assertThat(saved.getId()).isNotNull();
            assertThat(saved.getTotalSum()).isZero();
            assertThat(saved.getItems()).isEmpty();
        }

        @Test
        void orderWithSingleItem() {
            Item item = persistItem("Item 1", 300L);
            Order order = new Order();
            order.setTotalSum(900L);
            order.getItems().add(buildOrderItem(order, item, 3));

            Order saved = orderRepository.saveAndFlush(order);

            assertThat(saved.getId()).isNotNull();
            assertThat(saved.getTotalSum()).isEqualTo(900L);
            assertThat(saved.getItems()).hasSize(1);
            assertThat(orderItemsCount(saved.getId())).isEqualTo(1);
        }

        @Test
        void orderWithMultipleItems() {
            Item item1 = persistItem("Item 1", 300L);
            Item item2 = persistItem("Item 2", 200L);
            Order order = new Order();
            order.setTotalSum(1300L);
            order.getItems().add(buildOrderItem(order, item1, 3));
            order.getItems().add(buildOrderItem(order, item2, 2));

            Order saved = orderRepository.saveAndFlush(order);

            assertThat(saved.getItems()).hasSize(2);
            assertThat(orderItemsCount(saved.getId())).isEqualTo(2);
        }

        @Test
        void compositeIdPopulatedFromOrderAndItem() {
            Item item = persistItem("Item 1", 300L);
            Order order = new Order();
            order.setTotalSum(900L);
            order.getItems().add(buildOrderItem(order, item, 3));

            Order saved = orderRepository.saveAndFlush(order);
            OrderItem savedItem = saved.getItems().getFirst();

            assertThat(savedItem.getId().orderId()).isEqualTo(saved.getId());
            assertThat(savedItem.getId().itemId()).isEqualTo(item.getId());
        }

        @Test
        void duplicateOrderItemCompositePk_throws() {
            Item item = persistItem("Item 1", 300L);
            Order order = new Order();
            order.setTotalSum(900L);
            order.getItems().add(buildOrderItem(order, item, 1));
            order.getItems().add(buildOrderItem(order, item, 1));

            assertThatThrownBy(() -> orderRepository.saveAndFlush(order))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }
    }


    @Nested
    class FindById {

        @Test
        void notFound_returnsEmpty() {
            assertThat(orderRepository.findById(999L)).isEmpty();
        }

        @Test
        void foundWithItems() {
            Item item = persistItem("Item 1", 300L);
            Order saved = persistOrder(900L, item);
            entityManager.clear();

            Order loaded = orderRepository.findById(saved.getId()).orElseThrow();

            assertThat(loaded.getId()).isEqualTo(saved.getId());
            assertThat(loaded.getTotalSum()).isEqualTo(900L);
            assertThat(loaded.getItems()).hasSize(1);
        }

        @Test
        void itemsLazyLoadedInsideTransaction() {
            Item item = persistItem("Item 1", 300L);
            Order saved = persistOrder(900L, item);
            entityManager.clear();

            Order loaded = orderRepository.findById(saved.getId()).orElseThrow();

            assertThat(loaded.getItems().getFirst().getItem().getTitle()).isEqualTo("Item 1");
            assertThat(loaded.getItems().getFirst().getCount()).isEqualTo(1);
        }

        @Test
        void itemReferencesPreserved() {
            Item item = persistItem("Item 1", 300L);
            Order saved = persistOrder(900L, item);
            entityManager.clear();

            Order loaded = orderRepository.findById(saved.getId()).orElseThrow();
            OrderItem oi = loaded.getItems().getFirst();

            assertThat(oi.getItem().getId()).isEqualTo(item.getId());
            assertThat(oi.getItem().getTitle()).isEqualTo("Item 1");
            assertThat(oi.getItem().getPrice()).isEqualTo(300L);
        }

        @Test
        void countsPreserved() {
            Item item = persistItem("Item 1", 300L);
            Order order = new Order();
            order.setTotalSum(900L);
            order.getItems().add(buildOrderItem(order, item, 3));
            Order saved = orderRepository.saveAndFlush(order);
            entityManager.clear();

            Order loaded = orderRepository.findById(saved.getId()).orElseThrow();

            assertThat(loaded.getItems().getFirst().getCount()).isEqualTo(3);
        }
    }


    @Nested
    class FindAll {

        @Test
        void empty() {
            assertThat(orderRepository.findAll()).isEmpty();
        }

        @Test
        void returnsAllOrders() {
            Item item = persistItem("Item 1", 300L);
            persistOrder(900L, item);
            persistOrder(300L, item);

            List<Order> result = orderRepository.findAll();

            assertThat(result).hasSize(2);
        }
    }


    @Nested
    class Delete {

        @Test
        void deletesOrderAndItsItems() {
            Item item = persistItem("Item 1", 300L);
            Order saved = persistOrder(900L, item);
            Long id = saved.getId();

            orderRepository.deleteById(id);
            orderRepository.flush();

            assertThat(orderRepository.findById(id)).isEmpty();
            assertThat(orderItemsCount(id)).isZero();
        }

        @Test
        void doesNotDeleteItems() {
            Item item = persistItem("Item 1", 300L);
            Order saved = persistOrder(900L, item);

            orderRepository.deleteById(saved.getId());
            orderRepository.flush();
            entityManager.clear();

            assertThat(itemRepository.findById(item.getId())).isPresent();
        }

        @Test
        void deletesOnlyTargetOrder() {
            Item item = persistItem("Item 1", 300L);
            Order order1 = persistOrder(900L, item);
            Order order2 = persistOrder(300L, item);

            orderRepository.deleteById(order1.getId());
            orderRepository.flush();
            entityManager.clear();

            assertThat(orderRepository.findById(order2.getId())).isPresent();
            assertThat(orderRepository.findAll()).hasSize(1);
        }

        @Test
        void nonExistent_noException() {
            orderRepository.deleteById(999L);
            orderRepository.flush();
        }
    }
}