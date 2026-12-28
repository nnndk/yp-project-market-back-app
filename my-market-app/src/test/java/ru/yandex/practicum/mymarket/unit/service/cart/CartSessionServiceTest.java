package ru.yandex.practicum.mymarket.unit.service.cart;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import ru.yandex.practicum.mymarket.domain.dto.cart.CartPayloadDto;
import ru.yandex.practicum.mymarket.domain.exception.base.NotFoundException;
import ru.yandex.practicum.mymarket.domain.model.cart.Cart;
import ru.yandex.practicum.mymarket.service.cart.CartService;
import ru.yandex.practicum.mymarket.service.cart.CartSessionService;
import ru.yandex.practicum.mymarket.service.common.SessionManagerService;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CartSessionServiceTest {

    @Mock
    private SessionManagerService sessionManagerService;

    @Mock
    private CartService cartService;

    @InjectMocks
    private CartSessionService service;


    private final HttpSession session = new MockHttpSession();

    private Cart cart(long id) {
        Cart cart = new Cart();
        cart.setId(id);
        return cart;
    }


    @Nested
    class GetOrCreateCart {

        @Test
        void cartExists_returnsExisting() {
            Cart existing = cart(1L);
            when(sessionManagerService.getCartId(session)).thenReturn(Optional.of(1L));
            when(cartService.getCartById(1L)).thenReturn(existing);

            Cart result = service.getOrCreateCart(session);

            assertThat(result).isSameAs(existing);
            verify(cartService, never()).createCart();
            verify(sessionManagerService, never()).setCartId(any(), anyLong());
        }

        @Test
        void cartIdFromSession_passedToGetCartById() {
            when(sessionManagerService.getCartId(session)).thenReturn(Optional.of(42L));
            when(cartService.getCartById(42L)).thenReturn(cart(42L));

            service.getOrCreateCart(session);

            verify(cartService).getCartById(42L);
        }

        @Test
        void noCart_createsCartAndStoresId() {
            Cart created = cart(1L);
            when(sessionManagerService.getCartId(session)).thenReturn(Optional.empty());
            when(cartService.createCart()).thenReturn(created);

            Cart result = service.getOrCreateCart(session);

            assertThat(result).isSameAs(created);
            verify(cartService).createCart();
            verify(sessionManagerService).setCartId(session, 1L);
        }

        @Test
        void noCart_getCartByIdNotCalled() {
            when(sessionManagerService.getCartId(session)).thenReturn(Optional.empty());
            when(cartService.createCart()).thenReturn(cart(1L));

            service.getOrCreateCart(session);

            verify(cartService, never()).getCartById(anyLong());
        }

        @Test
        void staleCartId_getCartByIdThrows_propagates() {
            when(sessionManagerService.getCartId(session)).thenReturn(Optional.of(42L));
            when(cartService.getCartById(42L)).thenThrow(new NotFoundException("Cart not found"));

            assertThatThrownBy(() -> service.getOrCreateCart(session))
                    .isInstanceOf(NotFoundException.class);

            verify(cartService, never()).createCart();
            verify(sessionManagerService, never()).setCartId(any(), anyLong());
        }
    }


    @Nested
    class GetCartPayload {

        @Test
        void cartExists_returnsPayloadFromService() {
            Cart existing = cart(1L);
            CartPayloadDto payload = new CartPayloadDto(List.of(), 0L);
            when(sessionManagerService.getCartId(session)).thenReturn(Optional.of(1L));
            when(cartService.getCartById(1L)).thenReturn(existing);
            when(cartService.getCartPayload(existing)).thenReturn(payload);

            CartPayloadDto result = service.getCartPayload(session);

            assertThat(result).isSameAs(payload);
            verify(cartService).getCartPayload(existing);
        }

        @Test
        void noCart_returnsEmptyPayload() {
            when(sessionManagerService.getCartId(session)).thenReturn(Optional.empty());

            CartPayloadDto result = service.getCartPayload(session);

            assertThat(result).isEqualTo(CartPayloadDto.empty());
            verifyNoInteractions(cartService);
        }

        @Test
        void noCart_doesNotCreateCart() {
            when(sessionManagerService.getCartId(session)).thenReturn(Optional.empty());

            service.getCartPayload(session);

            verify(cartService, never()).createCart();
            verify(sessionManagerService, never()).setCartId(any(), anyLong());
        }
    }
}
