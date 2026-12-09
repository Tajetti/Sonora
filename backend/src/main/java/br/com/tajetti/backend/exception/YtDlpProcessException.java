package br.com.tajetti.backend.exception;

public class YtDlpProcessException extends YtDlpException{
    public YtDlpProcessException(String message){
        super(message);
    }

    public YtDlpProcessException(String message, Throwable e) {
        super(message, e);
    }
}
