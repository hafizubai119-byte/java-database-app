package com.dbapp.dao;

/** Unchecked wrapper around SQLException so callers are not forced to catch it. */
public class DataException extends RuntimeException {
    public DataException(String message, Throwable cause) { super(message, cause); }
}
