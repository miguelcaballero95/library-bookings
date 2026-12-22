package com.miguel.librarybookings.repository;

import java.util.List;

import com.miguel.librarybookings.model.Book;

public class LoggingBookRepository implements BookRepository {

    private final BookRepository delegate;

    public LoggingBookRepository(BookRepository delegate) {
        this.delegate = delegate;
    }

    @Override
    public void save(Book book) {
        System.out.println("[LOG] Saving: " + book.getTitle());
        delegate.save(book);
    }

    @Override
    public List<Book> findAll() {
        System.out.println("[LOG] Finding all books (" + delegate.count() + ")");
        return delegate.findAll();
    }

}
