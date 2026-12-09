package br.com.tajetti.backend.exception;

public class YtDlpTimeoutException extends YtDlpException{
    public YtDlpTimeoutException(String message){
        super(message);
    }

    public YtDlpTimeoutException(String message, Throwable e) {
        super(message, e);
    }
}
