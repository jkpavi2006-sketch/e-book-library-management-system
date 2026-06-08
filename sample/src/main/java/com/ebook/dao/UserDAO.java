package com.ebook.dao;

import com.ebook.model.User;
import com.ebook.model.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    // Authenticate user with plain text password
    public User authenticateUser(String username, String password) {
        String sql = "SELECT user_id, username, email, role, first_name, last_name, is_active " +
                "FROM users WHERE username = ? AND password = ? AND is_active = TRUE";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password); // Plain text comparison
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("✅ Login successful for user: " + username);
                return new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("role"),
                        rs.getString("first_name"),
                        rs.getString("last_name")
                );
            } else {
                System.out.println("❌ Invalid username or password: " + username);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error authenticating user: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // Create new user
    public boolean createUser(String username, String email, String password,
                              String firstName, String lastName) {
        String sql = "INSERT INTO users (username, email, password, first_name, last_name) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Store plain text password (for development only)
            stmt.setString(1, username);
            stmt.setString(2, email);
            stmt.setString(3, password); // Plain text
            stmt.setString(4, firstName);
            stmt.setString(5, lastName);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ User created successfully: " + username);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error creating user: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Check if username exists
    public boolean usernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error checking username: " + e.getMessage());
        }
        return false;
    }

    // Check if email exists
    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error checking email: " + e.getMessage());
        }
        return false;
    }

    // Get user by ID
    public User getUserById(int userId) {
        String sql = "SELECT user_id, username, email, role, first_name, last_name, is_active " +
                "FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                User user = new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("role"),
                        rs.getString("first_name"),
                        rs.getString("last_name")
                );
                user.setActive(rs.getBoolean("is_active"));
                return user;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error getting user: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // Get all users (for admin)
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT user_id, username, email, role, first_name, last_name, is_active FROM users ORDER BY username";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                User user = new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("role"),
                        rs.getString("first_name"),
                        rs.getString("last_name")
                );
                user.setActive(rs.getBoolean("is_active"));
                users.add(user);
            }
            System.out.println("✅ Loaded " + users.size() + " users from database");

        } catch (SQLException e) {
            System.err.println("❌ Error getting users: " + e.getMessage());
            e.printStackTrace();
        }
        return users;
    }

    // Search users by username or email
    public List<User> searchUsers(String query) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT user_id, username, email, role, first_name, last_name, is_active " +
                "FROM users WHERE username LIKE ? OR email LIKE ? OR first_name LIKE ? OR last_name LIKE ? " +
                "ORDER BY username";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + query + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            stmt.setString(4, searchPattern);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                User user = new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("role"),
                        rs.getString("first_name"),
                        rs.getString("last_name")
                );
                user.setActive(rs.getBoolean("is_active"));
                users.add(user);
            }
            System.out.println("✅ Found " + users.size() + " users for query: " + query);

        } catch (SQLException e) {
            System.err.println("❌ Error searching users: " + e.getMessage());
            e.printStackTrace();
        }
        return users;
    }

    // Toggle user active status
    public boolean toggleUserStatus(int userId, boolean isActive) {
        String sql = "UPDATE users SET is_active = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, isActive);
            stmt.setInt(2, userId);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                String status = isActive ? "activated" : "deactivated";
                System.out.println("✅ Admin: " + status + " user ID " + userId);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error toggling user status: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Change user role
    public boolean changeUserRole(int userId, String newRole) {
        String sql = "UPDATE users SET role = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newRole);
            stmt.setInt(2, userId);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Admin: Changed user ID " + userId + " role to " + newRole);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error changing user role: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Delete user
    public boolean deleteUser(int userId) {
        // First delete user favorites to maintain referential integrity
        String deleteFavoritesSql = "DELETE FROM user_favorites WHERE user_id = ?";
        String deleteUserSql = "DELETE FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // Start transaction

            // Delete from favorites first
            try (PreparedStatement stmt1 = conn.prepareStatement(deleteFavoritesSql)) {
                stmt1.setInt(1, userId);
                stmt1.executeUpdate();
            }

            // Then delete the user
            try (PreparedStatement stmt2 = conn.prepareStatement(deleteUserSql)) {
                stmt2.setInt(1, userId);
                int rowsAffected = stmt2.executeUpdate();

                if (rowsAffected > 0) {
                    conn.commit(); // Commit transaction
                    System.out.println("✅ Admin: Deleted user ID " + userId);
                    return true;
                } else {
                    conn.rollback(); // Rollback if no rows affected
                    return false;
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error deleting user: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Get user statistics
    public int getTotalUsersCount() {
        return getUsersCount("SELECT COUNT(*) FROM users");
    }

    public int getActiveUsersCount() {
        return getUsersCount("SELECT COUNT(*) FROM users WHERE is_active = TRUE");
    }

    public int getAdminUsersCount() {
        return getUsersCount("SELECT COUNT(*) FROM users WHERE role = 'ADMIN'");
    }

    private int getUsersCount(String sql) {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error getting users count: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    // ==================== PROFILE UPDATE METHOD ====================

    // Update user profile (email, first name, last name)
    public boolean updateUserProfile(int userId, String email, String firstName, String lastName) {
        String sql = "UPDATE users SET email = ?, first_name = ?, last_name = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, firstName);
            stmt.setString(3, lastName);
            stmt.setInt(4, userId);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Profile updated for user ID: " + userId);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error updating user profile: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Optional: Update user password
    public boolean updateUserPassword(int userId, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newPassword);
            stmt.setInt(2, userId);

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Password updated for user ID: " + userId);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error updating user password: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // Optional: Get user join date
    public String getUserJoinDate(int userId) {
        String sql = "SELECT date_joined FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Timestamp joinDate = rs.getTimestamp("date_joined");
                if (joinDate != null) {
                    // Format the date to a readable string
                    return joinDate.toLocalDateTime().toLocalDate().toString();
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error getting user join date: " + e.getMessage());
            e.printStackTrace();
        }
        return "Unknown";
    }
}