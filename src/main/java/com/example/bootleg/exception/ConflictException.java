package com.example.bootleg.exception;

public class ConflictException extends DomainException {
    public ConflictException(String message) {
        super(message);
    }
}
