package ru.yandex.practicum.mymarket.unit.service.item.provider;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ru.yandex.practicum.mymarket.domain.dto.common.PagedListDto;
import ru.yandex.practicum.mymarket.domain.dto.common.PaginationRequestDto;
import ru.yandex.practicum.mymarket.domain.dto.item.ItemDto;
import ru.yandex.practicum.mymarket.domain.exception.base.NotFoundException;
import ru.yandex.practicum.mymarket.domain.model.item.Item;
import ru.yandex.practicum.mymarket.domain.model.item.ItemSortType;
import ru.yandex.practicum.mymarket.repository.ItemRepository;
import ru.yandex.practicum.mymarket.service.item.provider.ItemProviderServiceImpl;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@SpringBootTest
public class ItemProviderServiceImplTest {

    @MockitoBean
    private ItemRepository itemRepository;

    @Autowired
    private ItemProviderServiceImpl service;

    @Value("${app.storage.local.bucket.item-image}")
    private String basePath;


    @Nested
    class GetItems {

        @Test
        void nullSearch_callsFindAll() {
            when(itemRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));

            service.getItems(null, new PaginationRequestDto(5, 1), ItemSortType.NO);

            verify(itemRepository).findAll(any(Pageable.class));
            verify(itemRepository, never())
                    .findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                            any(), any(), any());
        }

        @Test
        void emptySearch_callsFindAll() {
            when(itemRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));

            service.getItems("", new PaginationRequestDto(5, 1), ItemSortType.NO);

            verify(itemRepository).findAll(any(Pageable.class));
            verify(itemRepository, never())
                    .findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                            any(), any(), any());
        }

        @Test
        void blankSearch_callsFindAll() {
            when(itemRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));

            service.getItems("   ", new PaginationRequestDto(5, 1), ItemSortType.NO);

            verify(itemRepository).findAll(any(Pageable.class));
        }

        @Test
        void nonEmptySearch_callsSearchRepo() {
            when(itemRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                    eq("word"), eq("word"), any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of()));

            service.getItems("word", new PaginationRequestDto(5, 1), ItemSortType.NO);

            verify(itemRepository).findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                    eq("word"), eq("word"), any(Pageable.class));
            verify(itemRepository, never()).findAll(any(Pageable.class));
        }

        @ParameterizedTest
        @MethodSource("sortCases")
        void sortType_mapsToSort(ItemSortType sortType, String expectedField) {
            when(itemRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));

            service.getItems("", new PaginationRequestDto(5, 1), sortType);

            ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
            verify(itemRepository).findAll(captor.capture());
            assertThat(captor.getValue().getSort())
                    .isEqualTo(Sort.by(expectedField).ascending());
        }

        static Stream<Arguments> sortCases() {
            return Stream.of(
                    Arguments.of(ItemSortType.NO, "id"),
                    Arguments.of(ItemSortType.ALPHA, "title"),
                    Arguments.of(ItemSortType.PRICE, "price")
            );
        }

        @Test
        void mapsItemToDtoWithBasePath() {
            Item item = new Item(66L, "title1", "text1", "image.png", 342L);
            when(itemRepository.findAll(any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of(item), PageRequest.of(0, 5), 1));

            PagedListDto<ItemDto> result = service.getItems(
                    "", new PaginationRequestDto(5, 1), ItemSortType.NO);

            assertThat(result.payload()).hasSize(1);
            ItemDto dto = result.payload().getFirst();
            assertThat(dto.id()).isEqualTo(66L);
            assertThat(dto.title()).isEqualTo("title1");
            assertThat(dto.description()).isEqualTo("text1");
            assertThat(dto.imgPath()).isEqualTo(basePath + "/" + "image.png");
            assertThat(dto.price()).isEqualTo(342L);
            assertThat(dto.count()).isZero();
        }

        @Test
        void emptyResult_returnsEmptyPayload() {
            when(itemRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));

            PagedListDto<ItemDto> result = service.getItems(
                    "", new PaginationRequestDto(5, 1), ItemSortType.NO);

            assertThat(result.payload()).isEmpty();
        }

        @Test
        void pagingInfo_propagated() {
            when(itemRepository.findAll(any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of(), PageRequest.of(1, 5), 15));

            PagedListDto<ItemDto> result = service.getItems(
                    "", new PaginationRequestDto(5, 2), ItemSortType.NO);

            assertThat(result.paging().pageSize()).isEqualTo(5);
            assertThat(result.paging().pageNumber()).isEqualTo(2);
            assertThat(result.paging().hasPrevious()).isTrue();
            assertThat(result.paging().hasNext()).isTrue();
        }
    }


    @Nested
    class FindItemById {

        @Test
        void found_returnsDto() {
            Item item = new Item(66L, "title1", "text1", "image.png", 342L);
            when(itemRepository.findById(66L)).thenReturn(Optional.of(item));

            ItemDto result = service.findItemById(66L);

            assertThat(result.id()).isEqualTo(66L);
            assertThat(result.title()).isEqualTo("title1");
            assertThat(result.description()).isEqualTo("text1");
            assertThat(result.imgPath()).isEqualTo(basePath + "/" + "image.png");
            assertThat(result.price()).isEqualTo(342L);
            assertThat(result.count()).isZero();
        }

        @Test
        void notFound_throws() {
            when(itemRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.findItemById(99L))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("99");
        }
    }


    @Nested
    class FindItemsByIds {

        @Test
        void mapsCountsFromMap() {
            Item item1 = new Item(66L, "title1", "text1", "image1.png", 342L);
            Item item2 = new Item(67L, "title2", "text2", "image2.png", 564L);
            when(itemRepository.findAllById(any())).thenReturn(List.of(item1, item2));

            List<ItemDto> result = service.findItemsByIds(Map.of(66L, 3, 67L, 5));

            assertThat(result).hasSize(2);
            assertThat(result).extracting(ItemDto::id).containsExactlyInAnyOrder(66L, 67L);
            assertThat(result).extracting(ItemDto::count).containsExactlyInAnyOrder(3, 5);
        }

        @Test
        void countMissing_defaultsToZero() {
            Item item = new Item(66L, "title1", "text1", "image.png", 342L);
            when(itemRepository.findAllById(any())).thenReturn(List.of(item));

            List<ItemDto> result = service.findItemsByIds(Map.of(999L, 5));

            assertThat(result).hasSize(1);
            assertThat(result.getFirst().id()).isEqualTo(66L);
            assertThat(result.getFirst().count()).isZero();
        }

        @Test
        void emptyResult_returnsEmptyList() {
            when(itemRepository.findAllById(any())).thenReturn(List.of());

            List<ItemDto> result = service.findItemsByIds(Map.of(66L, 5));

            assertThat(result).isEmpty();
        }
    }
}
