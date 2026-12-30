package com.pyme.backend.service;

import com.pyme.backend.dto.request.CreateSaleRequest;
import com.pyme.backend.dto.request.SaleItemRequest;
import com.pyme.backend.dto.response.SaleResponse;
import com.pyme.backend.entity.*;
import com.pyme.backend.mapper.SaleMapper;
import com.pyme.backend.repository.IProductRepository;
import com.pyme.backend.repository.ISaleRepository;
import com.pyme.backend.repository.IUserRepository;
import com.pyme.backend.shared.exception.BusinessRuleException;
import com.pyme.backend.shared.exception.InsufficientStockException;
import com.pyme.backend.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SaleService {

    private final ISaleRepository saleRepository;
    private final IProductRepository productRepository;
    private final IUserRepository userRepository;
    private final InventoryService inventoryService;
    private final SaleMapper saleMapper;

    @Transactional
    public SaleResponse createSale(CreateSaleRequest req, String userEmail) {

        User seller = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + userEmail));

        Sale sale = Sale.builder()
                .customerId(req.customerId())
                .user(seller)
                .paymentMethod(req.paymentMethod().trim())
                .status(SaleStatus.COMPLETED)
                .discountAmount(BigDecimal.ZERO)
                .build();

        BigDecimal subtotal = BigDecimal.ZERO;
        for (SaleItemRequest itemReq : req.items()) {
            Product product = findProduct(itemReq.productId());
            validateProductIsActive(product);

            int previousStock = product.getStock();
            int quantity = itemReq.quantity();

            validateProductStock(previousStock, quantity, product);

            int newStock = previousStock - quantity;
            product.setStock(newStock);
            productRepository.save(product);


            SaleItem item = buildSaleItem(product, quantity);
            sale.addItem(item);
            subtotal = subtotal.add(item.getLineTotal());

            inventoryService.recordMovement(
                    product, seller, MovementType.OUT_SALE,
                    -quantity, previousStock, newStock, "Salida por venta"
            );

        }

        sale.setSubtotal(subtotal);
        sale.setTotal(subtotal.subtract(sale.getDiscountAmount()));

        Sale saved = saleRepository.save(sale);
        return saleMapper.toResponse(saved);


    }

    @Transactional(readOnly = true)
    public List<SaleResponse> findSales(Instant from, Instant to, Long customerId, SaleStatus status) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new BusinessRuleException("La fecha inicial (from) no puede ser mayor a la fecha final (to).");
        }

        List<Sale> sales = saleRepository.findAllWithDetails();

        return sales.stream()
                .filter(s -> matchesFrom(s, from))
                .filter(s -> matchesTo(s, to))
                .filter(s -> matchesCustomer(s, customerId))
                .filter(s -> matchesStatus(s, status))
                .map(saleMapper::toResponse).toList();


    }

    @Transactional
    public SaleResponse cancelSale(Long id, String userEmail) {
        Sale sale = saleRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con id: " + id));

        if (sale.getStatus() == SaleStatus.CANCELLED) {
            throw new BusinessRuleException("La venta ya se encuentra anulada.");
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + userEmail));

        for (SaleItem item : sale.getItems()) {
            Product product = item.getProduct();
            int previousStock = product.getStock();
            int quantity = item.getQuantity();
            int newStock = previousStock + quantity;

            product.setStock(newStock);
            productRepository.save(product);

            inventoryService.recordMovement(
                    product, user, MovementType.RETURN,
                    quantity, previousStock, newStock, "Anulación de venta #" + sale.getId()
            );
        }

        sale.setStatus(SaleStatus.CANCELLED);
        Sale saved = saleRepository.save(sale);
        return saleMapper.toResponse(saved);
    }

    private Product findProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException
                        ("Producto no encontrado con id: " + productId));
    }

    private void validateProductIsActive(Product product) {
        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new BusinessRuleException("El producto no está activo para la venta: " + product.getName());
        }
    }

    private void validateProductStock(int previousStock, int quantity, Product product) {
        if (previousStock < quantity) {
            throw new InsufficientStockException(
                    "Stock insuficiente para " + product.getName() + ". Disponible: " + previousStock
            );
        }
    }

    private BigDecimal calculateLineTotal(Product product, int quantity) {
        BigDecimal unitPrice = product.getSalePrice();
        return unitPrice.multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP);

    }

    private SaleItem buildSaleItem(Product product, int quantity) {
        BigDecimal unitPrice = product.getSalePrice();

        return SaleItem.builder()
                .product(product)
                .quantity(quantity)
                .unitPriceSnapshot(unitPrice)
                .unitCostSnapshot(product.getCostPrice())
                .lineTotal(calculateLineTotal(product, quantity))
                .build();
    }

    private boolean matchesFrom(Sale s, Instant from) {
        if (from == null) {
            return true;
        } else {
            return !s.getCreatedAt().isBefore(from);
        }
    }

    private boolean matchesTo(Sale s, Instant to) {
        if (to == null) {
            return true;
        } else {
            return !s.getCreatedAt().isAfter(to);
        }
    }

    private boolean matchesCustomer(Sale s, Long customerId) {
        if (customerId == null) {
            return true;
        } else {
            return customerId.equals(s.getCustomerId());
        }
    }

    private boolean matchesStatus(Sale s, SaleStatus status) {
        if (status == null) {
            return true;
        } else {
            return status == s.getStatus();
        }
    }
}
