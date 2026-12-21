package com.miguel.librarybookings.app;

import java.time.LocalDate;

import com.miguel.librarybookings.model.Book;
import com.miguel.librarybookings.model.Booking;
import com.miguel.librarybookings.model.Member;

public class Main {
    public static void main(String[] args) {
        System.out.println("LibraryBookings is running");
        Book book1 = new Book(0, "Clean Code", "Robert C. Martin");
        Book book2 = new Book(1, "Effective Java", "Joshua Bloch");
        Member member = new Member(0, "John Doe", "john.doe@example.com");

        System.out.println("Book 1: " + book1);
        System.out.println("Book 2: " + book2);
        System.out.println("Member: " + member);

        Booking booking1 = new Booking(0, book1, member, LocalDate.now(), LocalDate.now().plusDays(14));
        Booking booking2 = new Booking(1, book2, member, LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 01).plusDays(14));

        System.out.println("Booking 1: " + booking1);
        System.out.println("Booking 2: " + booking2);

    }
}
