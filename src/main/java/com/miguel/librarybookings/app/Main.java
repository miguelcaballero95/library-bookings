package com.miguel.librarybookings.app;

import com.miguel.librarybookings.model.Book;
import com.miguel.librarybookings.model.Member;

public class Main {
    public static void main(String[] args) {
        System.out.println("LibraryBookings is running");
        Book book1 = new Book(0, "Clean Code", "Robert C. Martin");
        Book book2 = new Book(1, "Effective Java", "Joshua Bloch");
        Member member = new Member(0, "John Doe", "john.doe@example.com");

        System.out.println("Book 1: " + book1.toString());
        System.out.println("Book 2: " + book2.toString());
        System.out.println("Member: " + member.toString());
    }
}
