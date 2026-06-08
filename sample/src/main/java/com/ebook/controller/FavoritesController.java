package com.ebook.controller;

import com.ebook.dao.BookDAO;
import com.ebook.model.Book;
import com.ebook.model.User;
import com.ebook.util.SceneManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.util.List;

public class FavoritesController {

    @FXML private TableView<Book> favoritesTable;
    @FXML private TableColumn<Book, String> titleColumn;
    @FXML private TableColumn<Book, String> authorColumn;
    @FXML private TableColumn<Book, Integer> yearColumn;
    @FXML private TableColumn<Book, String> descriptionColumn;
    @FXML private TableColumn<Book, String> actionsColumn;

    @FXML private Button backButton;
    @FXML private Button browseButton;
    @FXML private Label statusLabel;

    private BookDAO bookDAO = new BookDAO();
    private ObservableList<Book> favoritesList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        System.out.println("✅ FavoritesController initialized");
        setupTableColumns();
        setupEventHandlers();
        loadFavorites();
    }

    private void setupTableColumns() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorColumn.setCellValueFactory(new PropertyValueFactory<>("author"));
        yearColumn.setCellValueFactory(new PropertyValueFactory<>("publicationYear"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));

        // Custom cell factory for actions
        actionsColumn.setCellFactory(column -> new TableCell<Book, String>() {
            private final Button viewButton = new Button("View");
            private final Button removeButton = new Button("🗑️");

            {
                viewButton.setStyle("-fx-background-color: #17a2b8; -fx-text-fill: white; -fx-font-size: 12px;");
                removeButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-size: 12px;");

                viewButton.setOnAction(event -> {
                    Book book = getTableView().getItems().get(getIndex());
                    viewBookDetails(book);
                });

                removeButton.setOnAction(event -> {
                    Book book = getTableView().getItems().get(getIndex());
                    removeFromFavorites(book);
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox buttons = new HBox(5, viewButton, removeButton);
                    setGraphic(buttons);
                }
            }
        });
    }

    private void setupEventHandlers() {
        backButton.setOnAction(e -> goBackToDashboard());
        browseButton.setOnAction(e -> browseBooks());
    }

    private void loadFavorites() {
        User currentUser = LoginController.getCurrentUser();
        if (currentUser == null) {
            updateStatus("Please login to view favorites");
            return;
        }

        try {
            List<Book> favorites = bookDAO.getUserFavorites(currentUser.getUserId());
            favoritesList.setAll(favorites);
            favoritesTable.setItems(favoritesList);
            updateStatus("Loaded " + favorites.size() + " favorite books");
            System.out.println("✅ Loaded " + favorites.size() + " favorites");
        } catch (Exception e) {
            System.err.println("❌ Error loading favorites: " + e.getMessage());
            updateStatus("Error loading favorites: " + e.getMessage());
        }
    }

    private void removeFromFavorites(Book book) {
        User currentUser = LoginController.getCurrentUser();
        if (currentUser == null) {
            showAlert("Error", "Please login to manage favorites");
            return;
        }

        boolean success = bookDAO.removeFromFavorites(currentUser.getUserId(), book.getBookId());
        if (success) {
            showAlert("Success", "Removed '" + book.getTitle() + "' from favorites");
            loadFavorites(); // Refresh the list
        } else {
            showAlert("Error", "Failed to remove from favorites");
        }
    }

    private void viewBookDetails(Book book) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Book Details");
        alert.setHeaderText(book.getTitle());
        alert.setContentText(
                "Author: " + book.getAuthor() + "\n" +
                        "Publication Year: " + book.getPublicationYear() + "\n" +
                        "Description: " + book.getDescription() + "\n\n" +
                        "This book is in your favorites!"
        );
        alert.showAndWait();
    }

    private void browseBooks() {
        System.out.println("📖 Switching to books view...");
        SceneManager.switchToScene("books");
    }

    private void goBackToDashboard() {
        System.out.println("🔙 Returning to dashboard");
        SceneManager.switchToScene("dashboard");
    }

    private void updateStatus(String message) {
        statusLabel.setText(message);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}