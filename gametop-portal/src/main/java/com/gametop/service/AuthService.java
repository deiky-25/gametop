package com.gametop.service;

import com.gametop.dao.UserDao;
import com.gametop.exception.AuthenticationException;
import com.gametop.exception.DuplicateDataException;
import com.gametop.exception.ResourceNotFoundException;
import com.gametop.exception.ValidationException;
import com.gametop.model.Customer;
import com.gametop.model.User;
import com.gametop.config.PasswordHasher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Registrasi, login, dan profil pengguna (KF-06, KF-07, KF-08). */
@Service
public class AuthService {

    private static final String EMAIL_PATTERN = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    @Transactional
    public Customer register(String fullName, String email, String phone, String password, String confirmPassword) {
        ValidationException errors = new ValidationException();
        checkEmail(errors, email);
        checkPassword(errors, "password", password);
        if (password != null && !password.equals(confirmPassword)) errors.addError("confirmPassword", "Konfirmasi password tidak sama.");

        Customer customer = new Customer();
        try {
            customer.updateProfile(fullName, phone);
        } catch (ValidationException e) {
            e.getFieldErrors().forEach(errors::addError);
        }
        errors.throwIfAny();

        if (userDao.existsByEmail(email)) {
            throw new DuplicateDataException("Email " + email.trim() + " sudah terdaftar. Silakan login.");
        }
        customer.setEmail(email);
        customer.setPasswordHash(PasswordHasher.hash(password));
        return (Customer) userDao.save(customer);
    }

    public User login(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new AuthenticationException("Email dan password wajib diisi.");
        }
        User user = userDao.findByEmail(email)
                .filter(u -> PasswordHasher.matches(password, u.getPasswordHash()))
                .orElseThrow(() -> new AuthenticationException("Email atau password salah."));
        if (!user.isActive()) throw new AuthenticationException("Akun Anda sedang dinonaktifkan.");
        return user;
    }

    public User getUser(Long id) {
        return userDao.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    @Transactional
    public User updateProfile(Long userId, String fullName, String phone) {
        User user = getUser(userId);
        user.updateProfile(fullName, phone);
        return userDao.save(user);
    }

    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getUser(userId);
        if (!PasswordHasher.matches(oldPassword, user.getPasswordHash())) {
            throw new ValidationException("oldPassword", "Password lama salah.");
        }
        ValidationException errors = new ValidationException();
        checkPassword(errors, "newPassword", newPassword);
        errors.throwIfAny();
        user.setPasswordHash(PasswordHasher.hash(newPassword));
        userDao.save(user);
    }

    /** Aturan email yang sama untuk daftar mandiri dan akun buatan admin. */
    static void checkEmail(ValidationException errors, String email) {
        if (email == null || !email.trim().matches(EMAIL_PATTERN)) errors.addError("email", "Format email tidak valid.");
    }

    /** Password minimal 8 karakter dan berisi huruf serta angka. */
    static void checkPassword(ValidationException errors, String field, String password) {
        if (password == null || password.length() < 8) errors.addError(field, "Password minimal 8 karakter.");
        else if (!password.matches(".*[A-Za-z].*") || !password.matches(".*\\d.*"))
            errors.addError(field, "Password harus berisi huruf dan angka.");
    }
}
