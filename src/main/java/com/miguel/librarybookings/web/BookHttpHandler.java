package com.miguel.librarybookings.web;

import java.io.IOException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.miguel.librarybookings.service.BookService;
import com.sun.net.httpserver.HttpExchange;

public class BookHttpHandler extends JsonHttpHandler {

    private final BookService bookService;

    public BookHttpHandler(BookService bookService, ObjectMapper objectMapper) {
        super(objectMapper);
        this.bookService = bookService;
    }

    @Override
    protected void route(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        String[] parts = path.split("/");

        if (!method.equals("GET")) {
            sendEmpty(exchange, 405);
        } else if (parts.length == 2) {
            listProducts(exchange);
        } else if (parts.length == 3) {
            getProduct(exchange, parts[2]);
        } else {
            sendEmpty(exchange, 404);
        }
    }

    private void listProducts(HttpExchange exchange) throws IOException {
        sendJson(exchange, 200, bookService.getAllBooks());
    }

    private void getProduct(HttpExchange exchange, String id) throws IOException {
        sendJson(exchange, 200, bookService.getBookById(Long.parseLong(id)));
    }

}
