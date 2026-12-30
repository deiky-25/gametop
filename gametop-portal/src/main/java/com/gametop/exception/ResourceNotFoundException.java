package com.gametop.exception;

/** Data yang dicari tidak ditemukan. */
public class ResourceNotFoundException extends GameTopException {
    public ResourceNotFoundException(String resource, Object key) {
        super(resource + " dengan kunci '" + key + "' tidak ditemukan.");
    }
    @Override public int getStatusCode() { return 404; }
    @Override public String getTitle() { return "Tidak ditemukan"; }
}
