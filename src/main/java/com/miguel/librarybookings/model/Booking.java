package com.miguel.librarybookings.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record Booking(long id, Book book, Member member, LocalDate startDate, LocalDate dueDate) {
    public boolean isOverdue(LocalDate today) {
        return today.isAfter(dueDate);
    }

    @Override
    public String toString() {
        return book.getTitle() + " -> " + member.name() + " | " + startDate + " to " + dueDate + " due in "
                + ChronoUnit.DAYS.between(startDate, dueDate) + " days";
    }
}
