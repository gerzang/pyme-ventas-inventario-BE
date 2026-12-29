package com.pyme.backend.controller;

import com.pyme.backend.dto.request.CategoryRequest;
import com.pyme.backend.dto.response.CategoryResponse;
import com.pyme.backend.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private CategoryController categoryController;

    @Test
    void createCategory() {
        Instant now = Instant.now();
        CategoryRequest req = new CategoryRequest("Bebidas", "Agua de guayusa");
        CategoryResponse expected = new CategoryResponse(1L, "Bebidas", "Agua de guayusa", true, now);
        when(categoryService.create(req)).thenReturn(expected);

        ResponseEntity<CategoryResponse> response = categoryController.createCategory(req);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isEqualTo(1L);
        assertThat(response.getBody().name()).isEqualTo("Bebidas");
        assertThat(response.getBody().description()).isEqualTo("Agua de guayusa");
        assertThat(response.getBody().active()).isTrue();
        assertThat(response.getBody().createdAt()).isEqualTo(now);
        verify(categoryService).create(req);
    }

    @Test
    void getAllCategories() {
        CategoryResponse item = new CategoryResponse(1L, "Bebidas", null, true, Instant.now());
        when(categoryService.findAll(true)).thenReturn(List.of(item));

        ResponseEntity<List<CategoryResponse>> response = categoryController.getAllCategories(true);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
        verify(categoryService).findAll(true);
    }
}
