package ru.yandex.practicum.mymarket.unit.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.jdbc.Sql;
import ru.yandex.practicum.mymarket.domain.model.item.Item;
import ru.yandex.practicum.mymarket.repository.ItemRepository;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Sql(statements = {
        "DELETE FROM order_items",
        "DELETE FROM orders",
        "DELETE FROM items"
}, executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class ItemRepositoryTest {

    @Autowired
    private ItemRepository itemRepository;


    private void save(String title, String description, long price) {
        itemRepository.saveAndFlush(
                new Item(null, title, description, "img.png", price));
    }

    private Page<Item> search(String needle, Pageable pageable) {
        return itemRepository
                .findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                        needle, needle, pageable);
    }

    private Pageable page(int number, int size) {
        return PageRequest.of(number, size);
    }


    @Nested
    class SearchByTitle {

        @Test
        void partialMatchInTitle_returnsItem() {
            save("Alpha Phone", "Some description", 100L);
            save("Beta Tablet", "Other description", 200L);

            Page<Item> result = search("Phone", page(0, 10));

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().getFirst().getTitle()).isEqualTo("Alpha Phone");
        }

        @Test
        void caseInsensitiveTitle_match() {
            save("Alpha Phone", "Some description", 100L);

            Page<Item> result = search("ALPHA", page(0, 10));

            assertThat(result.getContent()).hasSize(1);
        }

        @Test
        void cyrillicTitle_match() {
            // были проблемы с русским текстом, поэтому добавил соответствующие тесты
            save("Название поста", "Описание", 100L);
            save("Другой", "Описание другое", 200L);

            Page<Item> result = search("название", page(0, 10));

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().getFirst().getTitle()).isEqualTo("Название поста");
        }

        @Test
        void cyrillicCaseInsensitive_match() {
            save("Название", "Описание", 100L);

            Page<Item> result = search("НАЗВАНИЕ", page(0, 10));

            assertThat(result.getContent()).hasSize(1);
        }
    }


    @Nested
    class SearchByDescription {

        @Test
        void partialMatchInDescription_returnsItem() {
            save("Alpha", "Description with keyword", 100L);
            save("Beta", "Another text", 200L);

            Page<Item> result = search("keyword", page(0, 10));

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().getFirst().getTitle()).isEqualTo("Alpha");
        }

        @Test
        void cyrillicDescription_match() {
            save("Alpha", "Отличный кирпич", 100L);
            save("Beta", "Другой", 200L);

            Page<Item> result = search("кирпич", page(0, 10));

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().getFirst().getTitle()).isEqualTo("Alpha");
        }
    }


    @Nested
    class SearchByBothFields {

        @Test
        void matchInBothFields_returnedOnce() {
            save("Alpha keyword", "Description keyword", 100L);

            Page<Item> result = search("keyword", page(0, 10));

            assertThat(result.getContent()).hasSize(1);
        }

        @Test
        void matchesAcrossDifferentItems() {
            save("Alpha keyword", "Desc 1", 100L);
            save("Beta", "Description keyword", 200L);
            save("Gamma", "Unrelated", 300L);

            Page<Item> result = search("keyword", page(0, 10));

            assertThat(result.getContent()).hasSize(2);
            assertThat(result.getContent())
                    .extracting(Item::getTitle)
                    .containsExactlyInAnyOrder("Alpha keyword", "Beta");
        }
    }


    @Nested
    class NoMatch {

        @Test
        void returnsEmptyPage() {
            save("Alpha", "Description", 100L);

            Page<Item> result = search("nonexistent", page(0, 10));

            assertThat(result.getContent()).isEmpty();
            assertThat(result.getTotalElements()).isZero();
        }

        @Test
        void emptyDatabase_returnsEmpty() {
            Page<Item> result = search("anything", page(0, 10));

            assertThat(result.getContent()).isEmpty();
        }
    }


    @Nested
    class EmptySearch {

        @Test
        void emptyString_matchesAll() {
            save("Alpha", "Description", 100L);
            save("Beta", "Description", 200L);

            Page<Item> result = search("", page(0, 10));

            assertThat(result.getContent()).hasSize(2);
        }
    }


    @Nested
    class Pagination {

        @BeforeEach
        void seed() {
            for (int i = 1; i <= 5; i++) {
                save("Item " + i, "Description " + i, i * 100L);
            }
        }

        @Test
        void firstPage_sizeTwo() {
            Page<Item> result = search("Item", page(0, 2));

            assertThat(result.getContent()).hasSize(2);
            assertThat(result.getTotalElements()).isEqualTo(5);
            assertThat(result.getTotalPages()).isEqualTo(3);
        }

        @Test
        void secondPage_sizeTwo() {
            Page<Item> result = search("Item", page(1, 2));

            assertThat(result.getContent()).hasSize(2);
            assertThat(result.getNumber()).isEqualTo(1);
        }

        @Test
        void lastPartialPage() {
            Page<Item> result = search("Item", page(2, 2));

            assertThat(result.getContent()).hasSize(1);
        }

        @Test
        void pageBeyondTotal_empty() {
            Page<Item> result = search("Item", page(10, 2));

            assertThat(result.getContent()).isEmpty();
            assertThat(result.getTotalElements()).isEqualTo(5);
        }
    }


    @Nested
    class Sorting {

        @BeforeEach
        void seed() {
            save("Item C", "Description", 300L);
            save("Item A", "Description", 100L);
            save("Item B", "Description", 200L);
        }

        @Test
        void sortByPriceAscending() {
            Pageable pageable = PageRequest.of(0, 10, Sort.by("price").ascending());

            Page<Item> result = search("Item", pageable);

            assertThat(result.getContent())
                    .extracting(Item::getPrice)
                    .containsExactly(100L, 200L, 300L);
        }

        @Test
        void sortByPriceDescending() {
            Pageable pageable = PageRequest.of(0, 10, Sort.by("price").descending());

            Page<Item> result = search("Item", pageable);

            assertThat(result.getContent())
                    .extracting(Item::getPrice)
                    .containsExactly(300L, 200L, 100L);
        }

        @Test
        void sortByTitleAscending() {
            Pageable pageable = PageRequest.of(0, 10, Sort.by("title").ascending());

            Page<Item> result = search("Item", pageable);

            assertThat(result.getContent())
                    .extracting(Item::getTitle)
                    .containsExactly("Item A", "Item B", "Item C");
        }
    }
}