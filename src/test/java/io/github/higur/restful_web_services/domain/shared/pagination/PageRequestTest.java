package io.github.higur.restful_web_services.domain.shared.pagination;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

public class PageRequestTest {

    @Test
    void givenValidPageAndSize_whenConstruct_thenStoresBothValues() {
        var pageRequest = new PageRequest(2, 20);

        assertThat(pageRequest.getPage()).isEqualTo(2);
        assertThat(pageRequest.getSize()).isEqualTo(20);
    }

    @Test
    void givenZeroPage_whenConstruct_thenAcceptsItAsFirstPage() {
        var pageRequest = new PageRequest(0, 10);

        assertThat(pageRequest.getPage()).isEqualTo(0);
    }

    @Test
    void givenNegativePage_whenConstruct_thenThrowsIllegalArgumentException() {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new PageRequest(-1, 10))
                .withMessage("Page must not be negative");
    }

    @Test
    void givenZeroSize_whenConstruct_thenThrowsIllegalArgumentException() {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new PageRequest(0, 0))
                .withMessage("Size must be at least 1");
    }

    @Test
    void givenNegativeSize_whenConstruct_thenThrowsIllegalArgumentException() {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new PageRequest(0, -5))
                .withMessage("Size must be at least 1");
    }

    @Test
    void givenMinimumValidSize_whenConstruct_thenAcceptsSizeOfOne() {
        var pageRequest = new PageRequest(0, 1);

        assertThat(pageRequest.getSize()).isEqualTo(1);
    }
}
