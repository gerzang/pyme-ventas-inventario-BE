package com.pyme.backend.controller;

import com.pyme.backend.dto.request.CreateSaleRequest;
import com.pyme.backend.dto.response.SaleResponse;
import com.pyme.backend.entity.SaleStatus;
import com.pyme.backend.service.SaleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/sales")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'SELLER')")
    public ResponseEntity<SaleResponse> registerSale(
            @Valid @RequestBody CreateSaleRequest req,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(saleService.createSale(req, authentication.getName()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'SELLER')")
    public ResponseEntity<List<SaleResponse>> getSales(
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) SaleStatus status
    ) {

        return ResponseEntity.ok(saleService.findSales(from, to, customerId, status));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<SaleResponse> cancelSale(
            @PathVariable Long id, Authentication authentication
    ){
        return  ResponseEntity.ok(saleService.cancelSale(id, authentication.getName()));
    }
}
