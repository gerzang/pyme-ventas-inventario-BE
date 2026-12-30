package com.pyme.backend.repository;

import com.pyme.backend.entity.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ISaleRepository extends JpaRepository<Sale, Long> {
    @Query("SELECT DISTINCT s FROM Sale s JOIN FETCH s.user LEFT JOIN FETCH s.items i LEFT JOIN FETCH i.product ORDER BY s.createdAt DESC, s.id DESC")
    List<Sale> findAllWithDetails();

    @Query("SELECT DISTINCT s FROM Sale s JOIN FETCH s.user LEFT JOIN FETCH s.items i LEFT JOIN FETCH i.product WHERE s.id = :id")
    Optional<Sale> findByIdWithDetails(@Param("id") Long id);
}
