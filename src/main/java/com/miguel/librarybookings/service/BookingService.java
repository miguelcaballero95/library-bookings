package com.miguel.librarybookings.service;

import java.time.LocalDate;

import com.miguel.librarybookings.exception.BookUnavailableException;
import com.miguel.librarybookings.repository.BookingRepository;

public class BookingService {

    private final BookService bookService;
    private final BookingRepository bookingRepository;

    public BookingService(BookService bookService, BookingRepository bookingRepository) {
        this.bookService = bookService;
        this.bookingRepository = bookingRepository;
    }

    public LocalDate borrowBook(long bookId, long memberId) {
        bookService.getBookById(bookId);
        LocalDate startDate = LocalDate.now();
        LocalDate dueDate = LocalDate.now().plusDays(14);
        if (!bookingRepository.create(bookId, memberId, startDate, dueDate)) {
            throw new BookUnavailableException(bookId);
        }

        return dueDate;
    }
}
