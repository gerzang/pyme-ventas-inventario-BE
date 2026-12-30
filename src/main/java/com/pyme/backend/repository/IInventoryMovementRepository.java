package com.pyme.backend.repository;

import com.pyme.backend.entity.InventoryMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface IInventoryMovementRepository extends JpaRepository<InventoryMovement, Long> {
    @Query("SELECT m FROM InventoryMovement m JOIN FETCH m.product JOIN FETCH m.user ORDER BY m.createdAt DESC, m.id DESC")
    List<InventoryMovement> findAllWithProductAndUser();
}
