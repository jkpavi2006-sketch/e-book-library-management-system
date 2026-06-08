package com.ebook.controller;

import com.ebook.dao.BookDAO;
import com.ebook.dao.UserDAO;
import com.ebook.model.User;
import com.ebook.util.SceneManager;
import com.ebook.util.ThemeManager;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.layout.StackPane;

import java.util.Optional;

public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label totalBooksLabel;
    @FXML private Label favoritesCountLabel;
    @FXML private Label downloadsCountLabel;
    @FXML private Button logoutButton;
    @FXML private Button booksButton;
    @FXML private Button favoritesButton;
    @FXML private Button profileButton;
    @FXML private Button adminButton;
    @FXML private StackPane contentArea;
    @FXML private MenuBar menuBar; // NEW: Added for theme menu

    private BookDAO bookDAO = new BookDAO();
    private UserDAO userDAO = new UserDAO();

    @FXML
    public void initialize() {
        System.out.println("✅ DashboardController initialized");
        setupEventHandlers();
        setupThemeMenu(); // NEW: Added theme menu setup
        loadUserData();
        loadStatistics();
    }

    private void setupEventHandlers() {
        // Debug: Test if button click is detected
        booksButton.setOnAction(e -> {
            System.out.println("🎯 Browse Books button clicked!");
            showBooks();
        });

        logoutButton.setOnAction(e -> {
            System.out.println("🎯 Logout button clicked!");
            handleLogout();
        });

        favoritesButton.setOnAction(e -> {
            System.out.println("🎯 Favorites button clicked!");
            showFavorites();
        });

        profileButton.setOnAction(e -> {
            System.out.println("🎯 Profile button clicked!");
            showProfile();
        });

        adminButton.setOnAction(e -> {
            System.out.println("🎯 Admin button clicked!");
            showAdminPanel();
        });
    }

    // NEW: Theme menu setup method
    private void setupThemeMenu() {
        System.out.println("🎨 Setting up theme menu...");

        // Create theme menu
        Menu themeMenu = new Menu("Theme");

        // Create dark mode toggle item
        CheckMenuItem darkModeItem = new CheckMenuItem("Dark Mode");
        darkModeItem.setSelected(ThemeManager.isDarkMode());

        darkModeItem.setOnAction(e -> {
            SceneManager.toggleTheme();
            darkModeItem.setSelected(ThemeManager.isDarkMode());
            System.out.println("🎨 Theme toggled. Dark mode: " + ThemeManager.isDarkMode());
        });

        themeMenu.getItems().add(darkModeItem);

        // Add theme menu to menu bar if it exists
        if (menuBar != null) {
            menuBar.getMenus().add(themeMenu);
            System.out.println("✅ Theme menu added to menu bar");
        } else {
            System.out.println("⚠️ MenuBar not found in FXML. Theme menu will not be visible.");
        }
    }

    private void loadUserData() {
        User currentUser = LoginController.getCurrentUser();
        if (currentUser != null) {
            String welcomeMessage = "Welcome, " + currentUser.getFirstName() + " " + currentUser.getLastName();
            welcomeLabel.setText(welcomeMessage);

            // Show admin button only for ADMIN users
            if ("ADMIN".equals(currentUser.getRole())) {
                adminButton.setVisible(true);
                System.out.println("👑 Admin user detected - showing admin panel");
            }

            System.out.println("👋 " + welcomeMessage);
        } else {
            welcomeLabel.setText("Welcome to E-Book Library!");
            System.out.println("⚠️ No current user found");
        }
    }

    private void loadStatistics() {
        try {
            User currentUser = LoginController.getCurrentUser();

            // Get total books count
            int totalBooks = bookDAO.getAllBooks().size();
            totalBooksLabel.setText(String.valueOf(totalBooks));

            // Get favorites count
            int favoritesCount = 0;
            if (currentUser != null) {
                favoritesCount = bookDAO.getFavoritesCount(currentUser.getUserId());
            }
            favoritesCountLabel.setText(String.valueOf(favoritesCount));

            // Get total downloads count (using the new method from BookDAO)
            int totalDownloads = bookDAO.getTotalDownloadsCount();
            downloadsCountLabel.setText(String.valueOf(totalDownloads));

            System.out.println("📊 Loaded statistics: " + totalBooks + " books, " + favoritesCount + " favorites, " + totalDownloads + " downloads");

        } catch (Exception e) {
            System.err.println("❌ Error loading statistics: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // These methods are called from FXML onAction
    @FXML
    public void handleLogout() {
        System.out.println("🚪 Logging out...");

        // Confirmation dialog for logout
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Logout");
        alert.setHeaderText("Logout from E-Book Library");
        alert.setContentText("Are you sure you want to logout?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            LoginController.clearCurrentUser();
            SceneManager.switchToScene("login");
        }
    }

    @FXML
    public void showBooks() {
        System.out.println("📖 Switching to books view...");
        SceneManager.switchToScene("books");
    }

    @FXML
    public void showFavorites() {
        System.out.println("❤️ Switching to favorites view...");
        SceneManager.switchToScene("favorites");
    }

    @FXML
    public void showProfile() {
        System.out.println("👤 Switching to profile view...");
        SceneManager.switchToScene("user-profile");
    }

    @FXML
    public void showAdminPanel() {
        System.out.println("⚙️ Showing admin panel...");
        User currentUser = LoginController.getCurrentUser();
        if (currentUser != null && "ADMIN".equals(currentUser.getRole())) {
            // Create a choice dialog for admin options
            ChoiceDialog<String> dialog = new ChoiceDialog<>("Book Management", "Book Management", "User Management");
            dialog.setTitle("Admin Panel");
            dialog.setHeaderText("Choose Management Option");
            dialog.setContentText("Select what you want to manage:");

            // Show the dialog and handle the choice
            Optional<String> result = dialog.showAndWait();
            if (result.isPresent()) {
                String choice = result.get();
                if ("User Management".equals(choice)) {
                    System.out.println("👥 Switching to user management...");
                    SceneManager.switchToScene("admin-users");
                } else {
                    System.out.println("📚 Switching to book management...");
                    SceneManager.switchToScene("admin-books");
                }
            } else {
                System.out.println("❌ Admin panel selection cancelled");
            }
        } else {
            showMessage("Access Denied", "Access denied. Admin privileges required.");
        }
    }

    private void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}