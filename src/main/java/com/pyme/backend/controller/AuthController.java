package com.pyme.backend.controller;

import com.pyme.backend.dto.request.CreateSellerRequest;
import com.pyme.backend.dto.request.LoginRequest;
import com.pyme.backend.dto.request.RegisterOwnerRequest;
import com.pyme.backend.dto.request.UpdateUserStatusRequest;
import com.pyme.backend.dto.response.AuthResponse;
import com.pyme.backend.dto.response.UserResponse;
import com.pyme.backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register-owner")
    public ResponseEntity<AuthResponse> registerOwner(@Valid @RequestBody RegisterOwnerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerOwner(request));
    }
    @PostMapping("/login")
    public  ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return  ResponseEntity.ok(authService.login(request));
    }
    @PostMapping("/sellers")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<UserResponse> registerSeller(@Valid @RequestBody CreateSellerRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.createSeller(request));
    }

    @PatchMapping("/sellers/{id}/status")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<UserResponse> updateSeller(@PathVariable Long id,
                                                     @Valid @RequestBody UpdateUserStatusRequest request) {
        return ResponseEntity.status(HttpStatus.OK).body(authService.updateSellerStatus(id, request));
    }
}
