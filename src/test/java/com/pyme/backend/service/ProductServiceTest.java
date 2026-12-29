package com.pyme.backend.service;

import com.pyme.backend.dto.request.ProductRequest;
import com.pyme.backend.dto.request.UpdateProductStatusRequest;
import com.pyme.backend.dto.response.ProductResponse;
import com.pyme.backend.entity.Category;
import com.pyme.backend.entity.Product;
import com.pyme.backend.mapper.ProductMapper;
import com.pyme.backend.repository.ICategoryRepository;
import com.pyme.backend.repository.IProductRepository;
import com.pyme.backend.shared.exception.DuplicateResourceException;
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

    @Test
    void create_withCategoryAndBlankSku_resolvesCategoryAndDefaults() {
        Category bebidas = Category.builder().id(10L).name("Bebidas").build();
        ProductRequest req = new ProductRequest(
                10L, "Té Verde", null, "   ",
                null, new BigDecimal("2.00"), 5, null, null
        );
        Product saved = Product.builder().id(2L).name("Té Verde").category(bebidas).build();
        ProductResponse expected = sampleResponse(2L, "Té Verde", null);

        when(productRepository.existsByNameIgnoreCase("Té Verde")).thenReturn(false);
        when(categoryRepository.findById(10L)).thenReturn(Optional.of(bebidas));
        when(productRepository.save(any(Product.class))).thenReturn(saved);
        when(productMapper.toResponse(saved)).thenReturn(expected);

        ProductResponse result = productService.create(req);

        assertThat(result.name()).isEqualTo("Té Verde");
        verify(categoryRepository).findById(10L);
    }

    @Test
    void create_whenDuplicateNameOrSku_throwsDuplicateResourceException() {
        ProductRequest req = new ProductRequest(
                10L, "Guayusa", null, "   ",
                null, new BigDecimal("2.00"), 5, null, null
        );
        when(productRepository.existsByNameIgnoreCase("Guayusa")).thenReturn(true);
        assertThatThrownBy(() -> productService.create(req)).isInstanceOf(DuplicateResourceException.class);
    }
    @Test
    void create_whenDuplicateSku() {
        ProductRequest req = new ProductRequest(
                10L, "Guayusa", null, "123456",
                null, new BigDecimal("2.00"), 5, null, null
        );
        when(productRepository.existsByNameIgnoreCase("Guayusa")).thenReturn(false);
        when(productRepository.existsBySkuIgnoreCase("123456")).thenReturn(true);
        assertThatThrownBy(() -> productService.create(req)).isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void findAll_asOwnerWithFilters_returnsMatchingProducts() {
        Category bebidas = Category.builder().id(10L).name("Bebidas").build();
        Product matchBySku = Product.builder()
                .id(1L).name("Guayusa").sku("SKU-99").category(bebidas)
                .stock(20).minStock(2).active(false).build();
        Product otherCategory = Product.builder()
                .id(2L).name("Café").sku("SKU-99").category(null)
                .stock(20).minStock(2).active(true).build();
        ProductResponse ownerResp = sampleResponse(1L, "Guayusa", new BigDecimal("1.10"));

        when(productRepository.findAllWithCategory()).thenReturn(List.of(matchBySku, otherCategory));
        when(productMapper.toResponse(matchBySku)).thenReturn(ownerResp);

        List<ProductResponse> result = productService.findAll("sku-99", 10L, false, true, true);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().costPrice()).isEqualByComparingTo("1.10");
        verify(productMapper).toResponse(matchBySku);
    }

    @Test
    void update_whenValid_updatesProduct() {
        Product existing = Product.builder().id(1L).name("Viejo").active(true).build();
        ProductRequest req = new ProductRequest(null, "Guayusa", "Desc", "SKU-1", new BigDecimal("1.00"), new BigDecimal("1.50"), 15, 3, "Litros");
        ProductResponse expected = sampleResponse(1L, "Guayusa", new BigDecimal("1.00"));

        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(productRepository.existsByNameIgnoreCaseAndIdNot("Guayusa", 1L)).thenReturn(false);
        when(productRepository.existsBySkuIgnoreCaseAndIdNot("SKU-1", 1L)).thenReturn(false);
        when(productRepository.save(existing)).thenReturn(existing);
        when(productMapper.toResponse(existing)).thenReturn(expected);

        ProductResponse result = productService.update(1L, req);


        assertThat(result.name()).isEqualTo("Guayusa");
        assertThat(existing.getStock()).isEqualTo(15);
    }

    @Test
    void update_whenDuplicateName_throwsDuplicateResourceException() {
        Product existing = Product.builder().id(1L).name("Viejo").active(true).build();
        ProductRequest req = new ProductRequest(null, "Guayusa", "Desc", "SKU-1", new BigDecimal("1.00"), new BigDecimal("1.50"), 15, 3, "Litros");

        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(productRepository.existsByNameIgnoreCaseAndIdNot("Guayusa", 1L)).thenReturn(true);



        assertThatThrownBy(() -> productService.update(1L, req)).isInstanceOf(DuplicateResourceException.class);

        verify(productRepository, never()).save(any());

    }
    @Test
    void update_whenDuplicateSku_throwsDuplicateResourceException() {
        Product existing = Product.builder().id(1L).name("Viejo").active(true).build();
        ProductRequest req = new ProductRequest(null, "Guayusa", "Desc", "SKU-1", new BigDecimal("1.00"), new BigDecimal("1.50"), 15, 3, "Litros");

        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));

        when(productRepository.existsByNameIgnoreCaseAndIdNot("Guayusa", 1L)).thenReturn(false);
        when(productRepository.existsBySkuIgnoreCaseAndIdNot("SKU-1", 1L)).thenReturn(true);



        assertThatThrownBy(() -> productService.update(1L, req)).isInstanceOf(DuplicateResourceException.class);

        verify(productRepository, never()).save(any());

    }

    @Test
    void update_withNullSkuAndNullMinStock_setsDefaults() {
        Product existing = Product.builder().id(1L).name("Viejo").active(true).build();
        ProductRequest req = new ProductRequest(
                null, "Guayusa", null, null, null, new BigDecimal("1.50"), 10, null, null
        );
        ProductResponse expected = sampleResponse(1L, "Guayusa", null);

        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(productRepository.existsByNameIgnoreCaseAndIdNot("Guayusa", 1L)).thenReturn(false);
        when(productRepository.save(existing)).thenReturn(existing);
        when(productMapper.toResponse(existing)).thenReturn(expected);

        ProductResponse result = productService.update(1L, req);

        assertThat(result.name()).isEqualTo("Guayusa");
        assertThat(existing.getSku()).isNull();
        assertThat(existing.getMinStock()).isZero();
    }

    @Test
    void findAll_withBlankSearchAndDifferentCategory_excludesOtherCategory() {
        Category otraCategoria = Category.builder().id(20L).name("Snacks").build();
        Product snack = Product.builder()
                .id(1L).name("Papas").category(otraCategoria)
                .stock(10).minStock(1).active(true).build();

        when(productRepository.findAllWithCategory()).thenReturn(List.of(snack));

        List<ProductResponse> result = productService.findAll("   ", 10L, false, false, false);

        assertThat(result).isEmpty();
    }

    @Test
    void findAll_searchByNameAndNonMatchingProducts_coversAllSearchBranches() {
        Product matchByNameNoSku = Product.builder()
                .id(1L).name("Café Loja").sku(null).stock(10).minStock(1).active(true).build();
        Product noMatchWithSku = Product.builder()
                .id(2L).name("Té").sku("SKU-1").stock(10).minStock(1).active(true).build();
        ProductResponse resp = sampleResponse(1L, "Café Loja", null);

        when(productRepository.findAllWithCategory()).thenReturn(List.of(matchByNameNoSku, noMatchWithSku));
        when(productMapper.toSellerResponse(matchByNameNoSku)).thenReturn(resp);

        List<ProductResponse> result = productService.findAll("café", null, false, false, false);

        assertThat(result).hasSize(1);
    }

    @Test
    void findAll_lowStockWithNullStockOrMinStock_returnsEmpty() {
        Product nullStock = Product.builder()
                .id(1L).name("Prod1").stock(null).minStock(5).active(true).build();
        Product nullMinStock = Product.builder()
                .id(2L).name("Prod2").stock(2).minStock(null).active(true).build();

        when(productRepository.findAllWithCategory()).thenReturn(List.of(nullStock, nullMinStock));

        List<ProductResponse> result = productService.findAll(null, null, true, false, false);

        assertThat(result).isEmpty();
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