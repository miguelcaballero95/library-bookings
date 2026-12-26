package com.miguel.librarybookings.repository;

import java.time.LocalDate;

public interface BookingRepository {
    boolean create(long bookId, long memberId, LocalDate startDate, LocalDate dueDate);
}
