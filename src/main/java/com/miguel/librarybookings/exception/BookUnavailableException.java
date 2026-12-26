package com.miguel.librarybookings.exception;

public class BookUnavailableException extends RuntimeException {
    public BookUnavailableException(long id) {
        super("Book with id " + id + " is not available");
    }
}
