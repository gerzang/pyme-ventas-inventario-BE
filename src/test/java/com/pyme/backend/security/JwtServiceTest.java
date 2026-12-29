package com.pyme.backend.security;

import com.pyme.backend.entity.Role;
import com.pyme.backend.entity.User;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class JwtServiceTest {

    private static final String TEST_SECRET =
            "Y2FtYmlhLWVzdGUtc2VjcmV0by1wb3ItdW5vLXNlZ3Vyby1kZS1hbC1tZW5vcy0zMi1ieXRlcw==";

    private JwtService jwtService;
    @BeforeEach
    void setUp(){
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "jwtSecret", TEST_SECRET);
        ReflectionTestUtils.setField(jwtService, "expirationMs", 3600000L);
    }

    @Test
    void generateToken() {
        //Arrange
        User user = User.builder()
                .id(1L)
                .name("test")
                .email("ana@test.com")
                .role(Role.OWNER)
                .build();
        // Act
        String token = jwtService.generateToken(user);

        //Assert
        assertThat(token).isNotBlank();
    }

    @Test
    void extractUsername_returnsUserEmail() {
        //Arrange
        User user = User.builder()
                .id(1L)
                .name("Ana")
                .email("ana@pyme.com")
                .role(Role.OWNER)
                .build();
        // Act
        String token = jwtService.generateToken(user);
        String username = jwtService.extractUsername(token);

        //Assert
        assertThat(token).isNotBlank();
        assertThat(username).isEqualTo("ana@pyme.com");
    }

    @Test
    void isTokenValid_withMatchingUser_returnsTrue() {
        // Arrange
        User user = User.builder()
                .id(1L)
                .name("Ana")
                .email("ana@pyme.com")
                .role(Role.OWNER)
                .build();

        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername("ana@pyme.com")
                .password("x")
                .roles("OWNER")
                .build();

        // Act
        String token = jwtService.generateToken(user);
        boolean valid = jwtService.isTokenValid(token, userDetails);

        //Arrange
        assertThat(valid).isTrue();
    }

    @Test
    void isTokenValid_withDifferentUser_returnsFalse(){
        // Arrange
        User user = User.builder()
                .id(1L)
                .name("Ana")
                .email("ana@pyme.com")
                .role(Role.OWNER)
                .build();

        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername("otro@pyme.com")
                .password("x")
                .roles("OWNER")
                .build();

        // Act
        String token = jwtService.generateToken(user);
        boolean valid = jwtService.isTokenValid(token, userDetails);

        //Arrange
        assertThat(valid).isFalse();
    }

    @Test
    void getExpirationMs() {
        assertThat(jwtService.getExpirationMs()).isEqualTo(3600000L);
    }

    @Test
    void isTokenValid_whenTokenExpired_throwsExpiredJwtException() {
        ReflectionTestUtils.setField(jwtService, "expirationMs", -1000L);
        User user = User.builder()
                .id(1L).name("Ana").email("ana@pyme.com").role(Role.OWNER).build();
        UserDetails userDetails = org.springframework.security.core.userdetails.User
                .withUsername("ana@pyme.com").password("x").roles("OWNER").build();

        String expiredToken = jwtService.generateToken(user);

        assertThatThrownBy(() -> jwtService.isTokenValid(expiredToken, userDetails))
                .isInstanceOf(ExpiredJwtException.class);
    }
}