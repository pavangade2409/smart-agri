package com.agri.crop.exception;

public class FarmServiceUnavailableException extends RuntimeException {

    public FarmServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
