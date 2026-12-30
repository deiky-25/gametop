package com.gametop.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

/** Functional interface: mengubah satu baris ResultSet menjadi objek. */
@FunctionalInterface
public interface RowMapper<T> {
    T mapRow(ResultSet rs) throws SQLException;
}
