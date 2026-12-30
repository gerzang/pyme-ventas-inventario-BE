package com.pyme.backend.service;

import com.pyme.backend.dto.request.InventoryAdjustmentRequest;
import com.pyme.backend.dto.response.InventoryMovementResponse;
import com.pyme.backend.entity.InventoryMovement;
import com.pyme.backend.entity.MovementType;
import com.pyme.backend.entity.Product;
import com.pyme.backend.entity.User;
import com.pyme.backend.mapper.InventoryMovementMapper;
import com.pyme.backend.repository.IInventoryMovementRepository;
import com.pyme.backend.repository.IProductRepository;
import com.pyme.backend.repository.IUserRepository;
import com.pyme.backend.shared.exception.BusinessRuleException;
import com.pyme.backend.shared.exception.InsufficientStockException;
import com.pyme.backend.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final IInventoryMovementRepository movementRepository;
    private final IProductRepository productRepository;
    private final IUserRepository userRepository;
    private final InventoryMovementMapper movementMapper;

    @Transactional
    public InventoryMovementResponse registerAdjustment(InventoryAdjustmentRequest req, String userEmail) {

        if (req.type() != MovementType.IN && req.type() != MovementType.ADJUSTMENT) {
            throw new BusinessRuleException("Solo se permiten ajustes manuales de tipo IN o ADJUSTMENT.");
        }

        if (req.type() == MovementType.IN && req.quantity() <= 0) {
            throw new BusinessRuleException("En una reposición (IN), la cantidad debe ser mayor a 0.");
        }

        if (req.type() == MovementType.ADJUSTMENT && req.quantity() == 0) {
            throw new BusinessRuleException("La cantidad de ajuste no puede ser 0.");
        }

        Product product = productRepository.findById(req.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: "
                        + req.productId()));

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + userEmail));

        int previousStock = product.getStock();
        int newStock = previousStock + req.quantity();

        if (newStock < 0) {
            throw new InsufficientStockException("Stock insuficiente para aplicar el ajuste. Stock actual: "
                    + previousStock);
        }

        product.setStock(newStock);
        productRepository.save(product);

        InventoryMovement saved = recordMovement(product, user, req.type(),
                req.quantity(), previousStock, newStock, req.reason());

        return movementMapper.toResponse(saved);

    }

    @Transactional
    public InventoryMovement recordMovement(Product product,
                                            User user,
                                            MovementType type,
                                            int quantity,
                                            int previousStock,
                                            int newStock,
                                            String reason) {
        InventoryMovement movement = InventoryMovement.builder()
                .product(product)
                .user(user)
                .type(type)
                .quantity(quantity)
                .previousStock(previousStock)
                .newStock(newStock)
                .reason(reason)
                .build();

        return movementRepository.save(movement);
    }

    @Transactional(readOnly = true)
    public List<InventoryMovementResponse> findMovements(
            Long productId,
            Instant from,
            Instant to) {

        if (from != null && to != null && from.isAfter(to)) {
            throw new BusinessRuleException("La fecha inicial (from) no puede ser mayor a la fecha final (to).");
        }

        List<InventoryMovement> movements = movementRepository.findAllWithProductAndUser();

        return movements.stream()
                .filter(m -> matchesProduct(m, productId))
                .filter(m -> matchesFrom(m, from))
                .filter(m -> matchesTo(m, to))
                .map(movementMapper::toResponse).toList();
    }

    private boolean matchesProduct(InventoryMovement m, Long productId) {
        if (productId == null) {
            return true;
        } else {
            return productId.equals(m.getProduct().getId());
        }
    }

    private boolean matchesFrom(InventoryMovement m, Instant from) {
        if (from == null) {
            return true;
        } else {
            return !m.getCreatedAt().isBefore(from);
        }
    }

    private boolean matchesTo(InventoryMovement m, Instant to) {
        if (to == null) {
            return true;
        } else {
            return !m.getCreatedAt().isAfter(to);
        }
    }
}
