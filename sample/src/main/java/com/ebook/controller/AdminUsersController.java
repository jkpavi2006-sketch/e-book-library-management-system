package com.ebook.controller;

import com.ebook.dao.UserDAO;
import com.ebook.model.User;
import com.ebook.util.SceneManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.util.List;

public class AdminUsersController {

    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Integer> idColumn;
    @FXML private TableColumn<User, String> usernameColumn;
    @FXML private TableColumn<User, String> emailColumn;
    @FXML private TableColumn<User, String> nameColumn;
    @FXML private TableColumn<User, String> roleColumn;
    @FXML private TableColumn<User, String> statusColumn;
    @FXML private TableColumn<User, String> actionsColumn;

    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private Button clearButton;
    @FXML private Button backButton;
    @FXML private Button refreshButton;
    @FXML private Button booksButton;

    @FXML private Label totalUsersLabel;
    @FXML private Label activeUsersLabel;
    @FXML private Label adminUsersLabel;
    @FXML private Label statusLabel;

    private UserDAO userDAO = new UserDAO();
    private ObservableList<User> usersList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        System.out.println("✅ AdminUsersController initialized");
        setupTableColumns();
        setupEventHandlers();
        loadUsers();
        loadStatistics();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("userId"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Actions column
        actionsColumn.setCellFactory(column -> new TableCell<User, String>() {
            private final Button toggleButton = new Button();
            private final Button roleButton = new Button("👑 Role");
            private final Button deleteButton = new Button("🗑️ Delete");

            {
                roleButton.setStyle("-fx-background-color: #ffc107; -fx-text-fill: black; -fx-font-size: 12px;");
                deleteButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-size: 12px;");

                toggleButton.setOnAction(event -> {
                    User user = getTableView().getItems().get(getIndex());
                    toggleUserStatus(user);
                });

                roleButton.setOnAction(event -> {
                    User user = getTableView().getItems().get(getIndex());
                    changeUserRole(user);
                });

                deleteButton.setOnAction(event -> {
                    User user = getTableView().getItems().get(getIndex());
                    deleteUser(user);
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    User user = getTableView().getItems().get(getIndex());

                    // Update toggle button based on current status
                    if (user.isActive()) {
                        toggleButton.setText("🔒 Disable");
                        toggleButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-size: 12px;");
                    } else {
                        toggleButton.setText("✅ Enable");
                        toggleButton.setStyle("-fx-background-color: #28a745; -fx-text-fill: white; -fx-font-size: 12px;");
                    }

                    HBox buttons = new HBox(5, toggleButton, roleButton, deleteButton);
                    setGraphic(buttons);
                }
            }
        });
    }

    private void setupEventHandlers() {
        searchButton.setOnAction(e -> searchUsers());
        clearButton.setOnAction(e -> clearSearch());
        backButton.setOnAction(e -> goBackToDashboard());
        refreshButton.setOnAction(e -> refreshData());
        booksButton.setOnAction(e -> goToBooksManagement());

        // Search on Enter key
        searchField.setOnAction(e -> searchUsers());
    }

    private void loadUsers() {
        try {
            List<User> users = userDAO.getAllUsers();
            usersList.setAll(users);
            usersTable.setItems(usersList);
            updateStatus("Loaded " + users.size() + " users");
            System.out.println("✅ Admin: Loaded " + users.size() + " users");
        } catch (Exception e) {
            System.err.println("❌ Error loading users: " + e.getMessage());
            updateStatus("Error loading users: " + e.getMessage());
        }
    }

    private void loadStatistics() {
        try {
            int totalUsers = userDAO.getTotalUsersCount();
            int activeUsers = userDAO.getActiveUsersCount();
            int adminUsers = userDAO.getAdminUsersCount();

            totalUsersLabel.setText(String.valueOf(totalUsers));
            activeUsersLabel.setText(String.valueOf(activeUsers));
            adminUsersLabel.setText(String.valueOf(adminUsers));

            System.out.println("📊 User statistics: " + totalUsers + " total, " + activeUsers + " active, " + adminUsers + " admin");
        } catch (Exception e) {
            System.err.println("❌ Error loading statistics: " + e.getMessage());
        }
    }

    private void searchUsers() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            loadUsers();
            return;
        }

        try {
            List<User> users = userDAO.searchUsers(query);
            usersList.setAll(users);
            usersTable.setItems(usersList);
            updateStatus("Found " + users.size() + " users matching '" + query + "'");
            System.out.println("🔍 Found " + users.size() + " users for query: " + query);
        } catch (Exception e) {
            System.err.println("❌ Error searching users: " + e.getMessage());
            updateStatus("Error searching users: " + e.getMessage());
        }
    }

    private void clearSearch() {
        searchField.clear();
        loadUsers();
    }

    private void refreshData() {
        loadUsers();
        loadStatistics();
        updateStatus("Data refreshed");
    }

    private void toggleUserStatus(User user) {
        String action = user.isActive() ? "disable" : "enable";

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm User " + (user.isActive() ? "Deactivation" : "Activation"));
        alert.setHeaderText((user.isActive() ? "Disable" : "Enable") + " User");
        alert.setContentText("Are you sure you want to " + action + " user '" + user.getUsername() + "'?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean success = userDAO.toggleUserStatus(user.getUserId(), !user.isActive());
                if (success) {
                    showAlert("Success", "User '" + user.getUsername() + "' " + (user.isActive() ? "disabled" : "enabled") + " successfully!");
                    refreshData();
                } else {
                    showAlert("Error", "Failed to update user status");
                }
            }
        });
    }

    private void changeUserRole(User user) {
        String currentRole = user.getRole();
        String newRole = currentRole.equals("ADMIN") ? "USER" : "ADMIN";

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Change User Role");
        alert.setHeaderText("Change Role for " + user.getUsername());
        alert.setContentText("Change role from " + currentRole + " to " + newRole + "?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean success = userDAO.changeUserRole(user.getUserId(), newRole);
                if (success) {
                    showAlert("Success", "User '" + user.getUsername() + "' role changed to " + newRole + "!");
                    refreshData();
                } else {
                    showAlert("Error", "Failed to change user role");
                }
            }
        });
    }

    private void deleteUser(User user) {
        // Prevent admin from deleting themselves
        User currentUser = LoginController.getCurrentUser();
        if (currentUser != null && currentUser.getUserId() == user.getUserId()) {
            showAlert("Error", "You cannot delete your own account!");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm User Deletion");
        alert.setHeaderText("Delete User");
        alert.setContentText("Are you sure you want to permanently delete user '" + user.getUsername() + "'? This action cannot be undone.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean success = userDAO.deleteUser(user.getUserId());
                if (success) {
                    showAlert("Success", "User '" + user.getUsername() + "' deleted successfully!");
                    refreshData();
                } else {
                    showAlert("Error", "Failed to delete user");
                }
            }
        });
    }

    private void goToBooksManagement() {
        System.out.println("📚 Switching to book management");
        SceneManager.switchToScene("admin-books");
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