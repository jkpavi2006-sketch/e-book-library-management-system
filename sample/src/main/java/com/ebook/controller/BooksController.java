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

public class BooksController {

    @FXML private TableView<Book> booksTable;
    @FXML private TableColumn<Book, String> titleColumn;
    @FXML private TableColumn<Book, String> authorColumn;
    @FXML private TableColumn<Book, Integer> yearColumn;
    @FXML private TableColumn<Book, String> descriptionColumn;
    @FXML private TableColumn<Book, String> actionsColumn;

    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private Button clearButton;
    @FXML private Button backButton;
    @FXML private Label statusLabel;

    private BookDAO bookDAO = new BookDAO();
    private ObservableList<Book> booksList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        System.out.println("✅ BooksController initialized");

        // Debug: Check if FXML elements are injected
        System.out.println("booksTable: " + (booksTable != null ? "FOUND" : "NULL"));
        System.out.println("titleColumn: " + (titleColumn != null ? "FOUND" : "NULL"));
        System.out.println("searchField: " + (searchField != null ? "FOUND" : "NULL"));

        setupTableColumns();
        setupEventHandlers();
        loadBooks();
    }

    private void setupTableColumns() {
        if (titleColumn == null) {
            System.err.println("❌ titleColumn is null! Check FXML fx:id");
            return;
        }

        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorColumn.setCellValueFactory(new PropertyValueFactory<>("author"));
        yearColumn.setCellValueFactory(new PropertyValueFactory<>("publicationYear"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));

        // Custom cell factory for actions
        actionsColumn.setCellFactory(column -> new TableCell<Book, String>() {
            private final Button viewButton = new Button("View");
            private final Button favoriteButton = new Button("❤️");

            {
                viewButton.setStyle("-fx-background-color: #17a2b8; -fx-text-fill: white; -fx-font-size: 12px;");
                favoriteButton.setStyle("-fx-background-color: #ffc107; -fx-text-fill: black; -fx-font-size: 12px;");

                viewButton.setOnAction(event -> {
                    Book book = getTableView().getItems().get(getIndex());
                    viewBookDetails(book);
                });

                favoriteButton.setOnAction(event -> {
                    Book book = getTableView().getItems().get(getIndex());
                    addToFavorites(book);
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox buttons = new HBox(5, viewButton, favoriteButton);
                    setGraphic(buttons);
                }
            }
        });
    }

    private void setupEventHandlers() {
        searchButton.setOnAction(e -> searchBooks());
        clearButton.setOnAction(e -> clearSearch());
        backButton.setOnAction(e -> goBackToDashboard());

        // Search on Enter key
        searchField.setOnAction(e -> searchBooks());
    }

    private void loadBooks() {
        try {
            List<Book> books = bookDAO.getAllBooks();
            booksList.setAll(books);
            booksTable.setItems(booksList);
            updateStatus("Loaded " + books.size() + " books");
            System.out.println("✅ Loaded " + books.size() + " books");

            // Debug: Show book IDs to verify they're loaded correctly
            for (Book book : books) {
                System.out.println("📚 Book: " + book.getTitle() + " (ID: " + book.getBookId() + ")");
            }
        } catch (Exception e) {
            System.err.println("❌ Error loading books: " + e.getMessage());
            updateStatus("Error loading books: " + e.getMessage());
        }
    }

    private void searchBooks() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            loadBooks();
            return;
        }

        try {
            ObservableList<Book> filteredBooks = FXCollections.observableArrayList();
            for (Book book : booksList) {
                if (book.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                        book.getAuthor().toLowerCase().contains(query.toLowerCase())) {
                    filteredBooks.add(book);
                }
            }
            booksTable.setItems(filteredBooks);
            updateStatus("Found " + filteredBooks.size() + " books matching '" + query + "'");
            System.out.println("🔍 Found " + filteredBooks.size() + " books for query: " + query);
        } catch (Exception e) {
            System.err.println("❌ Error searching books: " + e.getMessage());
            updateStatus("Error searching books: " + e.getMessage());
        }
    }

    private void clearSearch() {
        searchField.clear();
        loadBooks();
    }

    private void viewBookDetails(Book book) {
        System.out.println("📖 Viewing book: " + book.getTitle() + " (ID: " + book.getBookId() + ")");

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Book Details");
        alert.setHeaderText(book.getTitle());
        alert.setContentText(
                "Author: " + book.getAuthor() + "\n" +
                        "Publication Year: " + book.getPublicationYear() + "\n" +
                        "Description: " + book.getDescription() + "\n" +
                        "Book ID: " + book.getBookId() + "\n\n" +
                        "Download feature coming soon!"
        );
        alert.showAndWait();
    }

    private void addToFavorites(Book book) {
        System.out.println("❤️ Adding to favorites: " + book.getTitle() + " (ID: " + book.getBookId() + ")");

        User currentUser = LoginController.getCurrentUser();
        if (currentUser == null) {
            showAlert("Error", "Please login to add favorites");
            return;
        }

        boolean success = bookDAO.addToFavorites(currentUser.getUserId(), book.getBookId());

        if (success) {
            showAlert("Success", "Added '" + book.getTitle() + "' to favorites!");
        } else {
            showAlert("Info", "Book already in favorites!");
        }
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