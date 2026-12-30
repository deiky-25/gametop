package com.gametop.controller;

import com.gametop.config.SessionKeys;
import com.gametop.exception.GameTopException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.ui.Model;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Penanganan exception terpusat: setiap GameTopException ditampilkan di halaman error yang ramah,
 * sesuai kode HTTP yang ditentukan oleh masing-masing subclass (polymorphism).
 */
@ControllerAdvice
public class GlobalControllerAdvice {

    private static final Logger log = LoggerFactory.getLogger(GlobalControllerAdvice.class);

    private final com.gametop.dao.OrderDao orderDao;

    public GlobalControllerAdvice(com.gametop.dao.OrderDao orderDao) {
        this.orderDao = orderDao;
    }

    /** Jumlah bukti bayar yang menunggu diperiksa, untuk penanda di sidebar admin. */
    @ModelAttribute("verifyCount")
    public Long verifyCount(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/admin") ? orderDao.countAwaitingVerification() : null;
    }

    /** File bukti pembayaran lebih dari batas: kembali ke halaman pembayaran dengan pesan. */
    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    public String uploadTooLarge(HttpServletRequest request) {
        var flash = org.springframework.web.servlet.support.RequestContextUtils.getOutputFlashMap(request);
        flash.put("toastType", "error");
        String uri = request.getRequestURI();
        if (uri.startsWith("/admin/")) {
            flash.put("toastMessage", "Ukuran gambar maksimal 2 MB. Kecilkan gambar lalu coba lagi.");
            return "redirect:" + (uri.startsWith("/admin/products") ? "/admin/products" : uri.startsWith("/admin/banners") ? "/admin/banners" : "/admin/games");
        }
        flash.put("toastMessage", "Ukuran file bukti maksimal 5 MB. Kecilkan foto lalu coba lagi.");
        return "redirect:" + (uri.endsWith("/confirm") ? uri.substring(0, uri.length() - "/confirm".length()) : "/");
    }

    @ModelAttribute("currentUser")
    public Object currentUser(HttpServletRequest request) {
        return request.getAttribute(SessionKeys.CURRENT_USER);
    }

    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        return request.getRequestURI();
    }

    @ExceptionHandler(GameTopException.class)
    public String handleGameTop(GameTopException e, Model model, HttpServletRequest request, HttpServletResponse response) {
        if (e.getStatusCode() >= 500) log.error("Kesalahan aplikasi", e);
        return render(model, request, response, e.getStatusCode(), e.getTitle(), e.getMessage());
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public String handleBadRequest(Exception e, Model model, HttpServletRequest request, HttpServletResponse response) {
        return render(model, request, response, 400, "Permintaan tidak valid", "Parameter yang dikirim tidak sesuai.");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public String handleNotFound(Model model, HttpServletRequest request, HttpServletResponse response) {
        return render(model, request, response, 404, "Halaman tidak ditemukan", "Halaman yang kamu cari tidak ada atau sudah dipindahkan.");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public String handleMethod(Model model, HttpServletRequest request, HttpServletResponse response) {
        return render(model, request, response, 405, "Metode tidak didukung", "Aksi ini tidak dapat diakses dengan cara tersebut.");
    }

    @ExceptionHandler({CannotGetJdbcConnectionException.class, DataAccessException.class})
    public String handleDb(Exception e, Model model, HttpServletRequest request, HttpServletResponse response) {
        log.error("Database tidak dapat diakses", e);
        return render(model, request, response, 503, "Database tidak tersedia",
                "Tidak dapat terhubung ke MariaDB. Pastikan MySQL di XAMPP sudah berjalan.");
    }

    @ExceptionHandler(Exception.class)
    public String handleOther(Exception e, Model model, HttpServletRequest request, HttpServletResponse response) {
        log.error("Kesalahan tak terduga", e);
        return render(model, request, response, 500, "Terjadi kesalahan", "Maaf, terjadi kesalahan tak terduga. Silakan coba lagi.");
    }

    private String render(Model model, HttpServletRequest request, HttpServletResponse response,
                          int status, String title, String message) {
        // @ModelAttribute tidak dijalankan untuk exception handler, jadi isi manual
        model.addAttribute("currentUser", currentUser(request));
        model.addAttribute("currentPath", currentPath(request));
        response.setStatus(status);
        model.addAttribute("status", status);
        model.addAttribute("title", title);
        model.addAttribute("message", message);
        return "error";
    }
}
