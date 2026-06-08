package com.ebook.controller;

import com.ebook.dao.BookDAO;
import com.ebook.model.Book;
import com.ebook.util.SceneManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.util.List;

public class AdminBooksController {

    @FXML private TableView<Book> booksTable;
    @FXML private TableColumn<Book, Integer> idColumn;
    @FXML private TableColumn<Book, String> titleColumn;
    @FXML private TableColumn<Book, String> authorColumn;
    @FXML private TableColumn<Book, Integer> yearColumn;
    @FXML private TableColumn<Book, String> statusColumn;
    @FXML private TableColumn<Book, String> actionsColumn;

    @FXML private Button addBookButton;
    @FXML private Button backButton;
    @FXML private Button refreshButton;
    @FXML private Label statusLabel;

    private BookDAO bookDAO = new BookDAO();
    private ObservableList<Book> booksList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        System.out.println("✅ AdminBooksController initialized");
        setupTableColumns();
        setupEventHandlers();
        loadBooks();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("bookId"));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorColumn.setCellValueFactory(new PropertyValueFactory<>("author"));
        yearColumn.setCellValueFactory(new PropertyValueFactory<>("publicationYear"));

        // Status column
        statusColumn.setCellFactory(column -> new TableCell<Book, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                    setStyle("");
                } else {
                    setText("Available");
                    setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold;");
                }
            }
        });

        // Actions column
        actionsColumn.setCellFactory(column -> new TableCell<Book, String>() {
            private final Button editButton = new Button("✏️ Edit");
            private final Button deleteButton = new Button("🗑️ Delete");
            private final Button toggleButton = new Button("🔒 Disable");

            {
                editButton.setStyle("-fx-background-color: #17a2b8; -fx-text-fill: white; -fx-font-size: 12px;");
                deleteButton.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-size: 12px;");
                toggleButton.setStyle("-fx-background-color: #ffc107; -fx-text-fill: black; -fx-font-size: 12px;");

                editButton.setOnAction(event -> {
                    Book book = getTableView().getItems().get(getIndex());
                    editBook(book);
                });

                deleteButton.setOnAction(event -> {
                    Book book = getTableView().getItems().get(getIndex());
                    deleteBook(book);
                });

                toggleButton.setOnAction(event -> {
                    Book book = getTableView().getItems().get(getIndex());
                    toggleBookStatus(book);
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox buttons = new HBox(5, editButton, deleteButton, toggleButton);
                    setGraphic(buttons);
                }
            }
        });
    }

    private void setupEventHandlers() {
        addBookButton.setOnAction(e -> addNewBook());
        backButton.setOnAction(e -> goBackToDashboard());
        refreshButton.setOnAction(e -> loadBooks());
    }

    private void loadBooks() {
        try {
            // Use getAllBooksForAdmin instead of getAllBooks to see all books
            List<Book> books = bookDAO.getAllBooksForAdmin();
            booksList.setAll(books);
            booksTable.setItems(booksList);
            updateStatus("Loaded " + books.size() + " books (including unavailable)");
            System.out.println("✅ Admin: Loaded " + books.size() + " books");
        } catch (Exception e) {
            System.err.println("❌ Error loading books: " + e.getMessage());
            updateStatus("Error loading books: " + e.getMessage());
        }
    }

    // ================ YOUR SPECIFIC METHODS ================

    private void addNewBook() {
        System.out.println("➕ Add new book clicked");
        showBookForm(null);
    }

    private void editBook(Book book) {
        System.out.println("✏️ Edit book: " + book.getTitle());
        showBookForm(book);
    }

    private void deleteBook(Book book) {
        System.out.println("🗑️ Delete book: " + book.getTitle());

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Delete Book");
        alert.setContentText("Are you sure you want to delete '" + book.getTitle() + "'? This action cannot be undone.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                boolean success = bookDAO.deleteBook(book.getBookId());
                if (success) {
                    showAlert("Success", "Book '" + book.getTitle() + "' deleted successfully!");
                    loadBooks(); // Refresh the list
                } else {
                    showAlert("Error", "Failed to delete book '" + book.getTitle() + "'");
                }
            }
        });
    }

    private void toggleBookStatus(Book book) {
        System.out.println("🔒 Toggle book status: " + book.getTitle());

        // For now, we'll just disable the book
        // Later you can check current status and toggle accordingly
        boolean success = bookDAO.toggleBookAvailability(book.getBookId(), false);
        if (success) {
            showAlert("Success", "Book '" + book.getTitle() + "' has been disabled!");
            loadBooks(); // Refresh the list
        } else {
            showAlert("Error", "Failed to update book status");
        }
    }

    // Placeholder for book form (to be implemented later)
    private void showBookForm(Book book) {
        try {
            System.out.println("📝 Opening book form for: " + (book != null ? book.getTitle() : "New Book"));
            SceneManager.switchToScene("book-form", book);
        } catch (Exception e) {
            System.err.println("❌ Error loading book form: " + e.getMessage());
            showAlert("Error", "Could not load book form: " + e.getMessage());
        }
    }
    // ================ END OF YOUR SPECIFIC METHODS ================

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