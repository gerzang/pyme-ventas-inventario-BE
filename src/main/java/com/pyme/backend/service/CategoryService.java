package com.pyme.backend.service;

import com.pyme.backend.dto.request.CategoryRequest;
import com.pyme.backend.dto.response.CategoryResponse;
import com.pyme.backend.entity.Category;
import com.pyme.backend.mapper.CategoryMapper;
import com.pyme.backend.repository.ICategoryRepository;
import com.pyme.backend.shared.exception.DuplicateResourceException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final ICategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;


    @Transactional
    public CategoryResponse create(CategoryRequest request) {

        String name = request.name().trim();

        if(categoryRepository.existsByNameIgnoreCase(name)){
            throw new DuplicateResourceException("Ya existe una categoría con el nombre: " + name);
        }

        Category category = Category.builder()
                .name(name)
                .description(request.description())
                .build();
        Category saved = categoryRepository.save(category);

        return  categoryMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll(boolean includeInactive){

        List<Category> res = includeInactive
                ? categoryRepository.findAllByOrderByNameAsc()
                : categoryRepository.findByActiveTrueOrderByNameAsc();
        return res.stream().map(categoryMapper::toResponse).toList();

    }
}