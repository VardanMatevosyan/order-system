package com.example.ordering.exception;

public class DataAccessEntityException extends RuntimeException {

    public DataAccessEntityException(String message) {
        super(message);
    }

    public DataAccessEntityException(String message, Throwable cause) {
        super(message, cause);
    }

}
