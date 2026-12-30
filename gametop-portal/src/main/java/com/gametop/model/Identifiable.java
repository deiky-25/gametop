package com.gametop.model;

/**
 * Interface generik untuk entitas yang memiliki ID (dipakai oleh lapisan DAO).
 */
public interface Identifiable<ID> {
    ID getId();
    void setId(ID id);

    default boolean isNew() {
        return getId() == null;
    }
}
