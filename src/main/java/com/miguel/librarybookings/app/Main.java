package com.miguel.librarybookings.app;

import java.io.IOException;
import java.net.InetSocketAddress;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.miguel.librarybookings.config.AppConfig;
import com.miguel.librarybookings.database.ConnectionFactory;
import com.miguel.librarybookings.repository.BookRepository;
import com.miguel.librarybookings.repository.BookingRepository;
import com.miguel.librarybookings.repository.JdbcBookRepository;
import com.miguel.librarybookings.repository.JdbcBookingRepository;
import com.miguel.librarybookings.repository.LoggingBookRepository;
import com.miguel.librarybookings.service.BookService;
import com.miguel.librarybookings.service.BookingService;
import com.miguel.librarybookings.web.BookHttpHandler;
import com.miguel.librarybookings.web.BookingHttpHandler;
import com.sun.net.httpserver.HttpServer;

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

        ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        BookHttpHandler handler = new BookHttpHandler(bookService, mapper);
        BookingHttpHandler bookingHandler = new BookingHttpHandler(bookingService, mapper);
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(Integer.parseInt(appConfig.get("server.port"))),
                    0);
            server.createContext("/books", handler);
            server.createContext("/bookings", bookingHandler);
            server.start();
            System.out.println("HTTP server running on port " + appConfig.get("server.port"));
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

        bookController.run();
    }
}
