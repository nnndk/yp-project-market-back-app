package ru.yandex.practicum.mymarket.unit.service.cart;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.yandex.practicum.mymarket.domain.dto.cart.CartResponseDto;
import ru.yandex.practicum.mymarket.domain.dto.item.CartItemDto;
import ru.yandex.practicum.mymarket.domain.dto.item.ItemDto;
import ru.yandex.practicum.mymarket.domain.model.cart.Cart;
import ru.yandex.practicum.mymarket.domain.model.common.CartItemActionType;
import ru.yandex.practicum.mymarket.domain.model.common.SessionBucket;
import ru.yandex.practicum.mymarket.service.cart.CartServiceImpl;
import ru.yandex.practicum.mymarket.service.item.provider.ItemProviderService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@SpringBootTest
public class CartServiceImplTest {

    @MockitoBean
    private ItemProviderService itemProviderService;

    @Autowired
    private CartServiceImpl service;

    @Value("${app.img.item.base-path}")
    private String basePath;


    @Nested
    class GetCart {

        @Test
        void noCartInSession_createsEmptyAndStores() {
            MockHttpSession session = new MockHttpSession();

            Cart result = service.getCart(session);

            assertThat(result).isNotNull();
            assertThat(result.items()).isEmpty();
            assertThat(session.getAttribute(SessionBucket.CART.getName())).isSameAs(result);
        }

        @Test
        void existingCart_returnsSameInstance() {
            MockHttpSession session = new MockHttpSession();
            Cart existing = new Cart(new HashMap<>(Map.of(66L, 3)));
            session.setAttribute(SessionBucket.CART.getName(), existing);

            Cart result = service.getCart(session);

            assertThat(result).isSameAs(existing);
            assertThat(result.items()).containsEntry(66L, 3);
        }

        @Test
        void repeatedCalls_returnSameCart() {
            MockHttpSession session = new MockHttpSession();

            Cart first = service.getCart(session);
            Cart second = service.getCart(session);

            assertThat(second).isSameAs(first);
        }
    }


    @Nested
    class GetAllCartItems {

        @Test
        void nullCart_returnsEmpty() {
            CartResponseDto result = service.getAllCartItems(null);

            assertThat(result).isEqualTo(CartResponseDto.empty());
            verifyNoInteractions(itemProviderService);
        }

        @Test
        void nullItems_returnsEmpty() {
            Cart cart = new Cart(null);

            CartResponseDto result = service.getAllCartItems(cart);

            assertThat(result).isEqualTo(CartResponseDto.empty());
            verifyNoInteractions(itemProviderService);
        }

        @Test
        void emptyItems_returnsEmpty() {
            Cart cart = new Cart(new HashMap<>());

            CartResponseDto result = service.getAllCartItems(cart);

            assertThat(result).isEqualTo(CartResponseDto.empty());
            verifyNoInteractions(itemProviderService);
        }

        @Test
        void nonEmptyCart_delegatesAndMaps() {
            Map<Long, Integer> items = new HashMap<>();
            items.put(66L, 3);
            Cart cart = new Cart(items);

            ItemDto item = new ItemDto(66L, "title1", "text1", basePath + "image.png", 342L, 3);
            when(itemProviderService.findItemsByIds(items)).thenReturn(List.of(item));

            CartResponseDto result = service.getAllCartItems(cart);

            verify(itemProviderService).findItemsByIds(items);
            assertThat(result.items()).hasSize(1);
            CartItemDto dto = result.items().getFirst();
            assertThat(dto.id()).isEqualTo(66L);
            assertThat(dto.title()).isEqualTo("title1");
            assertThat(dto.description()).isEqualTo("text1");
            assertThat(dto.imgPath()).isEqualTo(basePath + "image.png");
            assertThat(dto.price()).isEqualTo(342L);
            assertThat(dto.count()).isEqualTo(3);
        }

