package com.nexora.hrm.exception;

/** A business rule blocks the change, such as shipping more stock than is on hand. Maps to 409. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
