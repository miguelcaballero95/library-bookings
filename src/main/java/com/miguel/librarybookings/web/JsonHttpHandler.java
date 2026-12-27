package com.miguel.librarybookings.web;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.miguel.librarybookings.exception.BookNotFoundException;
import com.miguel.librarybookings.exception.BookUnavailableException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public abstract class JsonHttpHandler implements HttpHandler {

    protected final ObjectMapper objectMapper;

    protected JsonHttpHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public final void handle(HttpExchange exchange) throws IOException {
        try {
            route(exchange);
        } catch (BookNotFoundException e) {
            sendError(exchange, 404, e.getMessage());
        } catch (BookUnavailableException e) {
            sendError(exchange, 409, e.getMessage());
        } catch (NumberFormatException e) {
            sendError(exchange, 400, "Id must be a number");
        } catch (JsonProcessingException e) {
            sendError(exchange, 400, "Invalid JSON");
        } catch (RuntimeException e) {
            e.printStackTrace();
            sendError(exchange, 500, "Internal server error");
        }
    }

    protected abstract void route(HttpExchange exchange) throws IOException;

    protected void sendEmpty(HttpExchange exchange, int status) throws IOException {
        exchange.sendResponseHeaders(status, -1);
        exchange.close();
    }

    protected void sendJson(HttpExchange exchange, int status, Object data) throws IOException {
        String json = objectMapper.writeValueAsString(data);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json");

        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream body = exchange.getResponseBody()) {
            body.write(bytes);
        }
    }

    protected void sendError(HttpExchange exchange, int status, String message) throws IOException {
        sendJson(exchange, status, new ErrorResponse(status, message));
    }
}
