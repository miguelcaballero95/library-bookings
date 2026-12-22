package com.miguel.librarybookings.repository;

import java.util.List;

import com.miguel.librarybookings.model.Book;

public interface BookRepository {
    void save(Book book);

    List<Book> findAll();

    default int count() {
        return findAll().size();
    }
}
