package com.gametop.exception;

import java.sql.SQLException;

/** Membungkus SQLException (checked) dari JDBC menjadi exception aplikasi. */
public class DatabaseException extends GameTopException {
    public DatabaseException(String message, SQLException cause) {
        super(message + " [SQLState " + cause.getSQLState() + "]: " + cause.getMessage(), cause);
    }
    @Override public int getStatusCode() { return 500; }
    @Override public String getTitle() { return "Kesalahan database"; }
}
