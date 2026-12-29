package com.pyme.backend.config;

import jakarta.servlet.Filter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.ExceptionTranslationFilter;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SecurityConfigTest {

    @Autowired
    private SecurityFilterChain securityFilterChain;

    @Test
    void authenticationEntryPoint_writes401ProblemDetail() throws Exception {
        ExceptionTranslationFilter etf = findExceptionTranslationFilter();
        AuthenticationEntryPoint entryPoint = etf.getAuthenticationEntryPoint();

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        entryPoint.commence(request, response, new InsufficientAuthenticationException("Sin token"));

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentType()).startsWith("application/problem+json");
        assertThat(response.getContentAsString()).contains("No autenticado");
    }

    @Test
    void accessDeniedHandler_writes403ProblemDetail() throws Exception {
        ExceptionTranslationFilter etf = findExceptionTranslationFilter();
        AccessDeniedHandler deniedHandler =
                (AccessDeniedHandler) ReflectionTestUtils.getField(etf, "accessDeniedHandler");

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertThat(deniedHandler).isNotNull();
        deniedHandler.handle(request, response, new AccessDeniedException("Sin rol"));

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getContentType()).startsWith("application/problem+json");
        assertThat(response.getContentAsString()).contains("Acceso denegado");
    }

    private ExceptionTranslationFilter findExceptionTranslationFilter() {
        for (Filter filter : securityFilterChain.getFilters()) {
            if (filter instanceof ExceptionTranslationFilter etf) {
                return etf;
            }
        }
        throw new IllegalStateException("ExceptionTranslationFilter no encontrado en SecurityFilterChain");
    }
}
