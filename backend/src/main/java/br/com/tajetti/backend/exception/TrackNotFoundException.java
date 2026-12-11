package br.com.tajetti.backend.exception;

public class TrackNotFoundException extends RuntimeException{
    
    public TrackNotFoundException(String message) {
        super(message);
    }

}
