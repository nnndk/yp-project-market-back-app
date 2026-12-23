package ru.yandex.practicum.mymarket.unit.controller;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ru.yandex.practicum.mymarket.controller.ItemController;
import ru.yandex.practicum.mymarket.domain.dto.common.PagedListDto;
import ru.yandex.practicum.mymarket.domain.dto.common.PaginationRequestDto;
import ru.yandex.practicum.mymarket.domain.dto.common.PaginationResponseDto;
import ru.yandex.practicum.mymarket.domain.dto.item.ItemDto;
import ru.yandex.practicum.mymarket.domain.exception.NotFoundException;
import ru.yandex.practicum.mymarket.domain.model.cart.Cart;
import ru.yandex.practicum.mymarket.domain.model.common.CartItemActionType;
import ru.yandex.practicum.mymarket.domain.model.item.ItemSortType;
import ru.yandex.practicum.mymarket.service.cart.CartService;
import ru.yandex.practicum.mymarket.service.item.provider.ItemProviderService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(ItemController.class)
public class ItemControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ItemProviderService itemService;

    @MockitoBean
    CartService cartService;


    private ItemDto itemDto(long id, String title, int count) {
        return new ItemDto(id, title, "Desc " + id, "img/item-img/item" + id + ".png", 300L, count);
    }

    private PagedListDto<ItemDto> pagedList(List<ItemDto> items) {
        return new PagedListDto<>(
                new PaginationResponseDto(5, 1, false, false),
                items
        );
    }

    private Cart emptyCart() {
        return new Cart(new HashMap<>());
    }

    private Cart cartWith(long itemId, int count) {
        Map<Long, Integer> map = new HashMap<>();
        map.put(itemId, count);
        return new Cart(map);
    }


    @Nested
    class GetItems {

        @Test
        void rootPath_returnsItemsView() throws Exception {
            when(itemService.getItems(isNull(), any(PaginationRequestDto.class), eq(ItemSortType.NO)))
                    .thenReturn(pagedList(List.of()));
            when(cartService.getCart(any())).thenReturn(emptyCart());

            mockMvc.perform(get("/"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("items"));
        }

        @Test
        void itemsPath_returnsItemsView() throws Exception {
            when(itemService.getItems(isNull(), any(PaginationRequestDto.class), eq(ItemSortType.NO)))
                    .thenReturn(pagedList(List.of()));
            when(cartService.getCart(any())).thenReturn(emptyCart());

            mockMvc.perform(get("/items"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("items"));
        }

        @Test
        @SuppressWarnings("unchecked")
        void countsFromCart() throws Exception {
            when(itemService.getItems(isNull(), any(PaginationRequestDto.class), eq(ItemSortType.NO)))
                    .thenReturn(pagedList(List.of(itemDto(1L, "Item 1", 0))));
            when(cartService.getCart(any())).thenReturn(cartWith(1L, 3));

            MvcResult result = mockMvc.perform(get("/items")).andReturn();

            List<ItemDto> items = (List<ItemDto>) result.getModelAndView().getModel().get("items");
            assertThat(items).hasSize(1);
            assertThat(items.getFirst().count()).isEqualTo(3);
        }

        @Test
        @SuppressWarnings("unchecked")
        void cartCountForMissingItem_defaultsToZero() throws Exception {
            when(itemService.getItems(isNull(), any(PaginationRequestDto.class), eq(ItemSortType.NO)))
                    .thenReturn(pagedList(List.of(itemDto(1L, "Item 1", 0))));
            when(cartService.getCart(any())).thenReturn(emptyCart());

            MvcResult result = mockMvc.perform(get("/items")).andReturn();

            List<ItemDto> items = (List<ItemDto>) result.getModelAndView().getModel().get("items");
            assertThat(items.getFirst().count()).isZero();
        }

        @Test
        void searchParamPassedToService() throws Exception {
            when(itemService.getItems(eq("abc"), any(PaginationRequestDto.class), eq(ItemSortType.NO)))
                    .thenReturn(pagedList(List.of()));
            when(cartService.getCart(any())).thenReturn(emptyCart());

            mockMvc.perform(get("/items").param("search", "abc"))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("search", "abc"));

            verify(itemService).getItems(eq("abc"), any(PaginationRequestDto.class), eq(ItemSortType.NO));
        }

        @Test
        void sortParamPassedToService() throws Exception {
            when(itemService.getItems(isNull(), any(PaginationRequestDto.class), eq(ItemSortType.PRICE)))
                    .thenReturn(pagedList(List.of()));
            when(cartService.getCart(any())).thenReturn(emptyCart());

            mockMvc.perform(get("/items").param("sort", "PRICE"))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("sort", "PRICE"));
        }

        @Test
        void paginationParamsPassedToService() throws Exception {
            when(itemService.getItems(isNull(), eq(new PaginationRequestDto(10, 2)), eq(ItemSortType.NO)))
                    .thenReturn(pagedList(List.of()));
            when(cartService.getCart(any())).thenReturn(emptyCart());

            mockMvc.perform(get("/items")
                            .param("pageNumber", "2")
                            .param("pageSize", "10"))
                    .andExpect(status().isOk());
        }

        @Test
        void pageNumberZero_returns400() throws Exception {
            mockMvc.perform(get("/items").param("pageNumber", "0"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void pageSizeZero_returns400() throws Exception {
            mockMvc.perform(get("/items").param("pageSize", "0"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void unknownSort_returns400() throws Exception {
            mockMvc.perform(get("/items").param("sort", "UNKNOWN"))
                    .andExpect(status().isBadRequest());
        }
    }


    @Nested
    class GetItemById {

        @Test
        void returnsItemView() throws Exception {
            when(itemService.findItemById(66L)).thenReturn(itemDto(66L, "Item 66", 0));
            when(cartService.getCart(any())).thenReturn(emptyCart());

            mockMvc.perform(get("/items/66"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("item"))
                    .andExpect(model().attributeExists("item"));
        }

        @Test
        void itemCountFromCart() throws Exception {
            when(itemService.findItemById(66L)).thenReturn(itemDto(66L, "Item 66", 0));
            when(cartService.getCart(any())).thenReturn(cartWith(66L, 3));

            MvcResult result = mockMvc.perform(get("/items/66")).andReturn();

            ItemDto item = (ItemDto) result.getModelAndView().getModel().get("item");
            assertThat(item.count()).isEqualTo(3);
        }

        @Test
        void missingCartEntry_countZero() throws Exception {
            when(itemService.findItemById(66L)).thenReturn(itemDto(66L, "Item 66", 0));
            when(cartService.getCart(any())).thenReturn(emptyCart());

            MvcResult result = mockMvc.perform(get("/items/66")).andReturn();

            ItemDto item = (ItemDto) result.getModelAndView().getModel().get("item");
            assertThat(item.count()).isZero();
        }

        @Test
        void notFound_returns404() throws Exception {
            when(itemService.findItemById(99L)).thenThrow(new NotFoundException("Item with id = 99 not found"));

            mockMvc.perform(get("/items/99")).andExpect(status().isNotFound());
        }

        @Test
        void idZero_returns400() throws Exception {
            mockMvc.perform(get("/items/0"))
                    .andExpect(status().isBadRequest());
        }
    }


    @Nested
    class UpdateItemCount {

        @Test
        void plus_updatesCartAndRedirects() throws Exception {
            Cart cart = emptyCart();
            when(cartService.getCart(any())).thenReturn(cart);

            mockMvc.perform(post("/items")
                            .param("id", "66")
                            .param("action", "PLUS")
                            .param("search", "abc")
                            .param("sort", "ALPHA")
                            .param("pageNumber", "2")
                            .param("pageSize", "10"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/items?search=abc&sort=ALPHA&pageNumber=2&pageSize=10"));

            verify(cartService).updateItemCount(cart, 66L, CartItemActionType.PLUS);
        }

        @Test
        void minus_updatesCartAndRedirects() throws Exception {
            Cart cart = emptyCart();
            when(cartService.getCart(any())).thenReturn(cart);

            mockMvc.perform(post("/items")
                            .param("id", "66")
                            .param("action", "MINUS")
                            .param("search", "")
                            .param("sort", "NO")
                            .param("pageNumber", "1")
                            .param("pageSize", "5"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/items?search=&sort=NO&pageNumber=1&pageSize=5"));

            verify(cartService).updateItemCount(cart, 66L, CartItemActionType.MINUS);
        }

        @Test
        void defaultsPreservedInRedirect() throws Exception {
            Cart cart = emptyCart();
            when(cartService.getCart(any())).thenReturn(cart);

            mockMvc.perform(post("/items")
                            .param("id", "66")
                            .param("action", "PLUS"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/items?search=null&sort=NO&pageNumber=1&pageSize=5"));
        }

        @Test
        void idZero_returns400() throws Exception {
            mockMvc.perform(post("/items")
                            .param("id", "0")
                            .param("action", "PLUS"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void invalidAction_returns400() throws Exception {
            Cart cart = emptyCart();
            when(cartService.getCart(any())).thenReturn(cart);

             mockMvc.perform(post("/items")
                             .param("id", "66")
                             .param("action", "UNKNOWN"))
                     .andExpect(status().isBadRequest());
        }
    }


    @Nested
    class UpdateItemCountById {

        @Test
        void plus_updatesCartAndRedirects() throws Exception {
            Cart cart = emptyCart();
            when(cartService.getCart(any())).thenReturn(cart);

            mockMvc.perform(post("/items/66")
                            .param("action", "PLUS"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/items/66"));

            verify(cartService).updateItemCount(cart, 66L, CartItemActionType.PLUS);
        }

        @Test
        void minus_updatesCartAndRedirects() throws Exception {
            Cart cart = emptyCart();
            when(cartService.getCart(any())).thenReturn(cart);

            mockMvc.perform(post("/items/66")
                            .param("action", "MINUS"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/items/66"));

            verify(cartService).updateItemCount(cart, 66L, CartItemActionType.MINUS);
        }

        @Test
        void idZero_returns400() throws Exception {
            mockMvc.perform(post("/items/0")
                            .param("action", "PLUS"))
                    .andExpect(status().isBadRequest());
        }
    }
}