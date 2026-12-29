package com.pyme.backend.controller;

import com.pyme.backend.dto.request.ProductRequest;
import com.pyme.backend.dto.request.UpdateProductStatusRequest;
import com.pyme.backend.dto.response.ProductResponse;
import com.pyme.backend.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest req) {

        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(req));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'SELLER')")
    public ResponseEntity<List<ProductResponse>> getAllProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "false") boolean lowStock,
            @RequestParam(defaultValue = "false") boolean includeInactive,
            Authentication authentication
    ) {
        boolean isOwnerUser = isOwner(authentication);
        boolean effectiveIncludeInactive = isOwnerUser && includeInactive;

        List<ProductResponse> result = productService.findAll(
                search, categoryId, lowStock, effectiveIncludeInactive, isOwnerUser);

        return ResponseEntity.ok(result);

    }


    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest req) {
        ProductResponse result = productService.update(id, req);

        return ResponseEntity.ok(result);

    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ProductResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProductStatusRequest req
    ) {
        ProductResponse result = productService.updateStatus(id, req);
        return ResponseEntity.ok(result);
    }

    private boolean isOwner(Authentication authentication) {
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(auth -> "ROLE_OWNER".equals(auth.getAuthority()));
    }


}
