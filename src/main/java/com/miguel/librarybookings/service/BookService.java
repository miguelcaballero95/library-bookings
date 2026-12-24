package com.miguel.librarybookings.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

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

    public List<Book> getBooksSortedByAuthor() {
        List<Book> sortedBooks = new ArrayList<>(this.getAllBooks());
        sortedBooks.sort(
                Comparator.comparing(Book::getAuthor, String.CASE_INSENSITIVE_ORDER).thenComparing(Book::getTitle));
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

    public List<Book> searchByAuthor(String text) {
        return filter(b -> b.getAuthor().toLowerCase().contains(text.toLowerCase()));
    }

    private List<Book> filter(Predicate<Book> condition) {
        List<Book> books = new ArrayList<>();
        for (Book b : getAllBooks()) {
            if (condition.test(b)) {
                books.add(b);
            }
        }
        return books;

    }
}
