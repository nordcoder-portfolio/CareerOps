package com.careerops.common.pagination;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import java.util.List;

class PageRequestParamsTest {

    @Test
    void usesDefaultsAndClampsSize() {
        Pageable pageable = new PageRequestParams(-1, 500, "createdAt,asc").toPageable();

        assertThat(pageable.getPageNumber()).isEqualTo(0);
        assertThat(pageable.getPageSize()).isEqualTo(100);
        assertThat(pageable.getSort().getOrderFor("createdAt")).isNotNull();
        assertThat(pageable.getSort().getOrderFor("createdAt").isAscending()).isTrue();
    }

    @Test
    void mapsSpringPageToApiShape() {
        PageResponse<String> response = PageResponse.from(
                new PageImpl<>(List.of("a", "b"), new PageRequestParams(1, 2, "createdAt,desc").toPageable(), 5)
        );

        assertThat(response.items()).containsExactly("a", "b");
        assertThat(response.page()).isEqualTo(1);
        assertThat(response.size()).isEqualTo(2);
        assertThat(response.totalItems()).isEqualTo(5);
        assertThat(response.totalPages()).isEqualTo(3);
        assertThat(response.hasNext()).isTrue();
        assertThat(response.hasPrevious()).isTrue();
    }
}
