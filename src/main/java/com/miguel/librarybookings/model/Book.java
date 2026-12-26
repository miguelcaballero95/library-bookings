package com.miguel.librarybookings.model;

import java.util.Objects;

import com.miguel.librarybookings.validation.NotBlank;

public class Book implements Comparable<Book> {
    private final long id;

    @NotBlank
    private final String title;

    @NotBlank
    private final String author;
    private BookStatus status;

    public Book(long id, String title, String author, BookStatus status) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.status = status;
    }

    public Book(long id, String title, String author) {
        this(id, title, author, BookStatus.AVAILABLE);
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
        return "Book[id=" + id + ", title=" + title + ", author=" + author + ", status=" + status + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof Book other))
            return false;
        return this.id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public int compareTo(Book o) {
        return this.title.compareTo(o.title);
    }
}