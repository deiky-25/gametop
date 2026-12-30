package com.gametop.exception;

/**
 * Akar hierarki exception aplikasi. Abstract: setiap turunan menentukan kode HTTP & judulnya sendiri.
 */
public abstract class GameTopException extends RuntimeException {

    protected GameTopException(String message) { super(message); }
    protected GameTopException(String message, Throwable cause) { super(message, cause); }

    public abstract int getStatusCode();
    public abstract String getTitle();
}
