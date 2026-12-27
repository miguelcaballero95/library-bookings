package com.miguel.librarybookings.web;

import java.time.LocalDate;

public record BookingResponse(long bookId, long memberId, LocalDate dueDate) {

}
