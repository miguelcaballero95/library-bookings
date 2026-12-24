package com.miguel.librarybookings.service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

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
        return getAllBooks().stream().sorted().toList();
    }

    public List<Book> getBooksSortedByAuthor() {
        return getAllBooks().stream().sorted(
                Comparator.comparing(Book::getAuthor, String.CASE_INSENSITIVE_ORDER).thenComparing(Book::getTitle))
                .toList();
    }

    public Book getBookById(Long id) {

        Optional<Book> book = getAllBooks().stream().filter(b -> b.getId() == id).findFirst();

        if (book.isEmpty()) {
            throw new BookNotFoundException(id);
        }

        return book.get();
    }

    public List<Book> searchByAuthor(String text) {
        return getAllBooks().stream().filter(b -> b.getAuthor().toLowerCase().contains(text.toLowerCase()))
                .toList();
    }

    public List<String> getAuthors() {
        return getBooksSortedByAuthor().stream().map(Book::getAuthor).distinct().toList();
    }
}
