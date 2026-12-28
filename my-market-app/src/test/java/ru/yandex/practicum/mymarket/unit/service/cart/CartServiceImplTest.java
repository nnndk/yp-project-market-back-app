package ru.yandex.practicum.mymarket.unit.service.cart;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.yandex.practicum.mymarket.domain.dto.cart.CartPayloadDto;
import ru.yandex.practicum.mymarket.domain.dto.item.CartItemDto;
import ru.yandex.practicum.mymarket.domain.dto.item.ItemDto;
import ru.yandex.practicum.mymarket.domain.exception.base.NotFoundException;
import ru.yandex.practicum.mymarket.domain.model.cart.Cart;
import ru.yandex.practicum.mymarket.domain.model.cart.CartItem;
import ru.yandex.practicum.mymarket.domain.model.common.CartItemActionType;
import ru.yandex.practicum.mymarket.domain.model.item.Item;
import ru.yandex.practicum.mymarket.repository.CartRepository;
import ru.yandex.practicum.mymarket.service.cart.CartServiceImpl;
import ru.yandex.practicum.mymarket.service.item.image.ItemImageStorageService;
import ru.yandex.practicum.mymarket.service.item.provider.ItemProviderService;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
public class CartServiceImplTest {

    @MockitoBean
    private ItemProviderService itemProviderService;

    @MockitoBean
    private ItemImageStorageService itemImageStorageService;

    @MockitoBean
    private CartRepository cartRepository;

    @Autowired
    private CartServiceImpl service;


    private Item item(long id) {
        return new Item(id, "title" + id, "desc" + id, "image" + id + ".png", 300L);
    }

    private Cart cartWith(long itemId, int count) {
        Cart cart = new Cart();
        cart.setId(1L);
        CartItem ci = new CartItem(cart, item(itemId), count);
        cart.getItems().add(ci);
        return cart;
    }


    @Nested
    class GetCartById {

        @Test
        void found_returnsCart() {
            Cart cart = new Cart();
            cart.setId(1L);
            when(cartRepository.findById(1L)).thenReturn(Optional.of(cart));

            Cart result = service.getCartById(1L);

            assertThat(result).isSameAs(cart);
        }

        @Test
        void notFound_throws() {
            when(cartRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.getCartById(99L))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("99");
        }
    }


    @Nested
    class GetCartPayload {

        @Test
        void emptyItems_returnsEmpty() {
            Cart cart = new Cart();

            CartPayloadDto result = service.getCartPayload(cart);

            assertThat(result.items()).isEmpty();
            assertThat(result.total()).isZero();
        }

        @Test
        void nonEmptyCart_mapsItemsWithBasePath() {
            Cart cart = cartWith(66L, 3);
            when(itemImageStorageService.getItemImageBucketPath()).thenReturn("item-img/");

            CartPayloadDto result = service.getCartPayload(cart);

            assertThat(result.items()).hasSize(1);
            CartItemDto dto = result.items().getFirst();
            assertThat(dto.id()).isEqualTo(66L);
            assertThat(dto.title()).isEqualTo("title66");
            assertThat(dto.description()).isEqualTo("desc66");
            assertThat(dto.imgPath()).isEqualTo("item-img/image66.png");
            assertThat(dto.price()).isEqualTo(300L);
            assertThat(dto.count()).isEqualTo(3);
        }

        @Test
        void total_computedAsSumPriceTimesCount() {
            Cart cart = new Cart();
            cart.getItems().add(new CartItem(cart, item(66L), 3));
            cart.getItems().add(new CartItem(cart, item(67L), 2));
            when(itemImageStorageService.getItemImageBucketPath()).thenReturn("item-img/");

            CartPayloadDto result = service.getCartPayload(cart);

            assertThat(result.items()).hasSize(2);
            assertThat(result.total()).isEqualTo(300L * 3 + 300L * 2);
        }
    }


    @Nested
    class CreateCart {

        @Test
        void savesNewCart() {
            when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> {
                Cart c = inv.getArgument(0);
                c.setId(1L);
                return c;
            });

            Cart result = service.createCart();

            assertThat(result.getId()).isEqualTo(1L);
            verify(cartRepository).save(any(Cart.class));
        }
    }


    @Nested
    class UpdateItemCount {

        @Test
        void plusOnExistingItem_increments() {
            Cart cart = cartWith(66L, 3);

            service.updateItemCount(cart, 66L, CartItemActionType.PLUS);

            assertThat(cart.getItems()).hasSize(1);
            assertThat(cart.getItems().getFirst().getCount()).isEqualTo(4);
            verify(cartRepository).save(cart);
        }

        @Test
        void minusFromMultiple_decrements() {
            Cart cart = cartWith(66L, 3);

            service.updateItemCount(cart, 66L, CartItemActionType.MINUS);

            assertThat(cart.getItems().getFirst().getCount()).isEqualTo(2);
        }

        @Test
        void minusFromOne_removesItem() {
            Cart cart = cartWith(66L, 1);

            service.updateItemCount(cart, 66L, CartItemActionType.MINUS);

            assertThat(cart.getItems()).isEmpty();
            verify(cartRepository).save(cart);
        }

        @Test
        void delete_removesItem() {
            Cart cart = cartWith(66L, 5);

            service.updateItemCount(cart, 66L, CartItemActionType.DELETE);

            assertThat(cart.getItems()).isEmpty();
        }

        @Test
        void plusOnMissingItem_addsWithOne() {
            Cart cart = new Cart();
            ItemDto itemDto = new ItemDto(66L, "title66", "desc66", "image66.png", 300L);
            when(itemProviderService.findItemById(66L)).thenReturn(itemDto);

            service.updateItemCount(cart, 66L, CartItemActionType.PLUS);

            assertThat(cart.getItems()).hasSize(1);
            CartItem ci = cart.getItems().getFirst();
            assertThat(ci.getItem().getId()).isEqualTo(66L);
            assertThat(ci.getCount()).isEqualTo(1);
            verify(cartRepository).save(cart);
        }

        @Test
        void minusOnMissingItem_noItemAdded() {
            Cart cart = new Cart();
            ItemDto itemDto = new ItemDto(66L, "title66", "desc66", "image66.png", 300L);
            when(itemProviderService.findItemById(66L)).thenReturn(itemDto);

            service.updateItemCount(cart, 66L, CartItemActionType.MINUS);

            assertThat(cart.getItems()).isEmpty();
        }

        @Test
        void deleteOnMissingItem_noItemAdded() {
            Cart cart = new Cart();
            ItemDto itemDto = new ItemDto(66L, "title66", "desc66", "image66.png", 300L);
            when(itemProviderService.findItemById(66L)).thenReturn(itemDto);

            service.updateItemCount(cart, 66L, CartItemActionType.DELETE);

            assertThat(cart.getItems()).isEmpty();
        }

        @Test
        void otherEntriesUntouched() {
            Cart cart = new Cart();
            cart.getItems().add(new CartItem(cart, item(66L), 3));
            cart.getItems().add(new CartItem(cart, item(67L), 5));

            service.updateItemCount(cart, 66L, CartItemActionType.MINUS);

            assertThat(cart.getItems()).hasSize(2);
            assertThat(cart.getItems())
                    .extracting(CartItem::getCount)
                    .containsExactlyInAnyOrder(2, 5);
        }
    }


    @Nested
    class ClearCart {

        @Test
        void clearsAllItems() {
            Cart cart = cartWith(66L, 3);
            cart.getItems().add(new CartItem(cart, item(67L), 2));

            service.clearCart(cart);

            assertThat(cart.getItems()).isEmpty();
            verify(cartRepository).save(cart);
        }
    }
}