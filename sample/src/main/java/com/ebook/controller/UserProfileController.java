package com.ebook.controller;

import com.ebook.dao.BookDAO;
import com.ebook.dao.UserDAO;
import com.ebook.model.User;
import com.ebook.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;

import java.util.Optional;

public class UserProfileController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField roleField;
    @FXML private TextField joinDateField;

    @FXML private Label favoritesCountLabel;
    @FXML private Label downloadsCountLabel;
    @FXML private Label booksReadLabel;
    @FXML private Label statusLabel;

    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    @FXML private Button changePasswordButton;
    @FXML private Button backButton;
    @FXML private Button myFavoritesButton;

    private UserDAO userDAO = new UserDAO();
    private BookDAO bookDAO = new BookDAO();
    private User currentUser;

    @FXML
    public void initialize() {
        System.out.println("✅ UserProfileController initialized");
        setupEventHandlers();
        loadUserProfile();
        loadUserStatistics();
    }

    private void setupEventHandlers() {
        saveButton.setOnAction(e -> saveProfile());
        cancelButton.setOnAction(e -> cancel());
        changePasswordButton.setOnAction(e -> changePassword());
        backButton.setOnAction(e -> goBackToDashboard());
        myFavoritesButton.setOnAction(e -> goToFavorites());
    }

    private void loadUserProfile() {
        currentUser = LoginController.getCurrentUser();
        if (currentUser != null) {
            // Load fresh user data from database
            User freshUser = userDAO.getUserById(currentUser.getUserId());
            if (freshUser != null) {
                currentUser = freshUser;
            }

            usernameField.setText(currentUser.getUsername());
            emailField.setText(currentUser.getEmail());
            firstNameField.setText(currentUser.getFirstName());
            lastNameField.setText(currentUser.getLastName());
            roleField.setText(currentUser.getRole());

            // Get actual join date
            String joinDate = userDAO.getUserJoinDate(currentUser.getUserId());
            joinDateField.setText(joinDate);

            System.out.println("✅ Loaded profile for user: " + currentUser.getUsername());
        } else {
            showAlert("Error", "Please login to view your profile.");
            goBackToDashboard();
        }
    }

    private void loadUserStatistics() {
        if (currentUser != null) {
            try {
                int favoritesCount = bookDAO.getFavoritesCount(currentUser.getUserId());
                favoritesCountLabel.setText(String.valueOf(favoritesCount));

                // Placeholder for downloads and books read
                downloadsCountLabel.setText("0");
                booksReadLabel.setText("0");

                System.out.println("📊 Loaded statistics for user: " + favoritesCount + " favorites");
            } catch (Exception e) {
                System.err.println("❌ Error loading user statistics: " + e.getMessage());
            }
        }
    }

    private void saveProfile() {
        if (currentUser == null) {
            showAlert("Error", "No user logged in.");
            return;
        }

        String email = emailField.getText().trim();
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();

        // Basic validation
        if (email.isEmpty() || firstName.isEmpty() || lastName.isEmpty()) {
            showAlert("Validation Error", "Please fill in all fields.");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            showAlert("Validation Error", "Please enter a valid email address.");
            return;
        }

        // Check if email is already taken by another user
        if (!email.equals(currentUser.getEmail()) && userDAO.emailExists(email)) {
            showAlert("Error", "Email already exists. Please use a different email.");
            return;
        }

        // Update user profile
        boolean success = updateUserProfile(currentUser.getUserId(), email, firstName, lastName);
        if (success) {
            showAlert("Success", "Profile updated successfully!");
            updateStatus("Profile saved successfully");
        } else {
            showAlert("Error", "Failed to update profile. Please try again.");
        }
    }

    private boolean updateUserProfile(int userId, String email, String firstName, String lastName) {
        // Use the UserDAO method instead of direct SQL
        boolean success = userDAO.updateUserProfile(userId, email, firstName, lastName);

        if (success) {
            // Update current user object
            currentUser.setEmail(email);
            currentUser.setFirstName(firstName);
            currentUser.setLastName(lastName);
        }

        return success;
    }

    private void changePassword() {
        System.out.println("🔑 Change password clicked");

        // Create password change dialog
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Change Password");
        dialog.setHeaderText("Enter your new password");

        // Set the button types
        ButtonType changeButtonType = new ButtonType("Change", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(changeButtonType, ButtonType.CANCEL);

        // Create the password fields
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        PasswordField currentPassword = new PasswordField();
        currentPassword.setPromptText("Current Password");
        PasswordField newPassword = new PasswordField();
        newPassword.setPromptText("New Password");
        PasswordField confirmPassword = new PasswordField();
        confirmPassword.setPromptText("Confirm New Password");

        grid.add(new Label("Current Password:"), 0, 0);
        grid.add(currentPassword, 1, 0);
        grid.add(new Label("New Password:"), 0, 1);
        grid.add(newPassword, 1, 1);
        grid.add(new Label("Confirm Password:"), 0, 2);
        grid.add(confirmPassword, 1, 2);

        dialog.getDialogPane().setContent(grid);

        // Convert the result to a string when the change button is clicked
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == changeButtonType) {
                if (newPassword.getText().equals(confirmPassword.getText())) {
                    return newPassword.getText();
                } else {
                    showAlert("Error", "New passwords do not match!");
                    return null;
                }
            }
            return null;
        });

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newPass -> {
            showAlert("Password Change", "Password change feature coming soon!\n\nNew password would be: " + newPass);
        });
    }

    private void cancel() {
        System.out.println("❌ Profile editing cancelled");
        loadUserProfile(); // Reload original data
        updateStatus("Changes cancelled");
    }

    private void goToFavorites() {
        System.out.println("❤️ Going to favorites");
        SceneManager.switchToScene("favorites");
    }

    private void goBackToDashboard() {
        System.out.println("🔙 Returning to dashboard");
        SceneManager.switchToScene("dashboard");
    }

    private void updateStatus(String message) {
        statusLabel.setText("Status: " + message);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}