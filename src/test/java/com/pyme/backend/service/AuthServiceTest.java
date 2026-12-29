package com.pyme.backend.service;

import com.pyme.backend.dto.request.CreateSellerRequest;
import com.pyme.backend.dto.request.LoginRequest;
import com.pyme.backend.dto.request.RegisterOwnerRequest;
import com.pyme.backend.dto.request.UpdateUserStatusRequest;
import com.pyme.backend.dto.response.AuthResponse;
import com.pyme.backend.dto.response.UserResponse;
import com.pyme.backend.entity.Role;
import com.pyme.backend.entity.User;
import com.pyme.backend.repository.IUserRepository;
import com.pyme.backend.security.JwtService;
import com.pyme.backend.shared.exception.BusinessRuleException;
import com.pyme.backend.shared.exception.DuplicateResourceException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private IUserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerOwner_whenOwnerAlreadyExists_throwsDuplicateResourceException() {
        // Arrange
        RegisterOwnerRequest req = new RegisterOwnerRequest("Ana", "ana@pyme.com", "123456");
        when(userRepository.existsByRole(Role.OWNER)).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> authService.registerOwner(req))
                .isInstanceOf(DuplicateResourceException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void registerOwner() {
        // Arrange
        RegisterOwnerRequest req = new RegisterOwnerRequest("Ana", "ana@pyme.com", "123456");
        User savedUser = User.builder().id(1L).name("Ana").email("ana@pyme.com").role(Role.OWNER).build();

        when(userRepository.existsByRole(Role.OWNER)).thenReturn(false);
        when(userRepository.existsByEmail("ana@pyme.com")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("hashed-pw");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtService.generateToken(savedUser)).thenReturn("fake-jwt");
        when(jwtService.getExpirationMs()).thenReturn(3600000L);

        //Act

        AuthResponse result = authService.registerOwner(req);

        //Assert
        assertThat(result.accessToken()).isEqualTo("fake-jwt");
        assertThat(result.tokenType()).isEqualTo("Bearer");
        assertThat(result.role()).isEqualTo(Role.OWNER);
    }


    @Test
    void login() {

        //Arrange
        LoginRequest req = new LoginRequest("owner@test.com", "123456");
        User user = User.builder().id(1L).name("Ana").email("owner@test.com").role(Role.OWNER).build();

        when(userRepository.findByEmail("owner@test.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("fake-jwt");
        when(jwtService.getExpirationMs()).thenReturn(3600000L);

        //Act
        AuthResponse result = authService.login(req);

        //Assert
        assertThat(result.accessToken()).isEqualTo("fake-jwt");
        verify(authenticationManager).authenticate(any());

    }

    @Test
    void createSeller() {
        //Arrange
        CreateSellerRequest req = new CreateSellerRequest("Luis", "luis@pyme.com", "123456");

        when(userRepository.existsByEmail("luis@pyme.com")).thenReturn(true);

        //Act & Arrange

        assertThatThrownBy(() -> authService.createSeller(req)).isInstanceOf(DuplicateResourceException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void updateSellerStatus() {
        //Arrange
        User owner = User.builder().id(1L).role(Role.OWNER).active(true).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));

        //Act & Assert
        assertThatThrownBy(() -> authService.updateSellerStatus(
                1L,
                new UpdateUserStatusRequest(false))).
                isInstanceOf(BusinessRuleException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void registerOwner_whenEmailAlreadyExists_throwsDuplicateResourceException() {
        //Arrange
        RegisterOwnerRequest req = new RegisterOwnerRequest("Ana", "ana@pyme.com", "123456");
        when(userRepository.existsByRole(Role.OWNER)).thenReturn(false);
        when(userRepository.existsByEmail("ana@pyme.com")).thenReturn(true);

        //Act & Assert
        assertThatThrownBy(() -> authService.registerOwner(req)).isInstanceOf(DuplicateResourceException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void createSeller_whenEmailIsNew_returnsUserResponse() {

        //Arrange

        CreateSellerRequest req = new CreateSellerRequest("Luis", "luis@pyme.com", "123456");
        User savedSeller = User.builder()
                .id(2L).name("Luis").email("luis@pyme.com")
                .role(Role.SELLER).active(true).createdAt(Instant.now())
                .build();

        when(userRepository.existsByEmail("luis@pyme.com")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("hashed-pw");
        when(userRepository.save(any(User.class))).thenReturn(savedSeller);

        //Act

        UserResponse result = authService.createSeller(req);

        //Assert
        assertThat(result.id()).isEqualTo(2L);
        assertThat(result.email()).isEqualTo("luis@pyme.com");
        assertThat(result.role()).isEqualTo(Role.SELLER);
    }


    @Test
    void updateSellerStatus_whenUserIsSeller_updatesStatus() {
        //Arrange
        User seller = User.builder()
                .id(2L).name("Luis").email("luis@pyme.com")
                .role(Role.SELLER).active(true).createdAt(Instant.now())
                .build();

        when(userRepository.findById(2L)).thenReturn(Optional.of(seller));
        when(userRepository.save(seller)).thenReturn(seller);

        //Act
        UserResponse result = authService.updateSellerStatus(2L, new UpdateUserStatusRequest(false));

        //Assert
        assertThat(result.active()).isFalse();
        verify(userRepository).save(seller);
    }
}