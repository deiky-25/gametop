package com.gametop.exception;

/** Email/password salah atau sesi tidak ada. */
public class AuthenticationException extends GameTopException {
    public AuthenticationException(String message) { super(message); }
    @Override public int getStatusCode() { return 401; }
    @Override public String getTitle() { return "Autentikasi gagal"; }
}
