package com.gametop.dao;

import com.gametop.exception.BusinessRuleException;
import com.gametop.exception.DatabaseException;
import com.gametop.model.Identifiable;
import org.springframework.jdbc.datasource.DataSourceUtils;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * «abstract» Kerangka DAO berbasis JDBC murni (java.sql).
 * <ul>
 *   <li>Seluruh query memakai {@link PreparedStatement} (aman dari SQL injection).</li>
 *   <li>Resource ditutup otomatis dengan try-with-resources.</li>
 *   <li>Connection diambil lewat DataSourceUtils sehingga ikut transaksi (@Transactional) bila ada,
 *       sehingga beberapa DAO dapat berbagi satu transaksi JDBC (commit / rollback bersama).</li>
 *   <li>SQLException (checked) dibungkus menjadi {@link DatabaseException}.</li>
 * </ul>
 * Turunan cukup menentukan nama tabel, query SELECT dasar, mapper, serta insert/update.
 */
public abstract class AbstractJdbcDao<T extends Identifiable<Long>> implements CrudDao<T, Long> {

    protected final DataSource dataSource;

    protected AbstractJdbcDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // ===== Template method: diisi oleh turunan =====
    protected abstract String tableName();
    protected abstract String baseSelect();
    protected abstract String idColumn();
    protected abstract String defaultOrder();
    protected abstract RowMapper<T> rowMapper();
    protected abstract T insert(T entity);
    protected abstract T update(T entity);

    // ===== Implementasi CRUD generik =====
    @Override
    public Optional<T> findById(Long id) {
        if (id == null) return Optional.empty();
        return queryOne(baseSelect() + " WHERE " + idColumn() + " = ?", rowMapper(), id);
    }

    @Override
    public List<T> findAll() {
        return queryList(baseSelect() + " ORDER BY " + defaultOrder(), rowMapper());
    }

    @Override
    public T save(T entity) {
        return entity.isNew() ? insert(entity) : update(entity);
    }

    @Override
    public void deleteById(Long id) {
        try {
            executeUpdate("DELETE FROM " + tableName() + " WHERE id = ?", id);
        } catch (DatabaseException e) {
            if (e.getCause() instanceof SQLIntegrityConstraintViolationException
                    || "23000".equals(((SQLException) e.getCause()).getSQLState())) {
                throw new BusinessRuleException("Data tidak dapat dihapus karena sudah dipakai oleh data lain (mis. pesanan). Nonaktifkan saja.");
            }
            throw e;
        }
    }

    @Override
    public long count() {
        return queryLong("SELECT COUNT(*) FROM " + tableName());
    }

    // ===== Helper JDBC =====
    protected Connection getConnection() {
        return DataSourceUtils.getConnection(dataSource);
    }

    protected void release(Connection connection) {
        DataSourceUtils.releaseConnection(connection, dataSource);
    }

    protected <R> List<R> queryList(String sql, RowMapper<R> mapper, Object... params) {
        Connection con = getConnection();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<R> result = new ArrayList<>();
                while (rs.next()) result.add(mapper.mapRow(rs));
                return result;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca data " + tableName(), e);
        } finally {
            release(con);
        }
    }

    protected <R> Optional<R> queryOne(String sql, RowMapper<R> mapper, Object... params) {
        List<R> list = queryList(sql, mapper, params);
        return list.isEmpty() ? Optional.empty() : Optional.ofNullable(list.get(0));
    }

    protected long queryLong(String sql, Object... params) {
        return queryOne(sql, rs -> rs.getLong(1), params).orElse(0L);
    }

    protected int executeUpdate(String sql, Object... params) {
        Connection con = getConnection();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengubah data " + tableName(), e);
        } finally {
            release(con);
        }
    }

    /** INSERT lalu mengembalikan primary key AUTO_INCREMENT yang dibuat database. */
    protected long insertAndReturnKey(String sql, Object... params) {
        Connection con = getConnection();
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                throw new SQLException("Primary key tidak dikembalikan oleh database.");
            }
        } catch (SQLException e) {
            if (e instanceof SQLIntegrityConstraintViolationException) {
                throw new BusinessRuleException("Data bentrok dengan data yang sudah ada (" + e.getMessage() + ").");
            }
            throw new DatabaseException("Gagal menyimpan data " + tableName(), e);
        } finally {
            release(con);
        }
    }

    /** Mengikat parameter ke PreparedStatement sesuai tipenya. */
    private void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            int idx = i + 1;
            if (p == null) ps.setNull(idx, Types.NULL);
            else if (p instanceof String s) ps.setString(idx, s);
            else if (p instanceof Long l) ps.setLong(idx, l);
            else if (p instanceof Integer n) ps.setInt(idx, n);
            else if (p instanceof BigDecimal d) ps.setBigDecimal(idx, d);
            else if (p instanceof Boolean b) ps.setBoolean(idx, b);
            else if (p instanceof LocalDateTime t) ps.setTimestamp(idx, Timestamp.valueOf(t));
            else if (p instanceof LocalDate d) ps.setDate(idx, java.sql.Date.valueOf(d));
            else if (p instanceof Enum<?> e) ps.setString(idx, e.name());
            else ps.setObject(idx, p);
        }
    }

    protected static String like(String keyword) {
        return "%" + keyword.trim().toLowerCase() + "%";
    }
}
