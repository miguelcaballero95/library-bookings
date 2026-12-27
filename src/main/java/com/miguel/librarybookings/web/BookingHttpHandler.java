package com.miguel.librarybookings.web;

import java.io.IOException;
import java.time.LocalDate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.miguel.librarybookings.exception.ValidationException;
import com.miguel.librarybookings.service.BookingService;
import com.sun.net.httpserver.HttpExchange;

public class BookingHttpHandler extends JsonHttpHandler {

    private final BookingService bookingService;

    public BookingHttpHandler(BookingService bookingService, ObjectMapper objectMapper) {
        super(objectMapper);
        this.bookingService = bookingService;
    }

    @Override
    protected void route(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        String[] parts = path.split("/");

        if (!method.equals("POST")) {
            sendEmpty(exchange, 405);
        } else if (!path.equals("/bookings")) {
            sendEmpty(exchange, 404);
        } else if (parts.length == 2) {
            createBooking(exchange);
        } else {
            sendEmpty(exchange, 404);
        }
    }

    private void createBooking(HttpExchange exchange) throws IOException {
        CreateBookingRequest request = objectMapper.readValue(exchange.getRequestBody(), CreateBookingRequest.class);
        if (request.bookId() == null) {
            throw new ValidationException("bookId is required");
        }
        if (request.memberId() == null) {
            throw new ValidationException("memberId is required");
        }
        LocalDate dueDate = bookingService.borrowBook(request.bookId(), request.memberId());
        BookingResponse response = new BookingResponse(request.bookId(), request.memberId(), dueDate);
        sendJson(exchange, 201, response);
    }

}
