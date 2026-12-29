package com.pyme.backend.mapper;

import com.pyme.backend.dto.response.CategoryResponse;
import com.pyme.backend.entity.Category;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class CategoryMapperTest {

    private final CategoryMapper mapper = new CategoryMapperImpl();

    @Test
    void toResponse_whenNull_returnsNull() {
        assertThat(mapper.toResponse(null)).isNull();
    }

    @Test
    void toResponse_whenValidCategory_mapsAllFields() {
        Instant now = Instant.now();
        Category category = Category.builder()
                .id(1L)
                .name("Bebidas")
                .description("Agua de guayusa")
                .active(true)
                .createdAt(now)
                .build();

        CategoryResponse result = mapper.toResponse(category);

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Bebidas");
        assertThat(result.description()).isEqualTo("Agua de guayusa");
        assertThat(result.active()).isTrue();
        assertThat(result.createdAt()).isEqualTo(now);
    }
}
