package com.storytail.user.exception;

public class ConditionalFieldMissingException extends RuntimeException {
    public ConditionalFieldMissingException(String message) {
        super(message);
    }
}