package com.nexora.hrm.exception;

/** Wrong username or password. Maps to 401. */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
