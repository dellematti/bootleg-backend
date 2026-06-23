package com.example.bootleg.exception;

public class TooManyRequestsException extends DomainException {
    public TooManyRequestsException(String message) {
        super(message);
    }
}
