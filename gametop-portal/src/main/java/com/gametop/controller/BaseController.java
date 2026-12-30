package com.gametop.controller;

import com.gametop.config.SessionKeys;
import com.gametop.exception.AuthenticationException;
import com.gametop.exception.ValidationException;
import com.gametop.model.Customer;
import com.gametop.model.User;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** «abstract» Helper bersama seluruh controller: user aktif & notifikasi flash (toast). */
public abstract class BaseController {

    protected User currentUser(HttpServletRequest request) {
        Object user = request.getAttribute(SessionKeys.CURRENT_USER);
        if (user instanceof User u) return u;
        throw new AuthenticationException("Silakan login terlebih dahulu.");
    }

    protected Customer currentCustomer(HttpServletRequest request) {
        User user = currentUser(request);
        if (user instanceof Customer c) return c;
        throw new AuthenticationException("Fitur ini khusus akun Customer.");
    }

    protected void success(RedirectAttributes ra, String message) {
        ra.addFlashAttribute("toastType", "success");
        ra.addFlashAttribute("toastMessage", message);
    }

    protected void error(RedirectAttributes ra, String message) {
        ra.addFlashAttribute("toastType", "error");
        ra.addFlashAttribute("toastMessage", message);
    }

    protected void validationError(RedirectAttributes ra, ValidationException e) {
        error(ra, e.getMessage());
        ra.addFlashAttribute("errors", e.getFieldErrors());
    }

    /** Mencegah open-redirect: hanya path lokal yang diizinkan. */
    protected String safeNext(String next, String fallback) {
        if (next != null && next.startsWith("/") && !next.startsWith("//")) return next;
        return fallback;
    }
}
