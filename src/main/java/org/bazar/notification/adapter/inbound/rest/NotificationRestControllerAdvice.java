package org.bazar.notification.adapter.inbound.rest;

import jakarta.servlet.ServletException;
import lombok.extern.slf4j.Slf4j;
import org.bazar.notification.adapter.inbound.rest.error.ApiErrorResponse;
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
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Slf4j
@RestControllerAdvice
public class NotificationRestControllerAdvice {

    private static final ApiErrorResponse VALIDATION_ERROR =
            new ApiErrorResponse("VALIDATION_ERROR", "Ошибка валидации");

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
        return ResponseEntity.badRequest().body(VALIDATION_ERROR);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        log.debug("Validation failed: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(VALIDATION_ERROR);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        log.debug("Invalid {}: {}", ex.getName(), ex.getMessage());
        return ResponseEntity.badRequest().body(VALIDATION_ERROR);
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
}
