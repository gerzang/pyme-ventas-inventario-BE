package com.pyme.backend.controller;

import com.pyme.backend.dto.request.CreateSellerRequest;
import com.pyme.backend.dto.request.LoginRequest;
import com.pyme.backend.dto.request.RegisterOwnerRequest;
import com.pyme.backend.dto.request.UpdateUserStatusRequest;
import com.pyme.backend.dto.response.AuthResponse;
import com.pyme.backend.dto.response.UserResponse;
import com.pyme.backend.entity.Role;
import com.pyme.backend.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    void registerOwner() {
        RegisterOwnerRequest req = new RegisterOwnerRequest("Ana", "ana@pyme.com", "123456");
        AuthResponse expected = new AuthResponse("jwt-tok", "Bearer", 3600000L, "Ana", Role.OWNER);
        when(authService.registerOwner(req)).thenReturn(expected);

        ResponseEntity<AuthResponse> response = authController.registerOwner(req);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().accessToken()).isEqualTo("jwt-tok");
        assertThat(response.getBody().tokenType()).isEqualTo("Bearer");
        assertThat(response.getBody().expiresIn()).isEqualTo(3600000L);
        assertThat(response.getBody().name()).isEqualTo("Ana");
        assertThat(response.getBody().role()).isEqualTo(Role.OWNER);
        verify(authService).registerOwner(req);
    }

    @Test
    void login() {
        LoginRequest req = new LoginRequest("ana@pyme.com", "123456");
        AuthResponse expected = new AuthResponse("jwt-tok", "Bearer", 3600000L, "Ana", Role.OWNER);
        when(authService.login(req)).thenReturn(expected);

        ResponseEntity<AuthResponse> response = authController.login(req);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(expected);
        verify(authService).login(req);
    }

    @Test
    void registerSeller() {
        Instant now = Instant.now();
        CreateSellerRequest req = new CreateSellerRequest("Luis", "luis@pyme.com", "123456");
        UserResponse expected = new UserResponse(2L, "Luis", "luis@pyme.com", Role.SELLER, true, now);
        when(authService.createSeller(req)).thenReturn(expected);

        ResponseEntity<UserResponse> response = authController.registerSeller(req);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isEqualTo(2L);
        assertThat(response.getBody().name()).isEqualTo("Luis");
        assertThat(response.getBody().email()).isEqualTo("luis@pyme.com");
        assertThat(response.getBody().role()).isEqualTo(Role.SELLER);
        assertThat(response.getBody().active()).isTrue();
        assertThat(response.getBody().createdAt()).isEqualTo(now);
        verify(authService).createSeller(req);
    }

    @Test
    void updateSeller() {
        UpdateUserStatusRequest req = new UpdateUserStatusRequest(false);
        UserResponse expected = new UserResponse(2L, "Luis", "luis@pyme.com", Role.SELLER, false, Instant.now());
        when(authService.updateSellerStatus(2L, req)).thenReturn(expected);

        ResponseEntity<UserResponse> response = authController.updateSeller(2L, req);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(expected);
        verify(authService).updateSellerStatus(2L, req);
    }
}
