package com.miguel.librarybookings.model;

public class Book {
    private final long id;
    private final String title;
    private final String author;
    private BookStatus status;

    public Book(long id, String title, String author) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.status = BookStatus.AVAILABLE;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public BookStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return title + " by " + author + " [" + status + "]";
    }
}

enum BookStatus {
    AVAILABLE,
    BOOKED
}