package com.miguel.librarybookings.app;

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

        Book book1 = new Book(0, "Clean Code", "Robert C. Martin");
        Book book2 = new Book(1, "Effective Java", "Joshua Bloch");
        // Member member = new Member(0, "John Doe", "john.doe@example.com");

        bookService.addBook(book1);
        bookService.addBook(book2);

        bookController.run();

        // Booking booking1 = new Booking(0, book1, member, LocalDate.now(),
        // LocalDate.now().plusDays(14));
        // Booking booking2 = new Booking(1, book2, member, LocalDate.of(2026, 11, 1),
        // LocalDate.of(2026, 11, 01).plusDays(14));

    }
}
