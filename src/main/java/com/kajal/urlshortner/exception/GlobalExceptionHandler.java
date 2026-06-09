package com.kajal.urlshortner.exception;

import com.kajal.urlshortner.dto.ErrorResponse;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ShortUrlNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ShortUrlNotFoundException exception) {
        return build(HttpStatus.NOT_FOUND, "SHORT_URL_NOT_FOUND", exception.getMessage(), null);
    }

    @ExceptionHandler(AliasAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateAlias(AliasAlreadyExistsException exception) {
        return build(HttpStatus.CONFLICT, "ALIAS_ALREADY_EXISTS", exception.getMessage(), null);
    }

    @ExceptionHandler(InvalidUrlException.class)
    public ResponseEntity<ErrorResponse> handleInvalidUrl(InvalidUrlException exception) {
        return build(HttpStatus.BAD_REQUEST, "INVALID_URL", exception.getMessage(), null);
    }

    @ExceptionHandler(ShortCodeGenerationException.class)
    public ResponseEntity<ErrorResponse> handleCodeGeneration(ShortCodeGenerationException exception) {
        return build(HttpStatus.SERVICE_UNAVAILABLE, "SHORT_CODE_GENERATION_FAILED", exception.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
        List<String> details = exception.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .collect(Collectors.toList());

        return build(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Request validation failed.", details);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception exception) {
        return build(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "INTERNAL_SERVER_ERROR",
            "Something went wrong. Please try again later.",
            null
        );
    }

    private ResponseEntity<ErrorResponse> build(
        HttpStatus status,
        String code,
        String message,
        List<String> details
    ) {
        return ResponseEntity.status(status).body(new ErrorResponse(code, message, details));
    }
}
