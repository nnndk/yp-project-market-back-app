package ru.yandex.practicum.mymarket.unit.repository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import ru.yandex.practicum.mymarket.domain.model.cart.Cart;
import ru.yandex.practicum.mymarket.domain.model.cart.CartItem;
import ru.yandex.practicum.mymarket.domain.model.item.Item;
import ru.yandex.practicum.mymarket.repository.CartRepository;
import ru.yandex.practicum.mymarket.repository.ItemRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Sql(statements = {
        "DELETE FROM cart_items",
        "DELETE FROM order_items",
        "DELETE FROM carts",
        "DELETE FROM orders",
        "DELETE FROM items"
}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class CartRepositoryTest {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;


    private Item persistItem(String title, long price) {
        return itemRepository.saveAndFlush(new Item(null, title, "Desc " + title, "img.png", price));
    }

    private Cart persistCart(Item... items) {
        Cart cart = new Cart();
        for (Item item : items) {
            CartItem ci = new CartItem(cart, item, 1);
            cart.getItems().add(ci);
        }
        return cartRepository.saveAndFlush(cart);
    }

    private CartItem buildCartItem(Cart cart, Item item, int count) {
        return new CartItem(cart, item, count);
    }

    private int cartItemsCount(long cartId) {
        return jdbcTemplate.queryForObject(
                "select count(*) from cart_items where cart_id = ?",
                Integer.class, cartId);
    }


    @Nested
    class Save {

        @Test
        void emptyCart() {
            Cart saved = cartRepository.saveAndFlush(new Cart());

            assertThat(saved.getId()).isNotNull();
            assertThat(saved.getItems()).isEmpty();
        }

        @Test
        void cartWithSingleItem() {
            Item item = persistItem("Item 1", 300L);
            Cart cart = new Cart();
            cart.getItems().add(buildCartItem(cart, item, 3));

            Cart saved = cartRepository.saveAndFlush(cart);

            assertThat(saved.getId()).isNotNull();
            assertThat(saved.getItems()).hasSize(1);
            assertThat(cartItemsCount(saved.getId())).isEqualTo(1);
        }

        @Test
        void cartWithMultipleItems() {
            Item item1 = persistItem("Item 1", 300L);
            Item item2 = persistItem("Item 2", 200L);
            Cart cart = new Cart();
            cart.getItems().add(buildCartItem(cart, item1, 2));
            cart.getItems().add(buildCartItem(cart, item2, 5));

            Cart saved = cartRepository.saveAndFlush(cart);

            assertThat(saved.getItems()).hasSize(2);
            assertThat(cartItemsCount(saved.getId())).isEqualTo(2);
        }

        @Test
        void compositeIdPopulatedFromCartAndItem() {
            Item item = persistItem("Item 1", 300L);
            Cart cart = new Cart();
            cart.getItems().add(buildCartItem(cart, item, 3));

            Cart saved = cartRepository.saveAndFlush(cart);
            CartItem savedItem = saved.getItems().getFirst();

            assertThat(savedItem.getId().cartId()).isEqualTo(saved.getId());
            assertThat(savedItem.getId().itemId()).isEqualTo(item.getId());
        }

        @Test
        void duplicateCartItemCompositePk_throws() {
            Item item = persistItem("Item 1", 300L);
            Cart cart = new Cart();
            cart.getItems().add(buildCartItem(cart, item, 1));
            cart.getItems().add(buildCartItem(cart, item, 1));

            assertThatThrownBy(() -> cartRepository.saveAndFlush(cart))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }
    }


    @Nested
    class FindById {

        @Test
        void notFound_returnsEmpty() {
            assertThat(cartRepository.findById(999L)).isEmpty();
        }

        @Test
        void foundWithItems() {
            Item item = persistItem("Item 1", 300L);
            Cart saved = persistCart(item);
            entityManager.clear();

            Cart loaded = cartRepository.findById(saved.getId()).orElseThrow();

            assertThat(loaded.getId()).isEqualTo(saved.getId());
            assertThat(loaded.getItems()).hasSize(1);
        }

        @Test
        void itemsLazyLoadedInsideTransaction() {
            Item item = persistItem("Item 1", 300L);
            Cart saved = persistCart(item);
            entityManager.clear();

            Cart loaded = cartRepository.findById(saved.getId()).orElseThrow();

            assertThat(loaded.getItems().getFirst().getItem().getTitle()).isEqualTo("Item 1");
            assertThat(loaded.getItems().getFirst().getCount()).isEqualTo(1);
        }

        @Test
        void itemReferencesPreserved() {
            Item item = persistItem("Item 1", 300L);
            Cart saved = persistCart(item);
            entityManager.clear();

            Cart loaded = cartRepository.findById(saved.getId()).orElseThrow();
            CartItem ci = loaded.getItems().getFirst();

            assertThat(ci.getItem().getId()).isEqualTo(item.getId());
            assertThat(ci.getItem().getTitle()).isEqualTo("Item 1");
            assertThat(ci.getItem().getPrice()).isEqualTo(300L);
        }

        @Test
        void countsPreserved() {
            Item item = persistItem("Item 1", 300L);
            Cart cart = new Cart();
            cart.getItems().add(buildCartItem(cart, item, 3));
            Cart saved = cartRepository.saveAndFlush(cart);
            entityManager.clear();

            Cart loaded = cartRepository.findById(saved.getId()).orElseThrow();

            assertThat(loaded.getItems().getFirst().getCount()).isEqualTo(3);
        }
    }


    @Nested
    class FindAll {

        @Test
        void empty() {
            assertThat(cartRepository.findAll()).isEmpty();
        }

        @Test
        void returnsAllCarts() {
            Item item = persistItem("Item 1", 300L);
            persistCart(item);
            persistCart(item);

            List<Cart> result = cartRepository.findAll();

            assertThat(result).hasSize(2);
        }
    }


    @Nested
    class Delete {

        @Test
        void deletesCartAndItsItems() {
            Item item = persistItem("Item 1", 300L);
            Cart saved = persistCart(item);
            Long id = saved.getId();

            cartRepository.deleteById(id);
            cartRepository.flush();

            assertThat(cartRepository.findById(id)).isEmpty();
            assertThat(cartItemsCount(id)).isZero();
        }

        @Test
        void doesNotDeleteItems() {
            Item item = persistItem("Item 1", 300L);
            Cart saved = persistCart(item);

            cartRepository.deleteById(saved.getId());
            cartRepository.flush();
            entityManager.clear();

            assertThat(itemRepository.findById(item.getId())).isPresent();
        }

        @Test
        void deletesOnlyTargetCart() {
            Item item = persistItem("Item 1", 300L);
            Cart cart1 = persistCart(item);
            Cart cart2 = persistCart(item);

            cartRepository.deleteById(cart1.getId());
            cartRepository.flush();
            entityManager.clear();

            assertThat(cartRepository.findById(cart2.getId())).isPresent();
            assertThat(cartRepository.findAll()).hasSize(1);
        }

        @Test
        void nonExistent_noException() {
            cartRepository.deleteById(999L);
            cartRepository.flush();
        }
    }
}
