package com.pyme.backend.controller;

import com.pyme.backend.dto.request.CategoryRequest;
import com.pyme.backend.dto.response.CategoryResponse;
import com.pyme.backend.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.create(request));
    }
    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'SELLER')")
    public  ResponseEntity<List<CategoryResponse>> getAllCategories(   @RequestParam(defaultValue = "false") boolean includeInactive) {
        return ResponseEntity.ok(categoryService.findAll(includeInactive));
    }
}
