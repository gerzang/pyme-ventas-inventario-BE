package com.pyme.backend.controller;

import com.pyme.backend.dto.request.ProductRequest;
import com.pyme.backend.dto.request.UpdateProductStatusRequest;
import com.pyme.backend.dto.response.ProductResponse;
import com.pyme.backend.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    @Test
    void create() {
        ProductRequest req = new ProductRequest(
                1L, "Guayusa", "Desc", "SKU-1",
                new BigDecimal("1.10"), new BigDecimal("1.25"), 10, 1, "Litros"
        );
        ProductResponse expected = sampleResponse();
        when(productService.create(req)).thenReturn(expected);

        ResponseEntity<ProductResponse> response = productController.create(req);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isEqualTo(expected);
        verify(productService).create(req);
    }

    @Test
    void getAllProducts_asOwnerWithIncludeInactiveTrue() {
        Authentication ownerAuth = new UsernamePasswordAuthenticationToken(
                "owner@test.com", null, List.of(new SimpleGrantedAuthority("ROLE_OWNER"))
        );
        ProductResponse item = sampleResponse();
        when(productService.findAll("guayusa", 1L, true, true, true)).thenReturn(List.of(item));

        ResponseEntity<List<ProductResponse>> response =
                productController.getAllProducts("guayusa", 1L, true, true, ownerAuth);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        verify(productService).findAll("guayusa", 1L, true, true, true);
    }

    @Test
    void getAllProducts_asOwnerWithIncludeInactiveFalse() {
        Authentication ownerAuth = new UsernamePasswordAuthenticationToken(
                "owner@test.com", null, List.of(new SimpleGrantedAuthority("ROLE_OWNER"))
        );
        when(productService.findAll(null, null, false, false, true)).thenReturn(List.of());

        ResponseEntity<List<ProductResponse>> response =
                productController.getAllProducts(null, null, false, false, ownerAuth);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
        verify(productService).findAll(null, null, false, false, true);
    }

    @Test
    void getAllProducts_asSellerForcesIncludeInactiveFalse() {
        Authentication sellerAuth = new UsernamePasswordAuthenticationToken(
                "seller@test.com", null, List.of(new SimpleGrantedAuthority("ROLE_SELLER"))
        );
        when(productService.findAll(null, null, false, false, false)).thenReturn(List.of());

        ResponseEntity<List<ProductResponse>> response =
                productController.getAllProducts(null, null, false, true, sellerAuth);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(productService).findAll(null, null, false, false, false);
    }

    @Test
    void getAllProducts_whenAuthenticationIsNull_treatsAsNonOwner() {
        when(productService.findAll(null, null, false, false, false)).thenReturn(List.of());

        ResponseEntity<List<ProductResponse>> response =
                productController.getAllProducts(null, null, false, true, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        verify(productService).findAll(null, null, false, false, false);
    }

    @Test
    void updateProduct() {
        ProductRequest req = new ProductRequest(
                1L, "Guayusa", "Desc", "SKU-1",
                new BigDecimal("1.10"), new BigDecimal("1.50"), 15, 2, "Litros"
        );
        ProductResponse expected = sampleResponse();
        when(productService.update(1L, req)).thenReturn(expected);

        ResponseEntity<ProductResponse> response = productController.updateProduct(1L, req);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(expected);
        verify(productService).update(1L, req);
    }

    @Test
    void updateStatus() {
        UpdateProductStatusRequest req = new UpdateProductStatusRequest(false);
        ProductResponse expected = sampleResponse();
        when(productService.updateStatus(1L, req)).thenReturn(expected);

        ResponseEntity<ProductResponse> response = productController.updateStatus(1L, req);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(expected);
        verify(productService).updateStatus(1L, req);
    }

    private ProductResponse sampleResponse() {
        Instant now = Instant.now();
        return new ProductResponse(
                1L, 1L, "Bebidas", "Guayusa", "Desc", "SKU-1",
                new BigDecimal("1.10"), new BigDecimal("1.25"), 10, 1, false,
                "Litros", null, true, now, now
        );
    }
}
