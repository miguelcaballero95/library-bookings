package com.miguel.librarybookings.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.miguel.librarybookings.database.ConnectionFactory;
import com.miguel.librarybookings.exception.DataAccessException;
import com.miguel.librarybookings.model.Book;
import com.miguel.librarybookings.model.BookStatus;

public class JdbcBookRepository implements BookRepository {

    private final ConnectionFactory connectionFactory;

    public JdbcBookRepository(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public void save(Book book) {
        String sql = "INSERT INTO books (id, title, author, status) VALUES (?, ?, ?, ?) ON CONFLICT (id) DO UPDATE SET title = EXCLUDED.title, author = EXCLUDED.author, status = EXCLUDED.status";
        try (Connection conn = connectionFactory.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, book.getId());
            stmt.setString(2, book.getTitle());
            stmt.setString(3, book.getAuthor());
            stmt.setString(4, book.getStatus().name());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Insert failed", e);
        }
    }

    @Override
    public List<Book> findAll() {
        String sql = "SELECT id, title, author, status FROM books ORDER BY id";
        List<Book> books = new ArrayList<>();
        try (Connection conn = connectionFactory.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                books.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Select failed", e);
        }
        return books;
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        String title = rs.getString("title");
        String author = rs.getString("author");
        BookStatus status = BookStatus.valueOf(rs.getString("status"));
        return new Book(id, title, author, status);
    }

}
