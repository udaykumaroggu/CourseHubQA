package com.coursehub.exception;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String resource, long id) {
        super(resource + " with ID " + id + " was not found.");
    }
}
