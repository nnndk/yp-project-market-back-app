package ru.yandex.practicum.mymarket.unit.controller;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ru.yandex.practicum.mymarket.controller.OrderController;
import ru.yandex.practicum.mymarket.domain.dto.cart.CartResponseDto;
import ru.yandex.practicum.mymarket.domain.dto.item.CartItemDto;
import ru.yandex.practicum.mymarket.domain.dto.item.ItemDto;
import ru.yandex.practicum.mymarket.domain.dto.order.OrderDto;
import ru.yandex.practicum.mymarket.domain.exception.base.NotFoundException;
import ru.yandex.practicum.mymarket.domain.model.cart.Cart;
import ru.yandex.practicum.mymarket.service.cart.CartService;
import ru.yandex.practicum.mymarket.service.order.manager.OrderManagerService;
import ru.yandex.practicum.mymarket.service.order.provider.OrderProviderService;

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

@WebMvcTest(OrderController.class)
public class OrderControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    OrderProviderService orderProviderService;

    @MockitoBean
    CartService cartService;

    @MockitoBean
    OrderManagerService orderManagerService;


    private ItemDto itemDto(long id, int count) {
        return new ItemDto(id, "Item " + id, "Desc " + id, "img/item-img/item" + id + ".png", 300L, count);
    }

    private OrderDto orderDto(long id, long totalSum) {
        return new OrderDto(id, List.of(itemDto(1L, 3)), totalSum);
    }

    private Cart emptyCart() {
        return new Cart(new HashMap<>());
    }

    private Cart cartWith(long itemId, int count) {
        Map<Long, Integer> map = new HashMap<>();
        map.put(itemId, count);
        return new Cart(map);
    }

    private CartResponseDto cartResponse(List<CartItemDto> items, long total) {
        return new CartResponseDto(items, total);
    }

    private CartItemDto cartItem(long id, int count) {
        return new CartItemDto(id, "Item " + id, "Desc " + id, "img/item-img/item" + id + ".png", 300L, count);
    }


    @Nested
    class GetOrders {

        @Test
        void returnsOrdersView() throws Exception {
            when(orderProviderService.getAllOrders()).thenReturn(List.of());

            mockMvc.perform(get("/orders"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("orders"));
        }

        @Test
        void modelContainsOrders() throws Exception {
            when(orderProviderService.getAllOrders()).thenReturn(List.of());

            mockMvc.perform(get("/orders"))
                    .andExpect(status().isOk())
                    .andExpect(model().attributeExists("orders"));
        }

        @Test
        void emptyOrders_emptyListInModel() throws Exception {
            when(orderProviderService.getAllOrders()).thenReturn(List.of());

            MvcResult result = mockMvc.perform(get("/orders")).andReturn();

            @SuppressWarnings("unchecked")
            List<OrderDto> orders = (List<OrderDto>) result.getModelAndView().getModel().get("orders");
            assertThat(orders).isEmpty();
        }

        @Test
        void nonEmptyOrders_listInModel() throws Exception {
            when(orderProviderService.getAllOrders())
                    .thenReturn(List.of(orderDto(1L, 900L), orderDto(2L, 600L)));

            MvcResult result = mockMvc.perform(get("/orders")).andReturn();

            @SuppressWarnings("unchecked")
            List<OrderDto> orders = (List<OrderDto>) result.getModelAndView().getModel().get("orders");
            assertThat(orders).hasSize(2);
            assertThat(orders).extracting(OrderDto::id).containsExactly(1L, 2L);
        }

        @Test
        void delegatesToService() throws Exception {
            when(orderProviderService.getAllOrders()).thenReturn(List.of());

            mockMvc.perform(get("/orders"))
                    .andExpect(status().isOk());

            verify(orderProviderService).getAllOrders();
        }
    }


    @Nested
    class GetOrderById {

        @Test
        void returnsOrderView() throws Exception {
            when(orderProviderService.getOrderById(66L)).thenReturn(orderDto(66L, 900L));

            mockMvc.perform(get("/orders/66"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("order"));
        }

        @Test
        void modelContainsOrderAndNewOrder() throws Exception {
            when(orderProviderService.getOrderById(66L)).thenReturn(orderDto(66L, 900L));

            mockMvc.perform(get("/orders/66"))
                    .andExpect(status().isOk())
                    .andExpect(model().attributeExists("order", "newOrder"));
        }

        @Test
        void orderInModel_mappedFromService() throws Exception {
            when(orderProviderService.getOrderById(66L)).thenReturn(orderDto(66L, 900L));

            MvcResult result = mockMvc.perform(get("/orders/66")).andReturn();

            OrderDto order = (OrderDto) result.getModelAndView().getModel().get("order");
            assertThat(order.id()).isEqualTo(66L);
            assertThat(order.totalSum()).isEqualTo(900L);
            assertThat(order.items()).hasSize(1);
        }

        @Test
        void newOrderDefaultsToFalse() throws Exception {
            when(orderProviderService.getOrderById(66L)).thenReturn(orderDto(66L, 900L));

            MvcResult result = mockMvc.perform(get("/orders/66")).andReturn();

            assertThat(result.getModelAndView().getModel().get("newOrder")).isEqualTo(false);
        }

        @Test
        void newOrderTrue_passedToModel() throws Exception {
            when(orderProviderService.getOrderById(66L)).thenReturn(orderDto(66L, 900L));

            MvcResult result = mockMvc.perform(get("/orders/66").param("newOrder", "true")).andReturn();

            assertThat(result.getModelAndView().getModel().get("newOrder")).isEqualTo(true);
        }

        @Test
        void notFound_returns404() throws Exception {
            when(orderProviderService.getOrderById(99L))
                    .thenThrow(new NotFoundException("Order with id = 99 not found"));

            mockMvc.perform(get("/orders/99")).andExpect(status().isNotFound());
        }

        @Test
        void idZero_returns400() throws Exception {
            mockMvc.perform(get("/orders/0"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void nonNumericId_returns400() throws Exception {
            mockMvc.perform(get("/orders/undefined"))
                    .andExpect(status().isBadRequest());
        }
    }


    @Nested
    class Buy {

        @Test
        void redirectsToCreatedOrder() throws Exception {
            Cart cart = emptyCart();
            CartResponseDto cartDto = cartResponse(List.of(), 0L);
            when(cartService.getCart(any())).thenReturn(cart);
            when(cartService.getAllCartItems(cart)).thenReturn(cartDto);
            when(orderManagerService.buyAllCartItems(cartDto)).thenReturn(66L);

            mockMvc.perform(post("/buy"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/orders/66?newOrder=true"));
        }

        @Test
        void usesCartFromSession() throws Exception {
            Cart cart = cartWith(1L, 3);
            CartResponseDto cartDto = cartResponse(List.of(cartItem(1L, 3)), 900L);
            when(cartService.getCart(any())).thenReturn(cart);
            when(cartService.getAllCartItems(cart)).thenReturn(cartDto);
            when(orderManagerService.buyAllCartItems(cartDto)).thenReturn(66L);

            mockMvc.perform(post("/buy"))
                    .andExpect(status().is3xxRedirection());

            verify(cartService).getAllCartItems(cart);
            verify(orderManagerService).buyAllCartItems(cartDto);
        }

        @Test
        void emptyCart_stillCreatesOrder() throws Exception {
            Cart cart = emptyCart();
            CartResponseDto cartDto = cartResponse(List.of(), 0L);
            when(cartService.getCart(any())).thenReturn(cart);
            when(cartService.getAllCartItems(cart)).thenReturn(cartDto);
            when(orderManagerService.buyAllCartItems(cartDto)).thenReturn(1L);

            mockMvc.perform(post("/buy"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/orders/1?newOrder=true"));
        }

        @Test
        void redirectUsesGeneratedId() throws Exception {
            Cart cart = emptyCart();
            CartResponseDto cartDto = cartResponse(List.of(), 0L);
            when(cartService.getCart(any())).thenReturn(cart);
            when(cartService.getAllCartItems(cart)).thenReturn(cartDto);
            when(orderManagerService.buyAllCartItems(cartDto)).thenReturn(42L);

            mockMvc.perform(post("/buy"))
                    .andExpect(redirectedUrl("/orders/42?newOrder=true"));
        }
    }
}