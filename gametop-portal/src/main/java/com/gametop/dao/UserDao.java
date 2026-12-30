package com.gametop.dao;

import com.gametop.model.User;
import com.gametop.model.UserRole;

import java.util.Optional;

public interface UserDao extends CrudDao<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    long countByRole(UserRole role);
}
