package br.com.tajetti.backend.exception;

public class YtDlpException extends RuntimeException{
    
    public YtDlpException(String message){
        super(message);
    }

    public YtDlpException(String message, Throwable e) {
        super(message, e);
    }

}
