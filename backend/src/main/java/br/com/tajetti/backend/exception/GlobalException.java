package br.com.tajetti.backend.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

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

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> handleMethodArgumentTypeMismatchException(
        MethodArgumentTypeMismatchException e
    ) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Envie um campo válido"));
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

    @ExceptionHandler(TrackNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleTrackNotFound(
        TrackNotFoundException e
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
    }
}
