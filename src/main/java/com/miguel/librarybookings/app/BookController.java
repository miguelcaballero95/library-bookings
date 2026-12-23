package com.miguel.librarybookings.app;

import java.util.List;
import java.util.Scanner;

import com.miguel.librarybookings.exception.BookNotFoundException;
import com.miguel.librarybookings.model.Book;
import com.miguel.librarybookings.service.BookService;

public class BookController {

    private final BookService bookService;
    private final Scanner scanner = new Scanner(System.in);

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    public void run() {

        boolean running = true;
        while (running) {
            System.out.println("1) List books by title");
            System.out.println("2) Add book");
            System.out.println("3) List books by author");
            System.out.println("4) Find book by id");
            System.out.println("0) Exit");
            System.out.print("> ");
            String option = scanner.nextLine();
            switch (option) {
                case "1" -> printBooks(bookService.getBooksSortedByTitle());
                case "2" -> addBook();
                case "3" -> printBooks(bookService.getBooksSrotedByAuthor());
                case "4" -> findBook();
                case "0" -> running = false;
                default -> System.out.println("Invalid option");
            }
        }
    }

    private void addBook() {
        System.out.print("Id: ");
        int id;
        try {
            id = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Id must be a number");
            return;
        }
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Author: ");
        String author = scanner.nextLine();
        Book book = new Book(id, title, author);
        bookService.addBook(book);
    }

    private void findBook() {
        System.out.print("Id: ");
        Long id;
        try {
            id = Long.parseLong(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Id must be a number");
            return;
        }

        try {
            Book b = bookService.getBookById(id);
            System.out.println(b);
        } catch (BookNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    private void printBooks(List<Book> books) {
        for (Book book : books) {
            System.out.println(book);
        }
    }
}
