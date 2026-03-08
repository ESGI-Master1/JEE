package com.formation.products.handler;

import com.formation.products.exception.CategoryNotEmptyException;
import com.formation.products.exception.CategoryNotFoundException;
import com.formation.products.exception.DuplicateProductException;
import com.formation.products.exception.ErrorResponse;
import com.formation.products.exception.FieldError;
import com.formation.products.exception.InsufficientStockException;
import com.formation.products.exception.OrderNotFoundException;
import com.formation.products.exception.ProductNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.List;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        List<FieldError> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new FieldError(error.getField(), error.getDefaultMessage(), error.getRejectedValue()))
                .toList();
        return badRequestWithFieldErrors(fieldErrors);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ErrorResponse> handleBindException(BindException ex) {
        List<FieldError> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new FieldError(error.getField(), error.getDefaultMessage(), error.getRejectedValue()))
                .toList();
        return badRequestWithFieldErrors(fieldErrors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        List<FieldError> fieldErrors = ex.getConstraintViolations()
                .stream()
                .map(error -> new FieldError(error.getPropertyPath().toString(), error.getMessage(), error.getInvalidValue()))
                .toList();
        return badRequestWithFieldErrors(fieldErrors);
    }

    @ExceptionHandler({ProductNotFoundException.class, CategoryNotFoundException.class, OrderNotFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage());
    }

    @ExceptionHandler({DuplicateProductException.class, CategoryNotEmptyException.class})
    public ResponseEntity<ErrorResponse> handleConflict(RuntimeException ex) {
        return buildErrorResponse(HttpStatus.CONFLICT, "Conflict", ex.getMessage());
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientStock(InsufficientStockException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        ex.printStackTrace();
        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                "Une erreur inattendue s'est produite"
        );
    }

    private ResponseEntity<ErrorResponse> badRequestWithFieldErrors(List<FieldError> fieldErrors) {
        ErrorResponse errorResponse = new ErrorResponse(400, "Bad Request", "Validation failed");
        errorResponse.setErrors(fieldErrors);
        return ResponseEntity.badRequest().body(errorResponse);
    }

    private ResponseEntity<ErrorResponse> buildErrorResponse(HttpStatus status, String error, String message) {
        ErrorResponse payload = new ErrorResponse(status.value(), error, message);
        return ResponseEntity.status(status).body(payload);
    }
}
