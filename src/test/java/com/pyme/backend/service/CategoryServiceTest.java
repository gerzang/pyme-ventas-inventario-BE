package com.pyme.backend.service;

import com.pyme.backend.dto.request.CategoryRequest;
import com.pyme.backend.dto.response.CategoryResponse;
import com.pyme.backend.entity.Category;
import com.pyme.backend.mapper.CategoryMapper;
import com.pyme.backend.repository.ICategoryRepository;
import com.pyme.backend.shared.exception.DuplicateResourceException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock private ICategoryRepository categoryRepository;
    @Mock private CategoryMapper categoryMapper;

    @InjectMocks private  CategoryService categoryService;

    @Test
    void create() {

        //Arrange

        Instant now = Instant.now();
        CategoryRequest req = new CategoryRequest("Bebidas", "Agua de guayusa");
        Category savedCat = Category.builder()
                .id(1L)
                .name("Bebidas")
                .description("Agua de guayusa")
                .active(true)
                .createdAt(now)
                .build();
        CategoryResponse expected = new CategoryResponse(
                1L,
                "Bebidas",
                "Agua de guayusa",
                true, now);

        when(categoryRepository.existsByNameIgnoreCase("Bebidas")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(savedCat);
        when(categoryMapper.toResponse(savedCat)).thenReturn(expected);

        //Act
        CategoryResponse result = categoryService.create(req);

        //Assert
        assertThat(result.name()).isEqualTo("Bebidas");
    }

    @Test
    void findAll() {
        //Arrange

        Category category = Category.builder()
                .id(1L)
                .name("Bebidas")
                .active(true)
                .build();

        CategoryResponse response = new CategoryResponse(
                1L,
                "Bebidas",
                null, true,
                Instant.now());

        when(categoryRepository.findByActiveTrueOrderByNameAsc()).thenReturn(List.of(category));
        when(categoryMapper.toResponse(category)).thenReturn(response);

        //Act
        List<CategoryResponse> result = categoryService.findAll(false);

        //Assert
        assertThat(result).hasSize(1);
        verify(categoryRepository).findByActiveTrueOrderByNameAsc();

    }

    @Test
    void create_whenDuplicateName() {
        //Arrange

        CategoryRequest req = new CategoryRequest("Bebidas", "Agua de guayusa");

        when(categoryRepository.existsByNameIgnoreCase("Bebidas")).thenReturn(true);

        assertThatThrownBy(() -> categoryService.create(req)).isInstanceOf(DuplicateResourceException.class);
        verify(categoryRepository, never()).save(any());


    }

    @Test
    void findAll_whenIncludeInactiveIsTrue () {
        //Arrange

        Category category = Category.builder()
                .id(1L)
                .name("Bebidas")
                .active(true)
                .build();

        CategoryResponse response = new CategoryResponse(
                1L,
                "Bebidas",
                null, true,
                Instant.now());

        when(categoryRepository.findAllByOrderByNameAsc()).thenReturn(List.of(category));
        when(categoryMapper.toResponse(category)).thenReturn(response);

        //Act

        List<CategoryResponse> result = categoryService.findAll(true);

        //Assert

        assertThat(result).hasSize(1);
        verify(categoryRepository).findAllByOrderByNameAsc();

    }

}