        @Test
        void totalComputedAsSumPriceTimesCount() {
            Map<Long, Integer> items = new HashMap<>();
            items.put(66L, 3);
            items.put(67L, 2);
            Cart cart = new Cart(items);

            ItemDto item1 = new ItemDto(66L, "title1", "text1", "a.png", 300L, 3);
            ItemDto item2 = new ItemDto(67L, "title2", "text2", "b.png", 200L, 2);
            when(itemProviderService.findItemsByIds(items)).thenReturn(List.of(item1, item2));

            CartResponseDto result = service.getAllCartItems(cart);

            assertThat(result.items()).hasSize(2);
            assertThat(result.total()).isEqualTo(300L * 3 + 200L * 2);
        }

        @Test
        void emptyResultFromProvider_returnsEmptyWithZeroTotal() {
            Map<Long, Integer> items = new HashMap<>();
            items.put(99L, 5);
            Cart cart = new Cart(items);

            when(itemProviderService.findItemsByIds(items)).thenReturn(List.of());

            CartResponseDto result = service.getAllCartItems(cart);

            assertThat(result.items()).isEmpty();
            assertThat(result.total()).isZero();
        }
    }


    @Nested
    class UpdateItemCount {

        @Test
        void nullCart_noOp() {
            service.updateItemCount(null, 66L, CartItemActionType.PLUS);
        }

        @Test
        void nullItems_noOp() {
            Cart cart = new Cart(null);

            service.updateItemCount(cart, 66L, CartItemActionType.PLUS);

            assertThat(cart.items()).isNull();
        }

        @Test
        void plusOnMissingItem_addsWithOne() {
            Cart cart = new Cart(new HashMap<>());

            service.updateItemCount(cart, 66L, CartItemActionType.PLUS);

            assertThat(cart.items()).containsEntry(66L, 1);
        }

        @Test
        void plusOnExistingItem_increments() {
            Map<Long, Integer> items = new HashMap<>();
            items.put(66L, 3);
            Cart cart = new Cart(items);

            service.updateItemCount(cart, 66L, CartItemActionType.PLUS);

            assertThat(cart.items()).containsEntry(66L, 4);
        }

        @Test
        void minusFromOne_removesEntry() {
            Map<Long, Integer> items = new HashMap<>();
            items.put(66L, 1);
            Cart cart = new Cart(items);

            service.updateItemCount(cart, 66L, CartItemActionType.MINUS);

            assertThat(cart.items()).doesNotContainKey(66L);
        }

        @Test
        void minusFromMultiple_decrements() {
            Map<Long, Integer> items = new HashMap<>();
            items.put(66L, 3);
            Cart cart = new Cart(items);

            service.updateItemCount(cart, 66L, CartItemActionType.MINUS);

            assertThat(cart.items()).containsEntry(66L, 2);
        }

        @Test
        void minusOnMissingItem_noOp() {
            Cart cart = new Cart(new HashMap<>());

            service.updateItemCount(cart, 66L, CartItemActionType.MINUS);

            assertThat(cart.items()).doesNotContainKey(66L);
        }

        @Test
        void delete_removesEntry() {
            Map<Long, Integer> items = new HashMap<>();
            items.put(66L, 5);
            Cart cart = new Cart(items);

            service.updateItemCount(cart, 66L, CartItemActionType.DELETE);

            assertThat(cart.items()).doesNotContainKey(66L);
        }

        @Test
        void deleteOnMissingItem_noOp() {
            Cart cart = new Cart(new HashMap<>());

            service.updateItemCount(cart, 66L, CartItemActionType.DELETE);

            assertThat(cart.items()).doesNotContainKey(66L);
        }

        @Test
        void otherEntriesUntouched() {
            Map<Long, Integer> items = new HashMap<>();
            items.put(66L, 3);
            items.put(67L, 5);
            Cart cart = new Cart(items);

            service.updateItemCount(cart, 66L, CartItemActionType.MINUS);

            assertThat(cart.items()).containsEntry(66L, 2).containsEntry(67L, 5);
        }
    }
}