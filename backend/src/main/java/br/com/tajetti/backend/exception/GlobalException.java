package br.com.tajetti.backend.exception;

import java.util.Map;

import org.apache.catalina.connector.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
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
    public ResponseEntity<Map<String, String>> handleMethodNowAllowed(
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

    @ExceptionHandler(SelectionExpiredException.class)
    public ResponseEntity<Map<String, String>> handleSelectionExpired(
        SelectionExpiredException e
    ){
        return ResponseEntity.status(HttpStatus.GONE).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(YtDlpException.class)
    public ResponseEntity<Map<String, String>> handleYtDlpException(
        YtDlpException e
    ){
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(YtDlpTimeoutException.class)
    public ResponseEntity<Map<String, String>> handleYtDlpTimeout(
        YtDlpTimeoutException e
    ){
        return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(YtDlpProcessException.class)
    public ResponseEntity<Map<String, String>> handleYtDlpProcess(
        YtDlpProcessException e
    ){
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of("error", e.getMessage()));
    }
}
