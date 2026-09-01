package io.github.higur.restful_web_services.domain.shared.pagination;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class PageResultTest {

    @Test
    void givenTotalElementsNotMultipleOfSize_whenGetTotalPages_thenRoundsUp() {
        var pageResult = new PageResult<>(List.of(), 0, 10, 25L);

        assertThat(pageResult.getTotalPages()).isEqualTo(3);
    }

    @Test
    void givenTotalElementsMultipleOfSize_whenGetTotalPages_thenReturnsExactDivision() {
        var pageResult = new PageResult<>(List.of(), 0, 10, 20L);

        assertThat(pageResult.getTotalPages()).isEqualTo(2);
    }

    @Test
    void givenZeroTotalElements_whenGetTotalPages_thenReturnsZero() {
        var pageResult = new PageResult<>(List.of(), 0, 10, 0L);

        assertThat(pageResult.getTotalPages()).isEqualTo(0);
    }
}
