package br.com.tajetti.backend.exception;

public class SelectionExpiredException extends RuntimeException{

    public SelectionExpiredException(String message) {
        super(message);
    }
}
