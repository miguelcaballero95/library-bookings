package com.miguel.librarybookings.repository;

import java.util.ArrayList;
import java.util.List;

import com.miguel.librarybookings.model.Book;

public class LoggingBookRepository implements BookRepository {

    private List<Book> books = new ArrayList<>();

    @Override
    public void save(Book book) {
        System.out.println("[LOG] Saving: " + book.getTitle());
        books.add(book);
    }

    @Override
    public List<Book> findAll() {
        System.out.println("[LOG] Finding all books (" + books.size() + ")");
        return books;
    }

}
