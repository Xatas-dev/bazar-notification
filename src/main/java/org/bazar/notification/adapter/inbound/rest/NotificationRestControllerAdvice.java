package org.bazar.notification.adapter.inbound.rest;

import jakarta.servlet.ServletException;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import lombok.extern.slf4j.Slf4j;
import org.bazar.notification.adapter.inbound.rest.dto.ApiErrorResponse;
import org.bazar.notification.adapter.inbound.rest.error.DomainExceptionMapper;
import org.bazar.notification.adapter.inbound.rest.error.HttpError;
import org.bazar.notification.domain.exception.DomainException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Slf4j
@RestControllerAdvice
public class NotificationRestControllerAdvice {

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ApiErrorResponse> handleDomain(DomainException ex) {
        log.debug("Request rejected: {}", ex.getMessage());
        HttpError httpError = DomainExceptionMapper.toHttpError(ex);
        return ResponseEntity.status(httpError.status()).body(httpError.body());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpected(Exception ex) {
        log.error("Error while processing request", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiErrorResponse("INTERNAL_ERROR", "Internal server error"));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleNotReadable(HttpMessageNotReadableException ex) {
        log.debug("Malformed request body: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(validationError());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        log.debug("Validation failed: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(validationError());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorResponse> handleMissingParameter(MissingServletRequestParameterException ex) {
        log.debug("Missing parameter: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(validationError());
    }

    // Raised by the method validation proxy that @Validated on the generated API interfaces puts around the
    // controllers: constraints on request parameters are a client error, on return values a bug of ours.
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        boolean parametersOnly = ex.getConstraintViolations().stream()
                .allMatch(violation -> isParameter(violation.getPropertyPath()));
        if (!parametersOnly) {
            return handleUnexpected(ex);
        }
        log.debug("Validation failed: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(validationError());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        log.debug("Invalid {}: {}", ex.getName(), ex.getMessage());
        return ResponseEntity.badRequest().body(validationError());
    }

    @ExceptionHandler({ErrorResponseException.class, ServletException.class})
    public ResponseEntity<ApiErrorResponse> handleWebError(Exception ex) {
        if (!(ex instanceof ErrorResponse errorResponse)) {
            return handleUnexpected(ex);
        }
        HttpStatusCode statusCode = errorResponse.getStatusCode();
        HttpStatus status = HttpStatus.resolve(statusCode.value());
        if (status == null || status.is5xxServerError()) {
            return handleUnexpected(ex);
        }
        log.debug("Request rejected by Spring MVC: {}", ex.getMessage());
        return ResponseEntity.status(status)
                .headers(errorResponse.getHeaders())
                .body(new ApiErrorResponse(status.name(), status.getReasonPhrase()));
    }

    private static boolean isParameter(Path path) {
        for (Path.Node node : path) {
            if (node.getKind() == ElementKind.PARAMETER) {
                return true;
            }
        }
        return false;
    }

    // A new body per response: the generated DTOs are mutable, so they are never shared.
    private static ApiErrorResponse validationError() {
        return new ApiErrorResponse("VALIDATION_ERROR", "Ошибка валидации");
    }
}
