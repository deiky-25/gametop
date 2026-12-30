package com.gametop.dao;

import com.gametop.model.User;
import com.gametop.model.UserRole;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcUserDao extends AbstractJdbcDao<User> implements UserDao {

    private static final String SELECT = "SELECT " + Mappers.cols("u", Mappers.USER) + " FROM users u";

    public JdbcUserDao(DataSource dataSource) { super(dataSource); }

    @Override protected String tableName() { return "users"; }
    @Override protected String baseSelect() { return SELECT; }
    @Override protected String idColumn() { return "u.id"; }
    @Override protected String defaultOrder() { return "u.created_at DESC"; }
    @Override protected RowMapper<User> rowMapper() { return rs -> Mappers.user(rs, "u"); }

    @Override
    protected User insert(User u) {
        long id = insertAndReturnKey("""
                INSERT INTO users (full_name, email, password_hash, phone_number, role, active, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)""",
                u.getFullName(), u.getEmail(), u.getPasswordHash(), u.getPhoneNumber(),
                u.getRole(), u.isActive(), u.getCreatedAt());
        u.setId(id);
        return u;
    }

    @Override
    protected User update(User u) {
        executeUpdate("""
                UPDATE users SET full_name = ?, email = ?, password_hash = ?, phone_number = ?, active = ?
                WHERE id = ?""",
                u.getFullName(), u.getEmail(), u.getPasswordHash(), u.getPhoneNumber(), u.isActive(), u.getId());
        return u;
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return queryOne(SELECT + " WHERE LOWER(u.email) = ?", rowMapper(), email.trim().toLowerCase());
    }

    @Override
    public boolean existsByEmail(String email) {
        return queryLong("SELECT COUNT(*) FROM users WHERE LOWER(email) = ?", email.trim().toLowerCase()) > 0;
    }

    @Override
    public long countByRole(UserRole role) {
        return queryLong("SELECT COUNT(*) FROM users WHERE role = ?", role);
    }
}
