package com.pyme.backend.service;

import com.pyme.backend.dto.request.ProductRequest;
import com.pyme.backend.dto.request.UpdateProductStatusRequest;
import com.pyme.backend.dto.response.ProductResponse;
import com.pyme.backend.entity.Product;
import com.pyme.backend.mapper.ProductMapper;
import com.pyme.backend.repository.ICategoryRepository;
import com.pyme.backend.repository.IProductRepository;
import com.pyme.backend.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock private IProductRepository productRepository;
    @Mock private ICategoryRepository categoryRepository;
    @Mock private ProductMapper productMapper;

    @InjectMocks private  ProductService productService;

    @Test
    void create() {
        //Arrange

        ProductRequest req = new ProductRequest(
                null, "Guayusa", "Agua de guayusa", "12345",
                new BigDecimal("1.10"), new BigDecimal("1.25"), 10, 1, "Litros"
        );

        Product saved = Product.builder()
                .id(1L)
                .name("Guayusa")
                .sku("12345")
                .build();

        ProductResponse expected = sampleResponse(1L, "Guayusa", new BigDecimal("1.10"));

        when(productRepository.existsByNameIgnoreCase("Guayusa")).thenReturn(false);
        when(productRepository.existsBySkuIgnoreCase("12345")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(saved);
        when(productMapper.toResponse(saved)).thenReturn(expected);

        //Act
        ProductResponse result = productService.create(req);

        //Assert
        assertThat(result.name()).isEqualTo("Guayusa");
        assertThat(result.costPrice()).isEqualByComparingTo("1.10");
    }

    @Test
    void findAll() {
        //Arrange
        Product lowStockProd = Product.builder()
                .id(1L)
                .name("Guayusa")
                .stock(2)
                .minStock(5)
                .active(true)
                .build();

        Product highStockProd = Product.builder().
                id(2L)
                .name("Café")
                .stock(20)
                .minStock(5)
                .active(true)
                .build();

        ProductResponse sellerResp = sampleResponse(1L, "Guayusa", null);

        when(productRepository.findAllWithCategory()).thenReturn(List.of(lowStockProd, highStockProd));
        when(productMapper.toSellerResponse(lowStockProd)).thenReturn(sellerResp);

        //Act

        List<ProductResponse> result = productService.findAll(
                null,
                null,
                true,
                false,
                false);
        //Assert

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().costPrice()).isNull();
        verify(productMapper).toSellerResponse(lowStockProd);
        verify(productMapper, never()).toResponse(any());
    }

    @Test
    void update() {

        //Arrange
        ProductRequest req = new ProductRequest(
                null,
                "Guayusa",
                null,
                null,
                null,
                new BigDecimal("1.50"),
                10,
                1,
                null
        );
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        //Act & Assert

        assertThatThrownBy(() -> productService.update(99L, req)).isInstanceOf(ResourceNotFoundException.class);
        verify(productRepository, never()).save(any());

    }

    @Test
    void updateStatus() {

        //Arrange
        Product existing = Product.builder().id(1L).name("Guayusa").active(true).build();
        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(productRepository.save(existing)).thenReturn(existing);
        when(productMapper.toResponse(existing)).thenReturn(sampleResponse(1L, "Guayusa", null));

        //Act
        productService.updateStatus(1L, new UpdateProductStatusRequest(false));

        //Assert
        assertThat(existing.getActive()).isFalse();
        verify(productRepository).save(existing);

    }

    private ProductResponse sampleResponse(Long id, String name, BigDecimal costPrice) {
        Instant now = Instant.now();
        return new ProductResponse(
                id, null, null, name, "Desc", "SKU-1",
                costPrice, new BigDecimal("1.25"), 10, 1, false,
                "Litros", null, true, now, now
        );
    }
}