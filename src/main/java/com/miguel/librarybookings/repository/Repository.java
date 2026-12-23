package com.miguel.librarybookings.repository;

import java.util.List;

public interface Repository<T, ID> {
    void save(T entity);

    List<T> findAll();
}
