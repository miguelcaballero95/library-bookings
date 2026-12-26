package com.miguel.librarybookings.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

import com.miguel.librarybookings.database.ConnectionFactory;
import com.miguel.librarybookings.exception.DataAccessException;

public class JdbcBookingRepository implements BookingRepository {

    private final ConnectionFactory connectionFactory;

    public JdbcBookingRepository(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public boolean create(long bookId, long memberId, LocalDate startDate, LocalDate dueDate) {
        try (Connection conn = connectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                PreparedStatement stmt = conn
                        .prepareStatement("UPDATE books SET status = 'BOOKED' WHERE id = ? AND status = 'AVAILABLE'");
                stmt.setLong(1, bookId);
                int rows = stmt.executeUpdate();

                if (rows > 0) {
                    PreparedStatement stmt2 = conn.prepareStatement(
                            "INSERT INTO bookings (book_id, member_id, start_date, due_date) VALUES (?, ?, ?, ?)");
                    stmt2.setLong(1, bookId);
                    stmt2.setLong(2, memberId);
                    stmt2.setObject(3, startDate);
                    stmt2.setObject(4, dueDate);
                    stmt2.executeUpdate();
                } else {
                    conn.rollback();
                    return false;
                }
                conn.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Transfer failed", e);
        }
    }

}
