package com.miguel.librarybookings.app;

import java.time.LocalDate;
import java.util.List;

import com.miguel.librarybookings.model.Book;
import com.miguel.librarybookings.model.Booking;
import com.miguel.librarybookings.model.Member;
import com.miguel.librarybookings.repository.BookRepository;
import com.miguel.librarybookings.repository.InMemoryBookRepository;
import com.miguel.librarybookings.repository.LoggingBookRepository;

public class Main {
    public static void main(String[] args) {
        System.out.println("LibraryBookings is running");

        BookRepository bookRepository = new LoggingBookRepository(new InMemoryBookRepository());

        Book book1 = new Book(0, "Clean Code", "Robert C. Martin");
        Book book2 = new Book(1, "Effective Java", "Joshua Bloch");
        Member member = new Member(0, "John Doe", "john.doe@example.com");

        bookRepository.save(book1);
        bookRepository.save(book2);

        printBooks(bookRepository);

        System.out.println(member);

        Booking booking1 = new Booking(0, book1, member, LocalDate.now(), LocalDate.now().plusDays(14));
        Booking booking2 = new Booking(1, book2, member, LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 01).plusDays(14));

        System.out.println("Booking 1: " + booking1);
        System.out.println("Booking 2: " + booking2);

    }

    public static void printBooks(BookRepository repository) {
        System.out.println("Using: " + repository.getClass().getSimpleName());
        System.out.println("Total books: " + repository.count());
        List<Book> books = repository.findAll();
        for (Book book : books) {
            System.out.println(book);
        }
    }
}
