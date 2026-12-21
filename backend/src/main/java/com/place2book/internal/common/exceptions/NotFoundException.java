package com.place2book.internal.common.exceptions;

/**
 * Thrown when a requested resource doesn't exist. 
 * Returned to the client as 404 Not Found
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}