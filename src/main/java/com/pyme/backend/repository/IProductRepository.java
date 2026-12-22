package com.pyme.backend.repository;

import com.pyme.backend.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface IProductRepository extends JpaRepository<Product, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsBySkuIgnoreCase(String sku);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    boolean existsBySkuIgnoreCaseAndIdNot(String sku, Long id);

    List<Product> findByActiveTrueOrderByNameAsc();

    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.category ORDER BY p.name ASC")
    List<Product> findAllWithCategory();
}
