package ru.yandex.practicum.mymarket.unit.controller;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ru.yandex.practicum.mymarket.controller.CartController;
import ru.yandex.practicum.mymarket.domain.dto.cart.CartResponseDto;
import ru.yandex.practicum.mymarket.domain.dto.item.CartItemDto;
import ru.yandex.practicum.mymarket.domain.model.cart.Cart;
import ru.yandex.practicum.mymarket.domain.model.common.CartItemActionType;
import ru.yandex.practicum.mymarket.service.cart.CartService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartController.class)
public class CartControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    CartService cartService;


    private Cart emptyCart() {
        return new Cart(new HashMap<>());
    }

    private Cart cartWith(long itemId, int count) {
        Map<Long, Integer> map = new HashMap<>();
        map.put(itemId, count);
        return new Cart(map);
    }

    private CartItemDto cartItem(long id, int count) {
        return new CartItemDto(id, "Item " + id, "Desc " + id, "img/item-img/item" + id + ".png", 300L, count);
    }


    @Nested
    class GetItems {

        @Test
        void returnsCartView() throws Exception {
            when(cartService.getCart(any())).thenReturn(emptyCart());
            when(cartService.getAllCartItems(any())).thenReturn(CartResponseDto.empty());

            mockMvc.perform(get("/cart/items"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("cart"));
        }

        @Test
        void modelContainsItemsAndTotal() throws Exception {
            when(cartService.getCart(any())).thenReturn(emptyCart());
            when(cartService.getAllCartItems(any())).thenReturn(CartResponseDto.empty());

            mockMvc.perform(get("/cart/items"))
                    .andExpect(status().isOk())
                    .andExpect(model().attributeExists("items", "total"));
        }

        @Test
        void emptyCart_emptyItemsAndZeroTotal() throws Exception {
            when(cartService.getCart(any())).thenReturn(emptyCart());
            when(cartService.getAllCartItems(any())).thenReturn(CartResponseDto.empty());

            MvcResult result = mockMvc.perform(get("/cart/items")).andReturn();

            @SuppressWarnings("unchecked")
            List<CartItemDto> items = (List<CartItemDto>) result.getModelAndView().getModel().get("items");
            assertThat(items).isEmpty();
            assertThat(result.getModelAndView().getModel().get("total")).isEqualTo(0L);
        }

        @Test
        void nonEmptyCart_itemsAndTotalFromService() throws Exception {
            CartResponseDto response = new CartResponseDto(
                    List.of(cartItem(1L, 3)), 900L);
            when(cartService.getCart(any())).thenReturn(cartWith(1L, 3));
            when(cartService.getAllCartItems(any())).thenReturn(response);

            MvcResult result = mockMvc.perform(get("/cart/items")).andReturn();

            @SuppressWarnings("unchecked")
            List<CartItemDto> items = (List<CartItemDto>) result.getModelAndView().getModel().get("items");
            assertThat(items).hasSize(1);
            assertThat(items.getFirst().id()).isEqualTo(1L);
            assertThat(items.getFirst().count()).isEqualTo(3);
            assertThat(result.getModelAndView().getModel().get("total")).isEqualTo(900L);
        }

        @Test
        void delegatesToServiceWithCartFromSession() throws Exception {
            Cart cart = cartWith(1L, 3);
            when(cartService.getCart(any())).thenReturn(cart);
            when(cartService.getAllCartItems(cart)).thenReturn(CartResponseDto.empty());

            mockMvc.perform(get("/cart/items"))
                    .andExpect(status().isOk());

            verify(cartService).getAllCartItems(cart);
        }
    }


    @Nested
    class UpdateItemsCount {

        @Test
        void plus_updatesCartAndRedirects() throws Exception {
            Cart cart = emptyCart();
            when(cartService.getCart(any())).thenReturn(cart);

            mockMvc.perform(post("/cart/items")
                            .param("id", "66")
                            .param("action", "PLUS"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/cart/items"));

            verify(cartService).updateItemCount(cart, 66L, CartItemActionType.PLUS);
        }

        @Test
        void minus_updatesCartAndRedirects() throws Exception {
            Cart cart = emptyCart();
            when(cartService.getCart(any())).thenReturn(cart);

            mockMvc.perform(post("/cart/items")
                            .param("id", "66")
                            .param("action", "MINUS"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/cart/items"));

            verify(cartService).updateItemCount(cart, 66L, CartItemActionType.MINUS);
        }

        @Test
        void delete_updatesCartAndRedirects() throws Exception {
            Cart cart = emptyCart();
            when(cartService.getCart(any())).thenReturn(cart);

            mockMvc.perform(post("/cart/items")
                            .param("id", "66")
                            .param("action", "DELETE"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/cart/items"));

            verify(cartService).updateItemCount(cart, 66L, CartItemActionType.DELETE);
        }

        @Test
        void actionCaseInsensitive() throws Exception {
            Cart cart = emptyCart();
            when(cartService.getCart(any())).thenReturn(cart);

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
            when(cartService.getCart(any())).thenReturn(emptyCart());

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