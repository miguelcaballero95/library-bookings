package com.miguel.librarybookings.app;

import com.miguel.librarybookings.database.ConnectionFactory;
import com.miguel.librarybookings.repository.BookRepository;
import com.miguel.librarybookings.repository.BookingRepository;
import com.miguel.librarybookings.repository.JdbcBookRepository;
import com.miguel.librarybookings.repository.JdbcBookingRepository;
import com.miguel.librarybookings.repository.LoggingBookRepository;
import com.miguel.librarybookings.service.BookService;
import com.miguel.librarybookings.service.BookingService;

public class Main {
    public static void main(String[] args) {
        System.out.println("LibraryBookings is running");

        ConnectionFactory connectionFactory = new ConnectionFactory("jdbc:postgresql://localhost:5432/library",
                "postgres",
                "postgres");

        BookRepository bookRepository = new LoggingBookRepository(new JdbcBookRepository(connectionFactory));
        BookService bookService = new BookService(bookRepository);

        BookingRepository bookingRepository = new JdbcBookingRepository(connectionFactory);
        BookingService bookingService = new BookingService(bookService, bookingRepository);

        BookController bookController = new BookController(bookService, bookingService);

        bookController.run();
    }
}
