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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final IProductRepository productRepository;
    private final ICategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    private String normalizeSKU(String sku) {
        if (sku == null || sku.isBlank()) {
            return null;
        }
        return sku.trim();
    }

    private Category resolveCategory(Long categoryId) {
        if (categoryId == null) {
            return null;
        }

        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con id: " + categoryId));
    }

    @Transactional
    public ProductResponse create(ProductRequest req) {

        String name = req.name().trim();

        if (productRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Ya existe un producto con el nombre: " + name);
        }

        String sku = normalizeSKU(req.sku());

        if (sku != null && productRepository.existsBySkuIgnoreCase(sku)) {
            throw new DuplicateResourceException("Ya existe un producto con el SKU: " + sku);

        }

        Category category = resolveCategory(req.categoryId());

        int minStock = (req.minStock() != null) ? req.minStock() : 0;

        Product product = Product.builder()
                .name(name)
                .sku(sku)
                .category(category)
                .minStock(minStock)
                .description(req.description())
                .costPrice(req.costPrice())
                .salePrice(req.salePrice())
                .stock(req.stock())
                .unitType(req.unitType())
                .build();

        Product saved = productRepository.save(product);

        return productMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll(String search,
                                         Long categoryId,
                                         boolean lowStockOnly,
                                         boolean includeInactive,
                                         boolean isOwner) {

        List<Product> products = productRepository.findAllWithCategory();

        String term = (search == null || search.isBlank()) ? null : search.trim().toLowerCase();

        return products.stream()
                .filter(p -> matchesActive(p, includeInactive))
                .filter(p -> matchesCategory(p, categoryId))
                .filter(p -> matchesLowStock(p, lowStockOnly))
                .filter(p -> matchesSearch(p, term))
                .map(p -> mapByRole(p, isOwner))
                .toList();
    }


    @Transactional
    public ProductResponse update(Long id, ProductRequest req) {

        Product product = productRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Producto no encontrado con id: " + id));

        String name = req.name().trim();

        if (productRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateResourceException("Ya existe un producto con el nombre: " + name);
        }

        String sku = normalizeSKU(req.sku());

        if (sku != null && productRepository.existsBySkuIgnoreCaseAndIdNot(sku, id)) {
            throw new DuplicateResourceException("Ya existe un producto con ese SKU: " + sku);
        }

        Category category = resolveCategory(req.categoryId());

        int minStock = (req.minStock() != null) ? req.minStock() : 0;

        product.setCategory(category);
        product.setName(name);
        product.setSku(sku);
        product.setDescription(req.description());
        product.setCostPrice(req.costPrice());
        product.setSalePrice(req.salePrice());
        product.setStock(req.stock());
        product.setMinStock(minStock);
        product.setUnitType(req.unitType());

        Product updated = productRepository.save(product);

        return productMapper.toResponse(updated);

    }

    @Transactional
    public ProductResponse updateStatus(Long id, UpdateProductStatusRequest req) {
        Product product = productRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Producto no encontrado con id: " + id));

        product.setActive(req.active());

        Product updated = productRepository.save(product);

        return productMapper.toResponse(updated);
    }

    private boolean matchesActive(Product product, boolean includeInactive) {
        if (includeInactive) {
            return true;
        }
        return Boolean.TRUE.equals(product.getActive());
    }

    private boolean matchesSearch(Product product, String term) {
        if (term == null) {
            return true;
        }
        boolean matchesName = product.getName().toLowerCase().contains(term);
        boolean matchesSku = product.getSku() != null && product.getSku().toLowerCase().contains(term);
        return matchesName || matchesSku;
    }

    private boolean matchesCategory(Product product, Long categoryId) {
        if (categoryId == null) {
            return true;
        }
        return product.getCategory() != null && categoryId.equals(product.getCategory().getId());
    }

    private boolean matchesLowStock(Product product, boolean lowStockOnly) {
        if (!lowStockOnly) {
            return true;
        }

        return product.getStock() != null && product.getMinStock() != null && product.getStock() <= product.getMinStock();
    }

    private ProductResponse mapByRole(Product product, boolean isOwner) {
        if (isOwner) {
            return productMapper.toResponse(product);
        }
        return productMapper.toSellerResponse(product);

    }
}
