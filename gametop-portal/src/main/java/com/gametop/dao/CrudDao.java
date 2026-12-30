package com.gametop.dao;

import java.util.List;
import java.util.Optional;

/** Interface generik operasi CRUD untuk seluruh DAO. */
public interface CrudDao<T, ID> {
    Optional<T> findById(ID id);
    List<T> findAll();
    T save(T entity);
    void deleteById(ID id);
    long count();

    default boolean existsById(ID id) {
        return findById(id).isPresent();
    }
}
