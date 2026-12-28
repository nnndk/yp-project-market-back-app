package ru.yandex.practicum.mymarket.unit.controller;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ru.yandex.practicum.mymarket.controller.CartController;
import ru.yandex.practicum.mymarket.domain.dto.cart.CartPayloadDto;
import ru.yandex.practicum.mymarket.domain.dto.item.CartItemDto;
import ru.yandex.practicum.mymarket.domain.model.cart.Cart;
import ru.yandex.practicum.mymarket.domain.model.common.CartItemActionType;
import ru.yandex.practicum.mymarket.service.cart.CartService;
import ru.yandex.practicum.mymarket.service.cart.CartSessionService;

import java.util.List;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartController.class)
public class CartControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    CartService cartService;

    @MockitoBean
    CartSessionService cartSessionService;


    private Cart cart(long id) {
        Cart cart = new Cart();
        cart.setId(id);
        return cart;
    }

    private CartItemDto cartItem(long id, int count) {
        return new CartItemDto(id, "Item " + id, "Desc " + id, "img/item-img/item" + id + ".png", 300L, count);
    }


    @Nested
    class GetItems {

        @Test
        void returnsCartViewWithEmptyPayload() throws Exception {
            when(cartSessionService.getCartPayload(any())).thenReturn(CartPayloadDto.empty());

            mockMvc.perform(get("/cart/items"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("cart"))
                    .andExpect(model().attributeExists("items", "total"));

            verifyNoInteractions(cartService);
        }

        @Test
        void emptyPayload_emptyItemsAndZeroTotal() throws Exception {
            when(cartSessionService.getCartPayload(any())).thenReturn(CartPayloadDto.empty());

            MvcResult result = mockMvc.perform(get("/cart/items")).andReturn();

            @SuppressWarnings("unchecked")
            List<CartItemDto> items = (List<CartItemDto>) result.getModelAndView().getModel().get("items");
            assertThat(items).isEmpty();
            assertThat(result.getModelAndView().getModel().get("total")).isEqualTo(0L);
        }

        @Test
        void nonEmptyPayload_itemsAndTotalFromService() throws Exception {
            CartPayloadDto response = new CartPayloadDto(List.of(cartItem(1L, 3)), 900L);
            when(cartSessionService.getCartPayload(any())).thenReturn(response);

            MvcResult result = mockMvc.perform(get("/cart/items")).andReturn();

            @SuppressWarnings("unchecked")
            List<CartItemDto> items = (List<CartItemDto>) result.getModelAndView().getModel().get("items");
            assertThat(items).hasSize(1);
            assertThat(items.getFirst().id()).isEqualTo(1L);
            assertThat(items.getFirst().count()).isEqualTo(3);
            assertThat(result.getModelAndView().getModel().get("total")).isEqualTo(900L);
        }

        @Test
        void delegatesToSessionService() throws Exception {
            when(cartSessionService.getCartPayload(any())).thenReturn(CartPayloadDto.empty());

            mockMvc.perform(get("/cart/items"))
                    .andExpect(status().isOk());

            verify(cartSessionService).getCartPayload(any());
        }
    }


    @Nested
    class UpdateItemsCount {

        @Test
        void plus_updatesExistingCartAndRedirects() throws Exception {
            Cart cart = cart(1L);
            when(cartSessionService.getOrCreateCart(any())).thenReturn(cart);

            mockMvc.perform(post("/cart/items")
                            .param("id", "66")
                            .param("action", "PLUS"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/cart/items"));

            verify(cartSessionService).getOrCreateCart(any());
            verify(cartService).updateItemCount(cart, 66L, CartItemActionType.PLUS);
        }

        @Test
        void minus_updatesCartAndRedirects() throws Exception {
            Cart cart = cart(1L);
            when(cartSessionService.getOrCreateCart(any())).thenReturn(cart);

            mockMvc.perform(post("/cart/items")
                            .param("id", "66")
                            .param("action", "MINUS"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/cart/items"));

            verify(cartService).updateItemCount(cart, 66L, CartItemActionType.MINUS);
        }

        @Test
        void delete_updatesCartAndRedirects() throws Exception {
            Cart cart = cart(1L);
            when(cartSessionService.getOrCreateCart(any())).thenReturn(cart);

            mockMvc.perform(post("/cart/items")
                            .param("id", "66")
                            .param("action", "DELETE"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/cart/items"));

            verify(cartService).updateItemCount(cart, 66L, CartItemActionType.DELETE);
        }

        @Test
        void actionCaseInsensitive() throws Exception {
            Cart cart = cart(1L);
            when(cartSessionService.getOrCreateCart(any())).thenReturn(cart);

            mockMvc.perform(post("/cart/items")
                            .param("id", "66")
                            .param("action", "plus"))
                    .andExpect(status().is3xxRedirection());

            verify(cartService).updateItemCount(cart, 66L, CartItemActionType.PLUS);
        }

        @Test
        void idZero_returns400() throws Exception {
            mockMvc.perform(post("/cart/items")
                            .param("id", "0")
                            .param("action", "PLUS"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void invalidAction_returns400() throws Exception {
            mockMvc.perform(post("/cart/items")
                            .param("id", "66")
                            .param("action", "UNKNOWN"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void missingAction_returns400() throws Exception {
            mockMvc.perform(post("/cart/items")
                            .param("id", "66"))
                    .andExpect(status().isBadRequest());
        }
    }
}