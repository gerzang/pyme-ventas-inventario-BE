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
import com.pyme.backend.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse registerOwner(RegisterOwnerRequest req) {
        if (userRepository.existsByRole(Role.OWNER)) {
            throw new DuplicateResourceException("Ya existe un dueño registrado en el sistema.");
        }

        String email = req.email().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Ya existe un usuario con ese email.");
        }

        User user = User.builder()
                .name(req.name())
                .email(email)
                .passwordHash(passwordEncoder.encode(req.password()))
                .role(Role.OWNER)
                .build();

        User saved = userRepository.save(user);

        String token = jwtService.generateToken(saved);

        return new AuthResponse(token,
                "Bearer",
                jwtService.getExpirationMs(),
                saved.getName(),
                saved.getRole());
    }

    public AuthResponse login(LoginRequest req) {
        String email = req.email().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, req.password())
        );

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado."));

        String token = jwtService.generateToken(user);

        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpirationMs(),
                user.getName(),
                user.getRole());
    }

    @Transactional
    public UserResponse createSeller(CreateSellerRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Usuario ya existente");
        }

        User user = User.builder()
                .name(req.name())
                .email(email)
                .passwordHash(passwordEncoder.encode(req.password()))
                .role(Role.SELLER)
                .build();

        User saved = userRepository.save(user);

        return toUserResponse(saved);
    }


    @Transactional
    public UserResponse updateSellerStatus(Long id, UpdateUserStatusRequest req) {
        User user = userRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException("Vendedor no encontrado."));

        if (user.getRole() != Role.SELLER) {
            throw new BusinessRuleException("Solo se puede cambiar el estado de cuentas de vendedores.");
        }
        user.setActive(req.active());
        User updated = userRepository.save(user);
        return toUserResponse(updated);
    }

    private UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getActive(),
                user.getCreatedAt()
        );
    }

}
