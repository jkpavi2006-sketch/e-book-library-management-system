package com.ebook.controller;

import com.ebook.dao.UserDAO;
import com.ebook.model.User;
import com.ebook.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Hyperlink forgotPasswordLink;
    @FXML private VBox loginForm;
    @FXML private VBox signupForm;
    @FXML private TextField signupUsername;
    @FXML private TextField signupEmail;
    @FXML private PasswordField signupPassword;
    @FXML private Button showSignupButton;
    @FXML private Button showLoginButton;
    @FXML private Button signupButton;

    private static User currentUser;
    private UserDAO userDAO = new UserDAO();

    @FXML
    public void initialize() {
        System.out.println("LoginController initialized");

        // Set test values
        usernameField.setText("admin");
        passwordField.setText("admin123");

        // Ensure login form is visible
        showLoginForm();
    }

    @FXML
    private void handleLogin() {
        System.out.println("LOGIN button clicked!");

        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Error", "Please enter both username and password");
            return;
        }

        try {
            User user = userDAO.authenticateUser(username, password);
            if (user != null) {
                currentUser = user;
                showAlert("Success", "Welcome " + user.getFirstName() + " " + user.getLastName() + "!");

                // Switch to dashboard
                new Thread(() -> {
                    try {
                        Thread.sleep(500);
                        javafx.application.Platform.runLater(() -> {
                            SceneManager.switchToScene("dashboard");
                        });
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }).start();
            } else {
                showAlert("Login Failed", "Invalid username or password");
                passwordField.clear();
            }
        } catch (Exception e) {
            showAlert("Error", "Login failed: " + e.getMessage());
        }
    }

    @FXML
    private void handleSignup() {
        System.out.println("SIGNUP button clicked!");

        String username = signupUsername.getText().trim();
        String email = signupEmail.getText().trim();
        String password = signupPassword.getText();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showAlert("Error", "Please fill all fields");
            return;
        }

        try {
            if (userDAO.usernameExists(username)) {
                showAlert("Error", "Username already exists");
                return;
            }

            if (userDAO.emailExists(email)) {
                showAlert("Error", "Email already registered");
                return;
            }

            if (userDAO.createUser(username, email, password, "New", "User")) {
                showAlert("Success", "Account created successfully!");
                signupUsername.clear();
                signupEmail.clear();
                signupPassword.clear();
                showLoginForm();
            } else {
                showAlert("Error", "Failed to create account");
            }
        } catch (Exception e) {
            showAlert("Error", "Signup failed: " + e.getMessage());
        }
    }

    @FXML
    private void handleForgotPassword() {
        System.out.println("FORGOT PASSWORD clicked!");
        showAlert("Password Reset", "Contact admin: admin@ebookhub.com");
    }

    @FXML
    private void showLoginForm() {
        System.out.println("Showing LOGIN form");
        loginForm.setVisible(true);
        loginForm.setManaged(true);
        signupForm.setVisible(false);
        signupForm.setManaged(false);
    }

    @FXML
    private void showSignupForm() {
        System.out.println("Showing SIGNUP form");
        loginForm.setVisible(false);
        loginForm.setManaged(false);
        signupForm.setVisible(true);
        signupForm.setManaged(true);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void clearCurrentUser() {
        currentUser = null;
    }
}