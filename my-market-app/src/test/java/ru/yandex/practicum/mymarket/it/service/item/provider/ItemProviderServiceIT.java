package ru.yandex.practicum.mymarket.it.service.item.provider;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import ru.yandex.practicum.mymarket.domain.dto.common.PagedListDto;
import ru.yandex.practicum.mymarket.domain.dto.common.PaginationRequestDto;
import ru.yandex.practicum.mymarket.domain.dto.item.ItemDto;
import ru.yandex.practicum.mymarket.domain.exception.base.NotFoundException;
import ru.yandex.practicum.mymarket.domain.model.item.ItemSortType;
import ru.yandex.practicum.mymarket.service.item.provider.ItemProviderService;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Sql(statements = {
        "DELETE FROM order_items",
        "DELETE FROM orders",
        "DELETE FROM items",
        "INSERT INTO items(id, title, description, img_path, price) VALUES (1, 'Item 1', 'Desc 1', 'item1.png', 300)",
        "INSERT INTO items(id, title, description, img_path, price) VALUES (2, 'Item 2', 'Desc 2', 'item2.png', 100)",
        "INSERT INTO items(id, title, description, img_path, price) VALUES (3, 'Item 3', 'Desc 3', 'item3.png', 200)"
})
public class ItemProviderServiceIT {

    @Autowired
    private ItemProviderService service;

    @Value("${app.storage.local.bucket.item-image}")
    private String basePath;


    @Nested
    class GetItems {

        @Test
        void emptySearch_returnsAll() {
            PagedListDto<ItemDto> result = service.getItems(
                    "", new PaginationRequestDto(10, 1), ItemSortType.NO);

            assertThat(result.payload()).hasSize(3);
            assertThat(result.payload()).extracting(ItemDto::title)
                    .containsExactlyInAnyOrder("Item 1", "Item 2", "Item 3");
        }

        @Test
        void searchByTitle_returnsMatched() {
            PagedListDto<ItemDto> result = service.getItems(
                    "Item 1", new PaginationRequestDto(10, 1), ItemSortType.NO);

            assertThat(result.payload()).hasSize(1);
            assertThat(result.payload().getFirst().title()).isEqualTo("Item 1");
        }

        @Test
        void searchByDescription_returnsMatched() {
            PagedListDto<ItemDto> result = service.getItems(
                    "Desc 2", new PaginationRequestDto(10, 1), ItemSortType.NO);

            assertThat(result.payload()).hasSize(1);
            assertThat(result.payload().getFirst().title()).isEqualTo("Item 2");
        }

        @Test
        void searchCaseInsensitive() {
            PagedListDto<ItemDto> result = service.getItems(
                    "Item 1", new PaginationRequestDto(10, 1), ItemSortType.NO);

            assertThat(result.payload()).hasSize(1);
            assertThat(result.payload().getFirst().title()).isEqualTo("Item 1");
        }

        @Test
        void noMatches_returnsEmpty() {
            PagedListDto<ItemDto> result = service.getItems(
                    "not exist", new PaginationRequestDto(10, 1), ItemSortType.NO);

            assertThat(result.payload()).isEmpty();
        }

        @Test
        void sortByPrice_ascending() {
            PagedListDto<ItemDto> result = service.getItems(
                    "", new PaginationRequestDto(10, 1), ItemSortType.PRICE);

            assertThat(result.payload()).extracting(ItemDto::title)
                    .containsExactly("Item 2", "Item 3", "Item 1");
        }

        @Test
        void sortByTitle_ascending() {
            PagedListDto<ItemDto> result = service.getItems(
                    "", new PaginationRequestDto(10, 1), ItemSortType.ALPHA);

            assertThat(result.payload()).extracting(ItemDto::title)
                    .containsExactly("Item 1", "Item 2", "Item 3");
        }

        @Test
        void sortByNo_idAscending() {
            PagedListDto<ItemDto> result = service.getItems(
                    "", new PaginationRequestDto(10, 1), ItemSortType.NO);

            assertThat(result.payload()).extracting(ItemDto::id)
                    .containsExactly(1L, 2L, 3L);
        }

        @Test
        void pagination_secondPage() {
            PagedListDto<ItemDto> result = service.getItems(
                    "", new PaginationRequestDto(2, 2), ItemSortType.NO);

            assertThat(result.payload()).hasSize(1);
            assertThat(result.payload().getFirst().title()).isEqualTo("Item 3");
            assertThat(result.paging().pageNumber()).isEqualTo(2);
            assertThat(result.paging().hasPrevious()).isTrue();
            assertThat(result.paging().hasNext()).isFalse();
        }

        @Test
        void imgPath_prefixedWithBasePath() {
            PagedListDto<ItemDto> result = service.getItems(
                    "", new PaginationRequestDto(10, 1), ItemSortType.NO);

            assertThat(result.payload())
                    .allMatch(dto -> dto.imgPath().startsWith(basePath));
        }
    }


    @Nested
    class FindItemById {

        @Test
        void found_returnsDto() {
            ItemDto result = service.findItemById(1L);

            assertThat(result.id()).isEqualTo(1L);
            assertThat(result.title()).isEqualTo("Item 1");
            assertThat(result.description()).isEqualTo("Desc 1");
            assertThat(result.imgPath()).isEqualTo(basePath + "/" + "item1.png");
            assertThat(result.price()).isEqualTo(300L);
            assertThat(result.count()).isZero();
        }

        @Test
        void notFound_throws() {
            assertThatThrownBy(() -> service.findItemById(99L))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("99");
        }
    }


    @Nested
    class FindItemsByIds {

        @Test
        void returnsWithCounts() {
            List<ItemDto> result = service.findItemsByIds(Map.of(1L, 3, 2L, 5));

            assertThat(result).hasSize(2);
            assertThat(result).extracting(ItemDto::id).containsExactlyInAnyOrder(1L, 2L);
            assertThat(result).extracting(ItemDto::count).containsExactlyInAnyOrder(3, 5);
        }

        @Test
        void unknownId_notIncluded() {
            List<ItemDto> result = service.findItemsByIds(Map.of(1L, 2, 99L, 3));

            assertThat(result).hasSize(1);
            assertThat(result.getFirst().id()).isEqualTo(1L);
            assertThat(result.getFirst().count()).isEqualTo(2);
        }

        @Test
        void emptyMap_returnsEmptyList() {
            List<ItemDto> result = service.findItemsByIds(Map.of());

            assertThat(result).isEmpty();
        }
    }
}