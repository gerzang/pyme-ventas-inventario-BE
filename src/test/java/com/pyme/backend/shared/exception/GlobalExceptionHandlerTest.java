package com.pyme.backend.shared.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleResourceNotFoundException_returns404ProblemDetail() {
        // Arrange
        ResourceNotFoundException ex = new ResourceNotFoundException("Producto no encontrado");

        //Act
        ProblemDetail result = handler.handleResourceNotFoundException(ex);

        // Assert
        assertThat(result.getStatus()).isEqualTo(404);
        assertThat(result.getTitle()).isEqualTo("Recurso no encontrado");
        assertThat(result.getDetail()).isEqualTo("Producto no encontrado");

    }

    @Test
    void handleBusinessRuleException() {
        //Arrange
        BusinessRuleException ex = new BusinessRuleException("Peticion con errores");

        //Act
        ProblemDetail result = handler.handleBusinessRuleException(ex);

        //Assert
        assertThat(result.getStatus()).isEqualTo(400);
        assertThat(result.getTitle()).isEqualTo("Regla de negocio incumplida");
        assertThat(result.getDetail()).isEqualTo("Peticion con errores");
        assertThat(result.getProperties()).containsKey("timestamp");
    }

    @Test
    void handleDuplicateResourceException() {
        //Arrange
        DuplicateResourceException ex = new DuplicateResourceException("Producto duplicado");

        //Act
        ProblemDetail result = handler.handleDuplicateResourceException(ex);

        //Assert
        assertThat(result.getStatus()).isEqualTo(409);
        assertThat(result.getTitle()).isEqualTo("Conflicto de duplicidad");
        assertThat(result.getDetail()).isEqualTo("Producto duplicado");
        assertThat(result.getProperties()).containsKey("timestamp");
    }

    @Test
    void handleInsufficientStockException() {
        //Arrange
        InsufficientStockException ex = new InsufficientStockException("Sin stock");

        //Act
        ProblemDetail result = handler.handleInsufficientStockException(ex);

        //Assert
        assertThat(result.getStatus()).isEqualTo(409);
        assertThat(result.getTitle()).isEqualTo("Stock insuficiente");
        assertThat(result.getDetail()).isEqualTo("Sin stock");
        assertThat(result.getProperties()).containsKey("timestamp");
    }

    @Test
    void handleMethodArgumentNotValidException() {
        //Arrange
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("productRequest", "salePrice", "debe ser mayor a 0");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        ProblemDetail result = handler.handleMethodArgumentNotValidException(ex);


        //Assert
        assertThat(result.getProperties())
                .containsEntry("errors", Map.of("salePrice", "debe ser mayor a 0"));

    }

    @Test
    void handleObjectOptimisticLockingFailureException() {
        ProblemDetail result = handler.handleObjectOptimisticLockingFailureException();

        //Assert
        assertThat(result.getStatus()).isEqualTo(409);
        assertThat(result.getTitle()).isEqualTo("Conflicto de concurrencia");
        assertThat(result.getDetail()).isEqualTo("El recurso fue modificado por otro usuario. Intenta nuevamente.");
        assertThat(result.getProperties()).containsKey("timestamp");


    }

    @Test
    void handleException() {
        //Arrange
        Exception ex = new Exception("Error interno de SQL");

        //Act
        ProblemDetail result = handler.handleException(ex);

        //Assert
        assertThat(result.getStatus()).isEqualTo(500);
        assertThat(result.getTitle()).isEqualTo("Error interno del servidor");
        assertThat(result.getDetail()).isEqualTo("Ocurrió un error interno inesperado.");
        assertThat(result.getProperties()).containsKey("timestamp");

    }

    @Test
    void handleAccessDeniedException(){
        //Arrange
        AccessDeniedException ex = new AccessDeniedException("No tienes permisos para realizar esta acción.");

        //Act
        ProblemDetail result = handler.handleAccessDeniedException(ex);

        //Assert
        assertThat(result.getStatus()).isEqualTo(403);
        assertThat(result.getTitle()).isEqualTo("Acceso denegado");
        assertThat(result.getDetail()).isEqualTo("No tienes permisos para realizar esta acción.");
        assertThat(result.getProperties()).containsKey("timestamp");
    }

    @Test
    void handleAuthenticationException(){
        //Arrange
        AuthenticationException ex = new BadCredentialsException("Email o contraseña incorrectos, o cuenta desactivada.");

        //Act
        ProblemDetail result = handler.handleAuthenticationException(ex);
        //Assert
        assertThat(result.getStatus()).isEqualTo(401);
        assertThat(result.getTitle()).isEqualTo("Credenciales inválidas");
        assertThat(result.getDetail()).isEqualTo("Email o contraseña incorrectos, o cuenta desactivada.");
        assertThat(result.getProperties()).containsKey("timestamp");
    }
}