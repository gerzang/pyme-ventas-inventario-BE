package com.pyme.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;
    @Mock
    private CustomUserDetailsService userDetailsService;
    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;
    @Mock
    private FilterChain chain;

    @InjectMocks
    private JwtAuthenticationFilter filter;

    @BeforeEach
    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilterInternal_whenNoAuthHeader_continuesChain() throws Exception {
        when(request.getHeader("Authorization")).thenReturn(null);

        filter.doFilterInternal(request, response, chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(chain).doFilter(request, response);
        verifyNoInteractions(jwtService);
    }

    @Test
    void doFilterInternal_whenHeaderDoesNotStartWithBearer_continuesChain() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Basic abc123");

        filter.doFilterInternal(request, response, chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(chain).doFilter(request, response);
        verifyNoInteractions(jwtService);
    }

    @Test
    void doFilterInternal_whenValidTokenAndEnabledUser_setsAuthentication() throws Exception {
        UserDetails userDetails = User.withUsername("ana@pyme.com")
                .password("x")
                .roles("OWNER")
                .build();

        when(request.getHeader("Authorization")).thenReturn("Bearer good-token");
        when(jwtService.extractUsername("good-token")).thenReturn("ana@pyme.com");
        when(userDetailsService.loadUserByUsername("ana@pyme.com")).thenReturn(userDetails);
        when(jwtService.isTokenValid("good-token", userDetails)).thenReturn(true);

        filter.doFilterInternal(request, response, chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getName()).isEqualTo("ana@pyme.com");
        verify(chain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_whenExtractedEmailIsNull_doesNotAuthenticate() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Bearer tok");
        when(jwtService.extractUsername("tok")).thenReturn(null);

        filter.doFilterInternal(request, response, chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verifyNoInteractions(userDetailsService);
        verify(chain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_whenAlreadyAuthenticated_skipsLoadingUser() throws Exception {
        UsernamePasswordAuthenticationToken existingAuth =
                new UsernamePasswordAuthenticationToken("existing@pyme.com", null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(existingAuth);

        when(request.getHeader("Authorization")).thenReturn("Bearer tok");
        when(jwtService.extractUsername("tok")).thenReturn("ana@pyme.com");

        filter.doFilterInternal(request, response, chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isSameAs(existingAuth);
        verifyNoInteractions(userDetailsService);
        verify(chain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_whenUserIsDisabled_doesNotAuthenticate() throws Exception {
        UserDetails disabledUser = User.withUsername("ana@pyme.com")
                .password("x")
                .roles("SELLER")
                .disabled(true)
                .build();

        when(request.getHeader("Authorization")).thenReturn("Bearer tok");
        when(jwtService.extractUsername("tok")).thenReturn("ana@pyme.com");
        when(userDetailsService.loadUserByUsername("ana@pyme.com")).thenReturn(disabledUser);

        filter.doFilterInternal(request, response, chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(jwtService, never()).isTokenValid(anyString(), any());
        verify(chain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_whenTokenIsInvalid_doesNotAuthenticate() throws Exception {
        UserDetails userDetails = User.withUsername("ana@pyme.com")
                .password("x")
                .roles("OWNER")
                .build();

        when(request.getHeader("Authorization")).thenReturn("Bearer tok");
        when(jwtService.extractUsername("tok")).thenReturn("ana@pyme.com");
        when(userDetailsService.loadUserByUsername("ana@pyme.com")).thenReturn(userDetails);
        when(jwtService.isTokenValid("tok", userDetails)).thenReturn(false);

        filter.doFilterInternal(request, response, chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(chain).doFilter(request, response);
    }

    @Test
    void doFilterInternal_whenExceptionThrown_catchesAndContinuesChain() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Bearer broken");
        when(jwtService.extractUsername("broken")).thenThrow(new RuntimeException("Malformed JWT"));

        filter.doFilterInternal(request, response, chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(chain).doFilter(request, response);
    }
}
