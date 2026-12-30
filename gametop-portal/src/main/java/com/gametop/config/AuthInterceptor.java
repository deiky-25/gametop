package com.gametop.config;

import com.gametop.dao.UserDao;
import com.gametop.exception.AccessDeniedException;
import com.gametop.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/**
 * Autentikasi berbasis session + pembatasan akses berdasarkan role.
 * - Memuat User dari session ke request attribute "currentUser".
 * - Halaman Customer wajib login, halaman /admin wajib role ADMIN.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private static final List<String> LOGIN_REQUIRED = List.of("/checkout", "/orders", "/transactions", "/profile", "/bantuan/tiket");
    private static final List<String> CUSTOMER_ONLY = List.of("/checkout", "/orders");

    private final UserDao userDao;

    public AuthInterceptor(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        Optional<User> user = Optional.empty();
        if (session != null && session.getAttribute(SessionKeys.USER_ID) instanceof Long id) {
            user = userDao.findById(id).filter(User::isActive);
            if (user.isEmpty()) session.invalidate();
        }
        user.ifPresent(u -> request.setAttribute(SessionKeys.CURRENT_USER, u));

        String path = request.getRequestURI().substring(request.getContextPath().length());
        boolean needsLogin = path.startsWith("/admin") || LOGIN_REQUIRED.stream().anyMatch(path::startsWith);

        if (needsLogin && user.isEmpty()) {
            String next = path + (request.getQueryString() != null ? "?" + request.getQueryString() : "");
            if (!"GET".equalsIgnoreCase(request.getMethod())) next = "/";
            response.sendRedirect(request.getContextPath() + "/login?next=" + URLEncoder.encode(next, StandardCharsets.UTF_8));
            return false;
        }
        if (path.startsWith("/admin") && !user.get().isAdmin()) {
            throw new AccessDeniedException("Halaman ini khusus Admin.");
        }
        if (user.isPresent() && user.get().isAdmin() && CUSTOMER_ONLY.stream().anyMatch(path::startsWith)) {
            throw new AccessDeniedException("Akun Admin tidak dapat membuat pesanan. Silakan gunakan akun Customer.");
        }
        return true;
    }
}
