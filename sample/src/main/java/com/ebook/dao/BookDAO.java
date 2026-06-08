package com.ebook.dao;

import com.ebook.model.Book;
import com.ebook.model.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT book_id, title, author, genre_id, description, publication_year, " +
                "file_path, file_size, file_type, download_count " +
                "FROM books WHERE is_available = TRUE ORDER BY title";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Book book = new Book(
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("genre_id"),
                        rs.getString("description"),
                        rs.getInt("publication_year")
                );
                // Set file information
                book.setFilePath(rs.getString("file_path"));
                book.setFileSize(rs.getLong("file_size"));
                book.setFileType(rs.getString("file_type"));
                books.add(book);
            }
            System.out.println("✅ Loaded " + books.size() + " books from database");

        } catch (SQLException e) {
            System.err.println("❌ Error getting books: " + e.getMessage());
            e.printStackTrace();
        }
        return books;
    }

    // Search books by title or author
    public List<Book> searchBooks(String query) {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT book_id, title, author, genre_id, description, publication_year, " +
                "file_path, file_size, file_type, download_count " +
                "FROM books WHERE is_available = TRUE AND " +
                "(title LIKE ? OR author LIKE ?) ORDER BY title";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + query + "%");
            stmt.setString(2, "%" + query + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Book book = new Book(
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("genre_id"),
                        rs.getString("description"),
                        rs.getInt("publication_year")
                );
                book.setFilePath(rs.getString("file_path"));
                book.setFileSize(rs.getLong("file_size"));
                book.setFileType(rs.getString("file_type"));
                books.add(book);
            }
            System.out.println("✅ Found " + books.size() + " books for query: " + query);

        } catch (SQLException e) {
            System.err.println("❌ Error searching books: " + e.getMessage());
            e.printStackTrace();
        }
        return books;
    }

    // Add book to favorites
    public boolean addToFavorites(int userId, int bookId) {
        String sql = "INSERT IGNORE INTO user_favorites (user_id, book_id) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, bookId);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Added book " + bookId + " to favorites for user " + userId);
                return true;
            } else {
                System.out.println("⚠️ Book " + bookId + " already in favorites for user " + userId);
                return false;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error adding to favorites: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Remove book from favorites
    public boolean removeFromFavorites(int userId, int bookId) {
        String sql = "DELETE FROM user_favorites WHERE user_id = ? AND book_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, bookId);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Removed book " + bookId + " from favorites for user " + userId);
                return true;
            } else {
                System.out.println("⚠️ Book " + bookId + " not found in favorites for user " + userId);
                return false;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error removing from favorites: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Get user's favorite books
    public List<Book> getUserFavorites(int userId) {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT b.book_id, b.title, b.author, b.genre_id, b.description, b.publication_year, " +
                "b.file_path, b.file_size, b.file_type, b.download_count " +
                "FROM books b " +
                "JOIN user_favorites uf ON b.book_id = uf.book_id " +
                "WHERE uf.user_id = ? AND b.is_available = TRUE " +
                "ORDER BY uf.added_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Book book = new Book(
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("genre_id"),
                        rs.getString("description"),
                        rs.getInt("publication_year")
                );
                book.setFilePath(rs.getString("file_path"));
                book.setFileSize(rs.getLong("file_size"));
                book.setFileType(rs.getString("file_type"));
                books.add(book);
            }
            System.out.println("✅ Loaded " + books.size() + " favorites for user " + userId);

        } catch (SQLException e) {
            System.err.println("❌ Error getting favorites: " + e.getMessage());
            e.printStackTrace();
        }
        return books;
    }

    // Check if book is in user's favorites
    public boolean isBookInFavorites(int userId, int bookId) {
        String sql = "SELECT COUNT(*) FROM user_favorites WHERE user_id = ? AND book_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, bookId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error checking favorites: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Get favorites count for user
    public int getFavoritesCount(int userId) {
        String sql = "SELECT COUNT(*) FROM user_favorites WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error getting favorites count: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    // ==================== ADMIN METHODS ====================

    // Admin: Add new book WITHOUT file (for backward compatibility)
    public boolean addBook(String title, String author, int genreId, String description,
                           int publicationYear, String publisher, int pageCount, int uploadedBy) {
        String sql = "INSERT INTO books (title, author, genre_id, description, publication_year, publisher, page_count, uploaded_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, title);
            stmt.setString(2, author);
            stmt.setInt(3, genreId);
            stmt.setString(4, description);
            stmt.setInt(5, publicationYear);
            stmt.setString(6, publisher);
            stmt.setInt(7, pageCount);
            stmt.setInt(8, uploadedBy);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Admin: Added new book: " + title);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error adding book: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Admin: Add new book WITH file information (UPDATED METHOD)
    public boolean addBook(String title, String author, int genreId, String description,
                           int publicationYear, String publisher, int pageCount,
                           int uploadedBy, String filePath, long fileSize, String fileType) {
        String sql = "INSERT INTO books (title, author, genre_id, description, publication_year, " +
                "publisher, page_count, uploaded_by, file_path, file_size, file_type) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, title);
            stmt.setString(2, author);
            stmt.setInt(3, genreId);
            stmt.setString(4, description);
            stmt.setInt(5, publicationYear);
            stmt.setString(6, publisher);
            stmt.setInt(7, pageCount);
            stmt.setInt(8, uploadedBy);
            stmt.setString(9, filePath);
            stmt.setLong(10, fileSize);
            stmt.setString(11, fileType);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Book uploaded: " + title + " (" + filePath + ")");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error adding book with file: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Admin: Update book
    public boolean updateBook(int bookId, String title, String author, int genreId,
                              String description, int publicationYear, String publisher, int pageCount) {
        String sql = "UPDATE books SET title = ?, author = ?, genre_id = ?, description = ?, publication_year = ?, publisher = ?, page_count = ? WHERE book_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, title);
            stmt.setString(2, author);
            stmt.setInt(3, genreId);
            stmt.setString(4, description);
            stmt.setInt(5, publicationYear);
            stmt.setString(6, publisher);
            stmt.setInt(7, pageCount);
            stmt.setInt(8, bookId);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Admin: Updated book ID " + bookId + " - " + title);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error updating book: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Admin: Delete book
    public boolean deleteBook(int bookId) {
        // First delete from favorites to maintain referential integrity
        String deleteFavoritesSql = "DELETE FROM user_favorites WHERE book_id = ?";
        String deleteBookSql = "DELETE FROM books WHERE book_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // Start transaction

            // Delete from favorites first
            try (PreparedStatement stmt1 = conn.prepareStatement(deleteFavoritesSql)) {
                stmt1.setInt(1, bookId);
                stmt1.executeUpdate();
            }

            // Then delete the book
            try (PreparedStatement stmt2 = conn.prepareStatement(deleteBookSql)) {
                stmt2.setInt(1, bookId);
                int rowsAffected = stmt2.executeUpdate();

                if (rowsAffected > 0) {
                    conn.commit(); // Commit transaction
                    System.out.println("✅ Admin: Deleted book ID " + bookId);
                    return true;
                } else {
                    conn.rollback(); // Rollback if no rows affected
                    return false;
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error deleting book: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Admin: Toggle book availability
    public boolean toggleBookAvailability(int bookId, boolean isAvailable) {
        String sql = "UPDATE books SET is_available = ? WHERE book_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, isAvailable);
            stmt.setInt(2, bookId);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                String status = isAvailable ? "enabled" : "disabled";
                System.out.println("✅ Admin: " + status + " book ID " + bookId);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error toggling book availability: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Admin: Get all books including unavailable ones
    public List<Book> getAllBooksForAdmin() {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT book_id, title, author, genre_id, description, publication_year, " +
                "is_available, file_path, file_size, file_type, download_count " +
                "FROM books ORDER BY title";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Book book = new Book(
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("genre_id"),
                        rs.getString("description"),
                        rs.getInt("publication_year")
                );
                book.setFilePath(rs.getString("file_path"));
                book.setFileSize(rs.getLong("file_size"));
                book.setFileType(rs.getString("file_type"));
                books.add(book);
            }
            System.out.println("✅ Admin: Loaded " + books.size() + " books (including unavailable)");

        } catch (SQLException e) {
            System.err.println("❌ Error getting all books for admin: " + e.getMessage());
            e.printStackTrace();
        }
        return books;
    }

    // Admin: Get book by ID
    public Book getBookById(int bookId) {
        String sql = "SELECT book_id, title, author, genre_id, description, publication_year, " +
                "publisher, page_count, is_available, file_path, file_size, file_type, download_count " +
                "FROM books WHERE book_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Book book = new Book(
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("genre_id"),
                        rs.getString("description"),
                        rs.getInt("publication_year")
                );
                book.setFilePath(rs.getString("file_path"));
                book.setFileSize(rs.getLong("file_size"));
                book.setFileType(rs.getString("file_type"));
                return book;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error getting book by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // Admin: Get genres for dropdown
    public List<String> getAllGenres() {
        List<String> genres = new ArrayList<>();
        String sql = "SELECT genre_name FROM genres ORDER BY genre_name";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                genres.add(rs.getString("genre_name"));
            }
            System.out.println("✅ Loaded " + genres.size() + " genres");

        } catch (SQLException e) {
            System.err.println("❌ Error getting genres: " + e.getMessage());
            e.printStackTrace();
        }
        return genres;
    }

    // Admin: Get genre ID by name
    public int getGenreIdByName(String genreName) {
        String sql = "SELECT genre_id FROM genres WHERE genre_name = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, genreName);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("genre_id");
            }

        } catch (SQLException e) {
            System.err.println("❌ Error getting genre ID: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

    // Admin: Get total books count
    public int getTotalBooksCount() {
        String sql = "SELECT COUNT(*) FROM books";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error getting total books count: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    // Admin: Get available books count
    public int getAvailableBooksCount() {
        String sql = "SELECT COUNT(*) FROM books WHERE is_available = TRUE";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error getting available books count: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    // Admin: Get total downloads count
    public int getTotalDownloadsCount() {
        String sql = "SELECT SUM(download_count) FROM books";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error getting total downloads count: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    // NEW: Increment download count for a book
    public boolean incrementDownloadCount(int bookId) {
        String sql = "UPDATE books SET download_count = download_count + 1 WHERE book_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Incremented download count for book ID " + bookId);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error incrementing download count: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // NEW: Get book file path for download
    public String getBookFilePath(int bookId) {
        String sql = "SELECT file_path FROM books WHERE book_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString("file_path");
            }

        } catch (SQLException e) {
            System.err.println("❌ Error getting book file path: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}