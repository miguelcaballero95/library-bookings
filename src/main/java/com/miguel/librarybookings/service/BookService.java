package com.miguel.librarybookings.service;

import java.util.ArrayList;
import java.util.List;

import com.miguel.librarybookings.exception.BookNotFoundException;
import com.miguel.librarybookings.model.Book;
import com.miguel.librarybookings.repository.BookRepository;

public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public void addBook(Book book) {
        bookRepository.save(book);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public List<Book> getBooksSortedByTitle() {
        List<Book> sortedBooks = new ArrayList<>(this.getAllBooks());
        sortedBooks.sort(null);
        return sortedBooks;
    }

    public List<Book> getBooksSrotedByAuthor() {
        List<Book> sortedBooks = new ArrayList<>(this.getAllBooks());
        sortedBooks.sort(new BookAuthorComparator());
        return sortedBooks;
    }

    public Book getBookById(Long id) {
        for (Book b : bookRepository.findAll()) {
            if (b.getId() == id) {
                return b;
            }
        }

        throw new BookNotFoundException(id);
    }
}
