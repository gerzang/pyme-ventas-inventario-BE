package com.pyme.backend.controller;

import com.pyme.backend.dto.request.InventoryAdjustmentRequest;
import com.pyme.backend.dto.response.InventoryMovementResponse;
import com.pyme.backend.service.InventoryService;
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
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/adjustments")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<InventoryMovementResponse> adjustments(
            @Valid @RequestBody InventoryAdjustmentRequest req,
            Authentication authentication) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inventoryService.registerAdjustment(req, authentication.getName()));

    }

    @GetMapping("/movements")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<List<InventoryMovementResponse>> movements(
            @RequestParam(required = false)
            Long productId,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to) {
        List<InventoryMovementResponse> result = inventoryService.findMovements(productId, from, to);
        return ResponseEntity.ok(result);
    }
}
