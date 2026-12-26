package com.miguel.librarybookings.exception;

public class DataAccessException extends RuntimeException {
    public DataAccessException(String msg, Throwable trw) {
        super(msg, trw);
    }
}
