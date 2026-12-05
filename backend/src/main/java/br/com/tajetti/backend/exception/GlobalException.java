package br.com.tajetti.backend.exception;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice 
public class GlobalException {
    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(
        IllegalArgumentException e
    ) {
        return ResponseEntity
            .badRequest()
            .body(Map.of("error", e.getMessage()));
    } 

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> methodNowAllowed(
        MethodArgumentNotValidException e
    ) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError == null ? null : fieldError.getDefaultMessage();

        if (message == null) {
            message = "Dados inválidos.";
        }

        return ResponseEntity
            .badRequest()
            .body(Map.of("error", message));
    }
}
