package com.miguel.librarybookings.app;

import com.miguel.librarybookings.database.ConnectionFactory;
import com.miguel.librarybookings.model.Book;
import com.miguel.librarybookings.repository.BookRepository;
import com.miguel.librarybookings.repository.InMemoryBookRepository;
import com.miguel.librarybookings.repository.LoggingBookRepository;
import com.miguel.librarybookings.service.BookService;

public class Main {
    public static void main(String[] args) {
        System.out.println("LibraryBookings is running");

        BookRepository bookRepository = new LoggingBookRepository(new InMemoryBookRepository());
        BookService bookService = new BookService(bookRepository);
        BookController bookController = new BookController(bookService);

        bookService.addBook(new Book(1, "Clean Code", "Robert C. Martin"));
        bookService.addBook(new Book(2, "Effective Java", "Joshua Bloch"));
        bookService.addBook(new Book(3, "Refactoring", "Martin Fowler"));
        bookService.addBook(new Book(4, "Patterns of Enterprise Application Architecture", "Martin Fowler"));
        bookService.addBook(new Book(5, "Domain-Driven Design", "Eric Evans"));

        ConnectionFactory cf = new ConnectionFactory("jdbc:postgresql://localhost:5432/library", "postgres",
                "postgres");

        bookController.run();

    }
}
