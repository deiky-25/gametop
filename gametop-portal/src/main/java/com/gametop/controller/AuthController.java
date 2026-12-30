package com.gametop.controller;

import com.gametop.config.SessionKeys;
import com.gametop.exception.AuthenticationException;
import com.gametop.exception.DuplicateDataException;
import com.gametop.exception.ValidationException;
import com.gametop.model.Customer;
import com.gametop.model.User;
import com.gametop.service.AuthService;
import com.gametop.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Registrasi, login, logout & profil (KF-06, KF-07, KF-08). */
@Controller
public class AuthController extends BaseController {

    private final AuthService authService;
    private final OrderService orderService;

    public AuthController(AuthService authService, OrderService orderService) {
        this.authService = authService;
        this.orderService = orderService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String next, HttpServletRequest request, Model model) {
        if (request.getAttribute(SessionKeys.CURRENT_USER) instanceof User u) return "redirect:" + u.getDashboardPath();
        model.addAttribute("next", next);
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        @RequestParam(required = false) String next,
                        HttpServletRequest request, Model model, RedirectAttributes ra) {
        try {
            User user = authService.login(email, password);
            request.getSession().invalidate();                 // cegah session fixation
            HttpSession session = request.getSession(true);
            session.setAttribute(SessionKeys.USER_ID, user.getId());
            success(ra, "Selamat datang, " + user.getFullName() + "!");
            // polymorphism: halaman tujuan ditentukan oleh subclass (Customer / Admin)
            String fallback = user.isAdmin() ? user.getDashboardPath() : "/";
            return "redirect:" + (user.isAdmin() ? fallback : safeNext(next, fallback));
        } catch (AuthenticationException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("email", email);
            model.addAttribute("next", next);
            return "auth/login";
        }
    }

    @GetMapping("/register")
    public String registerPage(@RequestParam(required = false) String next, Model model) {
        model.addAttribute("next", next);
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String fullName, @RequestParam String email,
                           @RequestParam(required = false) String phoneNumber,
                           @RequestParam String password, @RequestParam String confirmPassword,
                           @RequestParam(required = false) String next,
                           HttpServletRequest request, Model model, RedirectAttributes ra) {
        try {
            Customer customer = authService.register(fullName, email, phoneNumber, password, confirmPassword);
            HttpSession old = request.getSession(false);
            if (old != null) old.invalidate();                 // cegah session fixation
            request.getSession(true).setAttribute(SessionKeys.USER_ID, customer.getId());
            success(ra, "Akun berhasil dibuat. Selamat datang, " + customer.getFullName() + "!");
            return "redirect:" + safeNext(next, "/");
        } catch (ValidationException e) {
            model.addAttribute("errors", e.getFieldErrors());
        } catch (DuplicateDataException e) {
            model.addAttribute("errors", java.util.Map.of("email", e.getMessage()));
        }
        model.addAttribute("fullName", fullName);
        model.addAttribute("email", email);
        model.addAttribute("phoneNumber", phoneNumber);
        model.addAttribute("next", next);
        return "auth/register";
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request, RedirectAttributes ra) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        success(ra, "Kamu sudah logout. Sampai jumpa!");
        return "redirect:/";
    }

    @GetMapping("/profile")
    public String profile(HttpServletRequest request, Model model) {
        User user = currentUser(request);
        if (!user.isAdmin()) {
            model.addAttribute("summary", orderService.historySummary(orderService.history(user)));
        }
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam String fullName, @RequestParam(required = false) String phoneNumber,
                                HttpServletRequest request, RedirectAttributes ra) {
        try {
            authService.updateProfile(currentUser(request).getId(), fullName, phoneNumber);
            success(ra, "Profil berhasil diperbarui.");
        } catch (ValidationException e) {
            validationError(ra, e);
        }
        return "redirect:/profile";
    }

    @PostMapping("/profile/password")
    public String changePassword(@RequestParam String oldPassword, @RequestParam String newPassword,
                                 HttpServletRequest request, RedirectAttributes ra) {
        try {
            authService.changePassword(currentUser(request).getId(), oldPassword, newPassword);
            success(ra, "Password berhasil diganti.");
        } catch (ValidationException e) {
            validationError(ra, e);
        }
        return "redirect:/profile";
    }
}
