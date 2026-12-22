package com.miguel.librarybookings.repository;

import java.util.ArrayList;
import java.util.List;

import com.miguel.librarybookings.model.Book;

public class InMemoryBookRepository implements BookRepository {

    private List<Book> books = new ArrayList<>();

    @Override
    public void save(Book book) {
        books.add(book);
    }

    @Override
    public List<Book> findAll() {
        return books;
    }

}
