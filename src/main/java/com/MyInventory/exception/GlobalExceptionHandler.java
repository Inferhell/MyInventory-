package com.myinventory.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ProblemDetail handleBusinessException(
            BusinessException exception,
            HttpServletRequest request
    ) {

        ProblemDetail problemDetail =
                ProblemDetail.forStatusAndDetail(
                        exception.getStatus(),
                        exception.getMessage()
                );

        problemDetail.setTitle(
                getTitle(exception.getCode())
        );

        problemDetail.setProperty(
                "code",
                exception.getCode().name()
        );

        problemDetail.setProperty(
                "path",
                request.getRequestURI()
        );

        problemDetail.setProperty(
                "timestamp",
                Instant.now().toString()
        );

        return problemDetail;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationException(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {

        ProblemDetail problemDetail =
                ProblemDetail.forStatusAndDetail(
                        HttpStatus.BAD_REQUEST,
                        "La solicitud contiene campos inválidos"
                );

        Map<String, String> fieldErrors =
                new HashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        fieldErrors.put(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        problemDetail.setTitle(
                "Error de validación"
        );

        problemDetail.setProperty(
                "code",
                ErrorCode.VALIDATION_ERROR.name()
        );

        problemDetail.setProperty(
                "fields",
                fieldErrors
        );

        problemDetail.setProperty(
                "path",
                request.getRequestURI()
        );

        problemDetail.setProperty(
                "timestamp",
                Instant.now().toString()
        );

        return problemDetail;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDeniedException(
            AccessDeniedException exception,
            HttpServletRequest request
    ) {

        ProblemDetail problemDetail =
                ProblemDetail.forStatusAndDetail(
                        HttpStatus.FORBIDDEN,
                        "No tienes permisos para realizar esta acción"
                );

        problemDetail.setTitle(
                "Acceso denegado"
        );

        problemDetail.setProperty(
                "code",
                ErrorCode.ACCESS_DENIED.name()
        );

        problemDetail.setProperty(
                "path",
                request.getRequestURI()
        );

        problemDetail.setProperty(
                "timestamp",
                Instant.now().toString()
        );

        return problemDetail;
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthenticationException(
            AuthenticationException exception,
            HttpServletRequest request
    ) {

        ProblemDetail problemDetail =
                ProblemDetail.forStatusAndDetail(
                        HttpStatus.UNAUTHORIZED,
                        "Debes iniciar sesión para acceder a este recurso"
                );

        problemDetail.setTitle(
                "No autenticado"
        );

        problemDetail.setProperty(
                "code",
                ErrorCode.AUTHENTICATION_ERROR.name()
        );

        problemDetail.setProperty(
                "path",
                request.getRequestURI()
        );

        problemDetail.setProperty(
                "timestamp",
                Instant.now().toString()
        );

        return problemDetail;
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail handleConcurrentModification(
            OptimisticLockingFailureException exception,
            HttpServletRequest request
    ) {

        return problem(
                HttpStatus.CONFLICT,
                ErrorCode.CONCURRENT_MODIFICATION,
                "Otro usuario modificó este registro. Intenta de nuevo",
                request
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(
            DataIntegrityViolationException exception,
            HttpServletRequest request
    ) {

        log.warn("Violación de integridad en {}", request.getRequestURI(), exception);

        return problem(
                HttpStatus.CONFLICT,
                ErrorCode.BUSINESS_RULE_VIOLATION,
                "Los datos entran en conflicto con un registro existente",
                request
        );
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ProblemDetail handleMalformedRequest(
            Exception exception,
            HttpServletRequest request
    ) {

        return problem(
                HttpStatus.BAD_REQUEST,
                ErrorCode.VALIDATION_ERROR,
                "La solicitud tiene un formato inválido",
                request
        );
    }

    private ProblemDetail problem(
            HttpStatus status,
            ErrorCode code,
            String detail,
            HttpServletRequest request
    ) {

        ProblemDetail problemDetail =
                ProblemDetail.forStatusAndDetail(status, detail);

        problemDetail.setTitle(getTitle(code));
        problemDetail.setProperty("code", code.name());
        problemDetail.setProperty("path", request.getRequestURI());
        problemDetail.setProperty("timestamp", Instant.now().toString());

        return problemDetail;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGenericException(
            Exception exception,
            HttpServletRequest request
    ) {

        log.error("Error no controlado en {}", request.getRequestURI(), exception);

        ProblemDetail problemDetail =
                ProblemDetail.forStatusAndDetail(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Ocurrió un error inesperado"
                );

        problemDetail.setTitle(
                "Error interno"
        );

        problemDetail.setProperty(
                "code",
                ErrorCode.INTERNAL_ERROR.name()
        );

        problemDetail.setProperty(
                "path",
                request.getRequestURI()
        );

        problemDetail.setProperty(
                "timestamp",
                Instant.now().toString()
        );

        return problemDetail;
    }

    private String getTitle(ErrorCode code) {

        return switch (code) {

            case RESOURCE_NOT_FOUND ->
                    "Recurso no encontrado";

            case DUPLICATE_RESOURCE ->
                    "Recurso duplicado";

            case INACTIVE_RESOURCE ->
                    "Recurso inactivo";

            case INSUFFICIENT_STOCK ->
                    "Stock insuficiente";

            case BUSINESS_RULE_VIOLATION ->
                    "Regla de negocio incumplida";

            case CONCURRENT_MODIFICATION ->
                    "Conflicto de concurrencia";

            case VALIDATION_ERROR ->
                    "Error de validación";

            case ACCESS_DENIED ->
                    "Acceso denegado";

            case AUTHENTICATION_ERROR ->
                    "No autenticado";

            case INTERNAL_ERROR ->
                    "Error interno";
        };
    }
}