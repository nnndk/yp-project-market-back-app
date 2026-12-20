package ru.yandex.practicum.mymarket.unit.utils;

import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.data.domain.*;
import ru.yandex.practicum.mymarket.domain.dto.common.PaginationRequestDto;
import ru.yandex.practicum.mymarket.domain.dto.common.PaginationResponseDto;
import ru.yandex.practicum.mymarket.utils.PaginationUtils;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class PaginationUtilsTest {

    private final PaginationUtils paginationUtils = new PaginationUtils();


    @Nested
    class GetPageSettingsByPaginationRequest {

        @Test
        void pageNumberOne_becomesIndexZero() {
            Pageable pageable = paginationUtils.getPageSettingsByPaginationRequest(
                    new PaginationRequestDto(5, 1), Sort.unsorted());

            assertThat(pageable.getPageNumber()).isZero();
            assertThat(pageable.getPageSize()).isEqualTo(5);
        }

        @Test
        void pageNumberThree_becomesIndexTwo() {
            Pageable pageable = paginationUtils.getPageSettingsByPaginationRequest(
                    new PaginationRequestDto(10, 3), Sort.unsorted());

            assertThat(pageable.getPageNumber()).isEqualTo(2);
            assertThat(pageable.getPageSize()).isEqualTo(10);
        }

        @Test
        void passesSortThrough() {
            Sort sort = Sort.by("price").descending();

            Pageable pageable = paginationUtils.getPageSettingsByPaginationRequest(
                    new PaginationRequestDto(5, 1), sort);

            assertThat(pageable.getSort()).isEqualTo(sort);
        }

        @Test
        void unsorted_works() {
            Pageable pageable = paginationUtils.getPageSettingsByPaginationRequest(
                    new PaginationRequestDto(5, 1), Sort.unsorted());

            assertThat(pageable.getSort().isUnsorted()).isTrue();
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
        void pageNumberLessThanOne_throws(int pageNumber) {
            assertThatThrownBy(() -> paginationUtils.getPageSettingsByPaginationRequest(
                    new PaginationRequestDto(5, pageNumber), Sort.unsorted()))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
        void pageSizeLessThanOne_throws(int pageSize) {
            assertThatThrownBy(() -> paginationUtils.getPageSettingsByPaginationRequest(
                    new PaginationRequestDto(pageSize, 1), Sort.unsorted()))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }


    @Nested
    class GetPagingResponse {

        @Test
        void firstPageOfThree() {
            Page<String> page = new PageImpl<>(List.of(), PageRequest.of(0, 5), 15);

            PaginationResponseDto response = paginationUtils.getPagingResponse(page);

            assertThat(response.pageSize()).isEqualTo(5);
            assertThat(response.pageNumber()).isEqualTo(1);
            assertThat(response.hasPrevious()).isFalse();
            assertThat(response.hasNext()).isTrue();
        }

        @Test
        void middlePageOfThree() {
            Page<String> page = new PageImpl<>(List.of(), PageRequest.of(1, 5), 15);

            PaginationResponseDto response = paginationUtils.getPagingResponse(page);

            assertThat(response.pageNumber()).isEqualTo(2);
            assertThat(response.hasPrevious()).isTrue();
            assertThat(response.hasNext()).isTrue();
        }

        @Test
        void lastPageOfThree() {
            Page<String> page = new PageImpl<>(List.of(), PageRequest.of(2, 5), 15);

            PaginationResponseDto response = paginationUtils.getPagingResponse(page);

            assertThat(response.pageNumber()).isEqualTo(3);
            assertThat(response.hasPrevious()).isTrue();
            assertThat(response.hasNext()).isFalse();
        }

        @Test
        void singlePage_noNavigation() {
            Page<String> page = new PageImpl<>(List.of(), PageRequest.of(0, 5), 3);

            PaginationResponseDto response = paginationUtils.getPagingResponse(page);

            assertThat(response.pageNumber()).isEqualTo(1);
            assertThat(response.hasPrevious()).isFalse();
            assertThat(response.hasNext()).isFalse();
        }

        @Test
        void emptyResult_noNavigation() {
            Page<String> page = new PageImpl<>(List.of(), PageRequest.of(0, 5), 0);

            PaginationResponseDto response = paginationUtils.getPagingResponse(page);

            assertThat(response.pageSize()).isEqualTo(5);
            assertThat(response.pageNumber()).isEqualTo(1);
            assertThat(response.hasPrevious()).isFalse();
            assertThat(response.hasNext()).isFalse();
        }

        @Test
        void pageSizePassedThrough() {
            Page<String> page = new PageImpl<>(List.of(), PageRequest.of(0, 20), 100);

            PaginationResponseDto response = paginationUtils.getPagingResponse(page);

            assertThat(response.pageSize()).isEqualTo(20);
        }

        @Test
        void worksWithDifferentElementTypes() {
            Page<Integer> intPage = new PageImpl<>(List.of(1, 2, 3), PageRequest.of(0, 3), 10);
            Page<String> stringPage = new PageImpl<>(List.of("a"), PageRequest.of(0, 3), 10);

            assertThat(paginationUtils.getPagingResponse(intPage).pageNumber()).isEqualTo(1);
            assertThat(paginationUtils.getPagingResponse(stringPage).pageNumber()).isEqualTo(1);
        }
    }
}
