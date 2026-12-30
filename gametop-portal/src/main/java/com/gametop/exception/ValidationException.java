package com.gametop.exception;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Input tidak valid. Menyimpan pesan error per-field (Map) agar dapat ditampilkan di form. */
public class ValidationException extends GameTopException {

    private final Map<String, String> fieldErrors = new LinkedHashMap<>();

    public ValidationException() { super("Data yang dimasukkan tidak valid."); }

    public ValidationException(String field, String message) {
        super(message);
        fieldErrors.put(field, message);
    }

    public ValidationException(Map<String, String> errors) {
        super(errors.isEmpty() ? "Data tidak valid." : errors.values().iterator().next());
        fieldErrors.putAll(errors);
    }

    public ValidationException addError(String field, String message) {
        fieldErrors.putIfAbsent(field, message);
        return this;
    }

    public boolean hasErrors() { return !fieldErrors.isEmpty(); }

    public void throwIfAny() {
        if (hasErrors()) throw new ValidationException(fieldErrors);
    }

    public Map<String, String> getFieldErrors() { return Collections.unmodifiableMap(fieldErrors); }

    @Override public String getMessage() {
        return fieldErrors.isEmpty() ? super.getMessage() : String.join(" ", fieldErrors.values());
    }
    @Override public int getStatusCode() { return 400; }
    @Override public String getTitle() { return "Data tidak valid"; }
}
