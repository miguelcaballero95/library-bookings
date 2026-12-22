package com.miguel.librarybookings.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.miguel.librarybookings.model.Book;

public class InMemoryBookRepository implements BookRepository {

    private Map<Long, Book> books = new LinkedHashMap<>();

    @Override
    public void save(Book book) {
        books.put(book.getId(), book);
    }

    @Override
    public List<Book> findAll() {
        return List.copyOf(books.values());
    }

}
