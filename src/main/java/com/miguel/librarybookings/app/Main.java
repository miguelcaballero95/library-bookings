package com.miguel.librarybookings.app;

import com.miguel.librarybookings.config.AppConfig;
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

        AppConfig appConfig = new AppConfig();

        ConnectionFactory connectionFactory = new ConnectionFactory(appConfig.get("db.url"),
                appConfig.get("db.user"),
                appConfig.get("db.password"));

        BookRepository bookRepository = new LoggingBookRepository(new JdbcBookRepository(connectionFactory));
        BookService bookService = new BookService(bookRepository);

        BookingRepository bookingRepository = new JdbcBookingRepository(connectionFactory);
        BookingService bookingService = new BookingService(bookService, bookingRepository);

        BookController bookController = new BookController(bookService, bookingService);

        bookController.run();
    }
}
