package ru.yandex.practicum.mymarket.unit.controller;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.mymarket.controller.ItemController;
import ru.yandex.practicum.mymarket.domain.dto.cart.CartPayloadDto;
import ru.yandex.practicum.mymarket.domain.dto.common.PagedListDto;
import ru.yandex.practicum.mymarket.domain.dto.common.PaginationRequestDto;
import ru.yandex.practicum.mymarket.domain.dto.common.PaginationResponseDto;
import ru.yandex.practicum.mymarket.domain.dto.item.CartItemDto;
import ru.yandex.practicum.mymarket.domain.dto.item.CreateItemDto;
import ru.yandex.practicum.mymarket.domain.dto.item.ItemDto;
import ru.yandex.practicum.mymarket.domain.exception.base.NotFoundException;
import ru.yandex.practicum.mymarket.domain.model.cart.Cart;
import ru.yandex.practicum.mymarket.domain.model.cart.CartItem;
import ru.yandex.practicum.mymarket.domain.model.common.CartItemActionType;
import ru.yandex.practicum.mymarket.domain.model.item.Item;
import ru.yandex.practicum.mymarket.domain.model.item.ItemSortType;
import ru.yandex.practicum.mymarket.service.cart.CartService;
import ru.yandex.practicum.mymarket.service.cart.CartSessionService;
import ru.yandex.practicum.mymarket.service.item.manager.ItemManagerService;
import ru.yandex.practicum.mymarket.service.item.provider.ItemProviderService;

