package com.pyme.backend.mapper;

import com.pyme.backend.dto.response.ProductResponse;
import com.pyme.backend.entity.Category;
import com.pyme.backend.entity.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class ProductMapperTest {

    private final ProductMapper mapper = new ProductMapperImpl();

    @Test
    void toResponse_whenNull_returnsNull() {
        assertThat(mapper.toResponse(null)).isNull();
    }

    @Test
    void toResponse_withCategoryAndLowStock_mapsAllFieldsIncludingCostPrice() {
        Instant now = Instant.now();
        Category category = Category.builder().id(10L).name("Bebidas").build();
        Product product = Product.builder()
                .id(1L)
                .category(category)
                .name("Guayusa")
                .description("Agua de guayusa")
                .sku("SKU-1")
                .costPrice(new BigDecimal("1.10"))
                .salePrice(new BigDecimal("1.25"))
                .stock(2)
                .minStock(5)
                .unitType("Litros")
                .imageUrl("https://img.test/1.png")
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();

        ProductResponse result = mapper.toResponse(product);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.categoryId()).isEqualTo(10L);
        assertThat(result.categoryName()).isEqualTo("Bebidas");
        assertThat(result.name()).isEqualTo("Guayusa");
        assertThat(result.description()).isEqualTo("Agua de guayusa");
        assertThat(result.sku()).isEqualTo("SKU-1");
        assertThat(result.costPrice()).isEqualByComparingTo("1.10");
        assertThat(result.salePrice()).isEqualByComparingTo("1.25");
        assertThat(result.stock()).isEqualTo(2);
        assertThat(result.minStock()).isEqualTo(5);
        assertThat(result.lowStock()).isTrue();
        assertThat(result.unitType()).isEqualTo("Litros");
        assertThat(result.imageUrl()).isEqualTo("https://img.test/1.png");
        assertThat(result.active()).isTrue();
        assertThat(result.createdAt()).isEqualTo(now);
        assertThat(result.updatedAt()).isEqualTo(now);
    }

    @Test
    void toResponse_withoutCategoryAndHighStockAndNullStockVariants() {
        Product highStock = Product.builder().id(2L).category(null).stock(10).minStock(2).build();
        Product nullStock = Product.builder().id(3L).stock(null).minStock(2).build();
        Product nullMinStock = Product.builder().id(4L).stock(2).minStock(null).build();

        assertThat(mapper.toResponse(highStock).categoryId()).isNull();
        assertThat(mapper.toResponse(highStock).categoryName()).isNull();
        assertThat(mapper.toResponse(highStock).lowStock()).isFalse();
        assertThat(mapper.toResponse(nullStock).lowStock()).isFalse();
        assertThat(mapper.toResponse(nullMinStock).lowStock()).isFalse();
    }

    @Test
    void toSellerResponse_whenNull_returnsNull() {
        assertThat(mapper.toSellerResponse(null)).isNull();
    }

    @Test
    void toSellerResponse_hidesCostPriceAndEvaluatesAllLowStockBranches() {
        Category category = Category.builder().id(10L).name("Bebidas").build();
        Product lowStock = Product.builder()
                .id(1L)
                .category(category)
                .name("Guayusa")
                .costPrice(new BigDecimal("1.10"))
                .salePrice(new BigDecimal("1.25"))
                .stock(1)
                .minStock(5)
                .build();
        Product highStock = Product.builder().id(2L).category(null).stock(10).minStock(2).build();
        Product nullStock = Product.builder().id(3L).stock(null).minStock(2).build();
        Product nullMinStock = Product.builder().id(4L).stock(2).minStock(null).build();

        ProductResponse sellerLow = mapper.toSellerResponse(lowStock);
        assertThat(sellerLow.costPrice()).isNull();
        assertThat(sellerLow.categoryId()).isEqualTo(10L);
        assertThat(sellerLow.lowStock()).isTrue();
        assertThat(mapper.toSellerResponse(highStock).lowStock()).isFalse();
        assertThat(mapper.toSellerResponse(nullStock).lowStock()).isFalse();
        assertThat(mapper.toSellerResponse(nullMinStock).lowStock()).isFalse();
    }
}
