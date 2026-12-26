package com.miguel.librarybookings.app;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

import com.miguel.librarybookings.exception.BookNotFoundException;
import com.miguel.librarybookings.exception.BookUnavailableException;
import com.miguel.librarybookings.exception.ValidationException;
import com.miguel.librarybookings.model.Book;
import com.miguel.librarybookings.model.BookStatus;
import com.miguel.librarybookings.service.BookService;
import com.miguel.librarybookings.service.BookingService;

public class BookController {

    private final BookService bookService;
    private final BookingService bookingService;
    private final Scanner scanner = new Scanner(System.in);

    public BookController(BookService bookService, BookingService bookingService) {
        this.bookService = bookService;
        this.bookingService = bookingService;
    }

    public void run() {

        boolean running = true;
        while (running) {
            System.out.println("1) List books by title");
            System.out.println("2) Add book");
            System.out.println("3) List books by author");
            System.out.println("4) Find book by id");
            System.out.println("5) Search by author");
            System.out.println("6) List Authors");
            System.out.println("7) Reports");
            System.out.println("8) Borrow book");
            System.out.println("0) Exit");
            System.out.print("> ");
            String option = scanner.nextLine();

            try {
                switch (option) {
                    case "1" -> printBooks(bookService.getBooksSortedByTitle());
                    case "2" -> addBook();
                    case "3" -> printBooks(bookService.getBooksSortedByAuthor());
                    case "4" -> findBook();
                    case "5" -> searchByAuthor();
                    case "6" -> bookService.getAuthors().forEach(System.out::println);
                    case "7" -> reports();
                    case "8" -> borrowBook();
                    case "0" -> running = false;
                    default -> System.out.println("Invalid option");
                }
            } catch (BookNotFoundException e) {
                System.out.println(e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            } catch (ValidationException e) {
                System.out.println(e.getMessage());
            } catch (BookUnavailableException e) {
                System.out.println(e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
    }

    private void addBook() {

        Long id = readLong("Id: ");
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Author: ");
        String author = scanner.nextLine();
        Book book = new Book(id, title, author);
        bookService.addBook(book);
    }

    private void findBook() {
        Long id = readLong("Id: ");
        Book b = bookService.getBookById(id);
        System.out.println(b);
    }

    private void searchByAuthor() {
        System.out.print("Author contains: ");
        String author = scanner.nextLine();
        List<Book> books = bookService.searchByAuthor(author);
        printBooks(books);
    }

    private Long readLong(String prompt) {
        System.out.print(prompt);
        return Long.parseLong(scanner.nextLine());
    }

    private void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("No books found");
        } else {
            books.forEach(System.out::println);
        }
    }

    private void reports() {
        Map<String, Long> booksByAuthor = bookService.countBooksByAuthor();
        Map<BookStatus, Long> booksByStatus = bookService.countBooksByStatus();
        System.out.println("Books per author:");
        booksByAuthor.forEach((key, value) -> System.out.println(" " + key + ": " + value));
        System.out.println("Books by status:");
        booksByStatus.forEach((key, value) -> System.out.println(" " + key + ": " + value));
    }

    private void borrowBook() {
        Long bookId = readLong("Book id: ");
        Long memberId = readLong("Member id: ");
        System.out.println(this.bookingService.borrowBook(bookId, memberId));
    }
}
