package com.pyme.backend.service;

import com.pyme.backend.dto.request.RegisterOwnerRequest;
import com.pyme.backend.dto.response.AuthResponse;
import com.pyme.backend.entity.Role;
import com.pyme.backend.entity.User;
import com.pyme.backend.repository.IUserRepository;
import com.pyme.backend.security.JwtService;
import com.pyme.backend.shared.exception.DuplicateResourceException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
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
                .email(req.email())
                .passwordHash(passwordEncoder.encode(req.password()))
                .role(Role.OWNER)
                .build();

        User saved = userRepository.save(user);

        String token = jwtService.generateToken(user);

        return new AuthResponse(token,
                "Bearer",
                jwtService.getExpirationMs(),
                saved.getName(),
                saved.getRole());
    }

}
