package com.miguel.librarybookings.web;

import com.miguel.librarybookings.model.Book;

public record CreateBookRequest(long id, String title, String author) {
    public Book toBook() {
        return new Book(id, title, author);
    }
}