import java.util.List;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ItemController.class)
public class ItemControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ItemProviderService itemProviderService;

    @MockitoBean
    CartService cartService;

    @MockitoBean
    ItemManagerService itemManagerService;

    @MockitoBean
    CartSessionService cartSessionService;


    private Item item(long id) {
        return new Item(id, "Item " + id, "Desc " + id, "item-img/item" + id + ".png", 300L);
    }

    private ItemDto itemDto(long id, String title) {
        return new ItemDto(id, title, "Desc " + id, "item-img/item" + id + ".png", 300L);
    }

    private PagedListDto<ItemDto> pagedList(List<ItemDto> items) {
        return new PagedListDto<>(
                new PaginationResponseDto(5, 1, false, false),
                items
        );
    }

    private Cart cartWithId(long id) {
        Cart cart = new Cart();
        cart.setId(id);
        return cart;
    }

    private Cart cartWith(long itemId, int count) {
        Cart cart = cartWithId(1L);
        cart.getItems().add(new CartItem(cart, item(itemId), count));
        return cart;
    }

    private void stubCartPayload() {
        when(cartSessionService.getCartPayload(any())).thenReturn(CartPayloadDto.empty());
    }


    @Nested
    class GetItems {

        @Test
        void rootPath_returnsItemsView() throws Exception {
            stubCartPayload();
            when(itemProviderService.getItems(isNull(), any(PaginationRequestDto.class), eq(ItemSortType.NO)))
                    .thenReturn(pagedList(List.of()));

            mockMvc.perform(get("/"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("items"));
        }

        @Test
        void itemsPath_returnsItemsView() throws Exception {
            stubCartPayload();
            when(itemProviderService.getItems(isNull(), any(PaginationRequestDto.class), eq(ItemSortType.NO)))
                    .thenReturn(pagedList(List.of()));

            mockMvc.perform(get("/items"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("items"));
        }

        @Test
        @SuppressWarnings("unchecked")
        void countsFromCart() throws Exception {
            when(cartSessionService.getCartPayload(any()))
                    .thenReturn(new CartPayloadDto(
                            List.of(new CartItemDto(1L, "Item 1", "Desc", "img", 300L, 3)),
                            900L));
            when(itemProviderService.getItems(isNull(), any(PaginationRequestDto.class), eq(ItemSortType.NO)))
                    .thenReturn(pagedList(List.of(itemDto(1L, "Item 1"))));

            MvcResult result = mockMvc.perform(get("/items")).andReturn();

            List<CartItemDto> items = (List<CartItemDto>) result.getModelAndView().getModel().get("items");
            assertThat(items).hasSize(1);
            assertThat(items.getFirst().count()).isEqualTo(3);
        }

        @Test
        @SuppressWarnings("unchecked")
        void cartCountForMissingItem_defaultsToZero() throws Exception {
            when(cartSessionService.getCartPayload(any()))
                    .thenReturn(new CartPayloadDto(
                            List.of(new CartItemDto(999L, "Item 999", "Desc", "img", 300L, 3)),
                            900L));
            when(itemProviderService.getItems(isNull(), any(PaginationRequestDto.class), eq(ItemSortType.NO)))
                    .thenReturn(pagedList(List.of(itemDto(1L, "Item 1"))));

            MvcResult result = mockMvc.perform(get("/items")).andReturn();

            List<CartItemDto> items = (List<CartItemDto>) result.getModelAndView().getModel().get("items");
            assertThat(items.getFirst().count()).isZero();
        }

        @Test
        void searchParamPassedToService() throws Exception {
            stubCartPayload();
            when(itemProviderService.getItems(eq("abc"), any(PaginationRequestDto.class), eq(ItemSortType.NO)))
                    .thenReturn(pagedList(List.of()));

            mockMvc.perform(get("/items").param("search", "abc"))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("search", "abc"));

            verify(itemProviderService).getItems(eq("abc"), any(PaginationRequestDto.class), eq(ItemSortType.NO));
        }

        @Test
        void sortParamPassedToService() throws Exception {
            stubCartPayload();
            when(itemProviderService.getItems(isNull(), any(PaginationRequestDto.class), eq(ItemSortType.PRICE)))
                    .thenReturn(pagedList(List.of()));

            mockMvc.perform(get("/items").param("sort", "PRICE"))
                    .andExpect(status().isOk())
                    .andExpect(model().attribute("sort", "PRICE"));
        }

        @Test
        void paginationParamsPassedToService() throws Exception {
            stubCartPayload();
            when(itemProviderService.getItems(isNull(), eq(new PaginationRequestDto(10, 2)), eq(ItemSortType.NO)))
                    .thenReturn(pagedList(List.of()));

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
            when(itemProviderService.findItemById(66L)).thenReturn(itemDto(66L, "Item 66"));
            when(cartSessionService.getCartPayload(any())).thenReturn(CartPayloadDto.empty());

            mockMvc.perform(get("/items/66"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("item"))
                    .andExpect(model().attributeExists("item"));
        }

        @Test
        void itemCountFromCartPayload() throws Exception {
            when(itemProviderService.findItemById(66L)).thenReturn(itemDto(66L, "Item 66"));
            CartItemDto cartItem = new CartItemDto(66L, "Item 66", "Desc 66", "img", 300L, 3);
            when(cartSessionService.getCartPayload(any()))
                    .thenReturn(new CartPayloadDto(List.of(cartItem), 900L));

            MvcResult result = mockMvc.perform(get("/items/66")).andReturn();

            CartItemDto item = (CartItemDto) result.getModelAndView().getModel().get("item");
            assertThat(item.count()).isEqualTo(3);
        }

        @Test
        void missingCartEntry_countZero() throws Exception {
            when(itemProviderService.findItemById(66L)).thenReturn(itemDto(66L, "Item 66"));
            when(cartSessionService.getCartPayload(any())).thenReturn(CartPayloadDto.empty());

            MvcResult result = mockMvc.perform(get("/items/66")).andReturn();

            CartItemDto item = (CartItemDto) result.getModelAndView().getModel().get("item");
            assertThat(item.count()).isZero();
            assertThat(item.id()).isEqualTo(66L);
        }

        @Test
        void notFound_returns404() throws Exception {
            when(itemProviderService.findItemById(99L))
                    .thenThrow(new NotFoundException("Item with id = 99 not found"));

            mockMvc.perform(get("/items/99"))
                    .andExpect(status().isNotFound());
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
            Cart cart = cartWithId(1L);
            when(cartSessionService.getOrCreateCart(any())).thenReturn(cart);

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
            Cart cart = cartWithId(1L);
            when(cartSessionService.getOrCreateCart(any())).thenReturn(cart);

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
            Cart cart = cartWithId(1L);
            when(cartSessionService.getOrCreateCart(any())).thenReturn(cart);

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
            Cart cart = cartWithId(1L);
            when(cartSessionService.getOrCreateCart(any())).thenReturn(cart);

            mockMvc.perform(post("/items/66")
                            .param("action", "PLUS"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/items/66"));

            verify(cartService).updateItemCount(cart, 66L, CartItemActionType.PLUS);
        }

        @Test
        void minus_updatesCartAndRedirects() throws Exception {
            Cart cart = cartWithId(1L);
            when(cartSessionService.getOrCreateCart(any())).thenReturn(cart);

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


    @Nested
    class AddItemPage {
        @Test
        void returnsAddItemView() throws Exception {
            mockMvc.perform(get("/items/add"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("add-item"));
        }
    }


    @Nested
    class AddItem {
        @Test
        void withImage_createsItemWithImageAndRedirects() throws Exception {
            MockMultipartFile image = new MockMultipartFile(
                    "image", "image.png", "image/png", "data".getBytes());
            CreateItemDto dto = new CreateItemDto("title1", "desc1", 342L);

            mockMvc.perform(multipart("/items/add")
                            .file(image)
                            .param("title", "title1")
                            .param("description", "desc1")
                            .param("price", "342"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/items"));

            ArgumentCaptor<MultipartFile> imageCaptor = ArgumentCaptor.forClass(MultipartFile.class);
            verify(itemManagerService).create(eq(dto), imageCaptor.capture());
            assertThat(imageCaptor.getValue()).isSameAs(image);
        }

        @Test
        void withoutImage_createsItemWithoutImage() throws Exception {
            CreateItemDto dto = new CreateItemDto("title1", "desc1", 342L);

            mockMvc.perform(multipart("/items/add")
                            .param("title", "title1")
                            .param("description", "desc1")
                            .param("price", "342"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/items"));

            verify(itemManagerService).create(eq(dto), isNull());
        }

        @ParameterizedTest
        @ValueSource(longs = {0L, -1L})
        void invalidPrice_returns400(long price) throws Exception {
            mockMvc.perform(multipart("/items/add")
                            .param("title", "title1")
                            .param("description", "desc1")
                            .param("price", String.valueOf(price)))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(itemManagerService);
        }

        @Test
        void nonNumericPrice_returns400() throws Exception {
            mockMvc.perform(multipart("/items/add")
                            .param("title", "title1")
                            .param("description", "desc1")
                            .param("price", "abc"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(itemManagerService);
        }

        @Test
        void missingTitle_returns400() throws Exception {
            mockMvc.perform(multipart("/items/add")
                            .param("description", "desc1")
                            .param("price", "342"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(itemManagerService);
        }

        @Test
        void missingDescription_returns400() throws Exception {
            mockMvc.perform(multipart("/items/add")
                            .param("title", "title1")
                            .param("price", "342"))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(itemManagerService);
        }
    }
}