package com.nexora.hrm.exception;

/** The request refers to something invalid, such as an unknown linked record. Maps to 400. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
