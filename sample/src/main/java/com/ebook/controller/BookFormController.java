package com.ebook.controller;

import com.ebook.dao.BookDAO;
import com.ebook.model.Book;
import com.ebook.model.User;
import com.ebook.util.FileUtils;
import com.ebook.util.SceneManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.File;

public class BookFormController {

    @FXML private Label formTitle;
    @FXML private TextField titleField;
    @FXML private TextField authorField;
    @FXML private ComboBox<String> genreComboBox;
    @FXML private TextField yearField;
    @FXML private TextField publisherField;
    @FXML private TextField pageCountField;
    @FXML private TextArea descriptionArea;

    // NEW: File upload components
    @FXML private Button browseButton;
    @FXML private Label fileNameLabel;
    @FXML private Label fileInfoLabel;
    @FXML private ProgressBar progressBar;

    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    @FXML private Button clearButton;
    @FXML private Label statusLabel;

    private BookDAO bookDAO = new BookDAO();
    private Book currentBook;
    private boolean isEditMode = false;
    private File selectedFile; // NEW: Store selected file

    @FXML
    public void initialize() {
        System.out.println("✅ BookFormController initialized");
        setupEventHandlers();
        loadGenres();
        setupFormValidation();
    }

    public void setBookData(Book book) {
        if (book != null) {
            this.currentBook = book;
            this.isEditMode = true;
            formTitle.setText("Edit Book: " + book.getTitle());
            populateForm(book);
            System.out.println("✅ BookFormController: Loaded book for editing - " + book.getTitle());
        } else {
            this.isEditMode = false;
            formTitle.setText("Add New Book");
            clearForm();
            System.out.println("✅ BookFormController: Ready for new book");
        }
    }

    private void setupEventHandlers() {
        saveButton.setOnAction(e -> saveBook());
        cancelButton.setOnAction(e -> cancel());
        clearButton.setOnAction(e -> clearForm());
        browseButton.setOnAction(e -> browseFile()); // NEW: File browse handler
    }

    private void loadGenres() {
        try {
            ObservableList<String> genres = FXCollections.observableArrayList(bookDAO.getAllGenres());
            genreComboBox.setItems(genres);
            System.out.println("✅ Loaded " + genres.size() + " genres");
        } catch (Exception e) {
            System.err.println("❌ Error loading genres: " + e.getMessage());
            updateStatus("Error loading genres");
        }
    }

    private void setupFormValidation() {
        titleField.textProperty().addListener((observable, oldValue, newValue) -> validateForm());
        authorField.textProperty().addListener((observable, oldValue, newValue) -> validateForm());
        genreComboBox.valueProperty().addListener((observable, oldValue, newValue) -> validateForm());
        yearField.textProperty().addListener((observable, oldValue, newValue) -> validateForm());
    }

    private void validateForm() {
        boolean isValid = !titleField.getText().trim().isEmpty() &&
                !authorField.getText().trim().isEmpty() &&
                genreComboBox.getValue() != null &&
                !yearField.getText().trim().isEmpty() &&
                isNumeric(yearField.getText().trim()) &&
                Integer.parseInt(yearField.getText().trim()) > 0;

        saveButton.setDisable(!isValid);
    }

    private boolean isNumeric(String str) {
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // NEW: File browsing method
    private void browseFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select PDF Book File");

        FileChooser.ExtensionFilter pdfFilter = new FileChooser.ExtensionFilter(
                "PDF Files (*.pdf)", "*.pdf");
        fileChooser.getExtensionFilters().add(pdfFilter);

        selectedFile = fileChooser.showOpenDialog(null);

        if (selectedFile != null) {
            // Validate file type
            if (!FileUtils.isPdfFile(selectedFile.getName())) {
                showAlert("Invalid File", "Please select a PDF file.");
                selectedFile = null;
                return;
            }

            // Validate file size
            if (selectedFile.length() > FileUtils.MAX_FILE_SIZE) {
                showAlert("File Too Large", "File size exceeds maximum limit of 50MB.");
                selectedFile = null;
                return;
            }

            // Update UI with file information
            fileNameLabel.setText(selectedFile.getName());
            fileInfoLabel.setText(FileUtils.formatFileSize(selectedFile.length()));

            System.out.println("✅ Selected file: " + selectedFile.getName() +
                    " (" + FileUtils.formatFileSize(selectedFile.length()) + ")");
        }
    }

    private void populateForm(Book book) {
        titleField.setText(book.getTitle());
        authorField.setText(book.getAuthor());

        if (!genreComboBox.getItems().isEmpty()) {
            genreComboBox.setValue(genreComboBox.getItems().get(0));
        }

        yearField.setText(String.valueOf(book.getPublicationYear()));
        descriptionArea.setText(book.getDescription());
        publisherField.setText("Unknown Publisher");
        pageCountField.setText("0");

        // NEW: For edit mode, show existing file info if any
        if (book.hasFile()) {
            fileNameLabel.setText("File: " + book.getFormattedFileSize());
            fileInfoLabel.setText("Existing file attached");
        }
    }

    private void saveBook() {
        if (!validateAllFields()) {
            return;
        }

        try {
            // Show progress
            progressBar.setVisible(true);
            saveButton.setDisable(true);
            updateStatus("Saving book...");

            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            String genreName = genreComboBox.getValue();
            int genreId = bookDAO.getGenreIdByName(genreName);
            String description = descriptionArea.getText().trim();
            int publicationYear = Integer.parseInt(yearField.getText().trim());
            String publisher = publisherField.getText().trim();
            int pageCount = pageCountField.getText().isEmpty() ? 0 : Integer.parseInt(pageCountField.getText().trim());

            User currentUser = LoginController.getCurrentUser();
            int uploadedBy = currentUser != null ? currentUser.getUserId() : 1;

            boolean success;

            if (isEditMode && currentBook != null) {
                // Update existing book
                if (selectedFile != null) {
                    // NEW: Save file and update with file info
                    String filePath = FileUtils.saveUploadedFile(selectedFile, selectedFile.getName());
                    long fileSize = selectedFile.length();
                    String fileType = "application/pdf";

                    // You'll need to create an updateBook method that handles files
                    success = updateBookWithFile(currentBook.getBookId(), title, author, genreId,
                            description, publicationYear, publisher, pageCount,
                            filePath, fileSize, fileType);
                } else {
                    // Update without changing file
                    success = bookDAO.updateBook(currentBook.getBookId(), title, author, genreId,
                            description, publicationYear, publisher, pageCount);
                }
            } else {
                // Add new book
                if (selectedFile != null) {
                    // NEW: Save file and add with file info
                    String filePath = FileUtils.saveUploadedFile(selectedFile, selectedFile.getName());
                    long fileSize = selectedFile.length();
                    String fileType = "application/pdf";

                    success = bookDAO.addBook(title, author, genreId, description,
                            publicationYear, publisher, pageCount,
                            uploadedBy, filePath, fileSize, fileType);
                } else {
                    // Add without file (backward compatibility)
                    success = bookDAO.addBook(title, author, genreId, description,
                            publicationYear, publisher, pageCount, uploadedBy);
                }
            }

            if (success) {
                String action = isEditMode ? "updated" : "added";
                String fileInfo = selectedFile != null ? " with file attachment" : "";
                showAlert("Success", "Book '" + title + "' " + action + " successfully!" + fileInfo);
                goBackToAdmin();
            } else {
                showAlert("Error", "Failed to save book. Please try again.");
            }

        } catch (Exception e) {
            System.err.println("❌ Error saving book: " + e.getMessage());
            showAlert("Error", "An error occurred while saving the book: " + e.getMessage());
        } finally {
            progressBar.setVisible(false);
            saveButton.setDisable(false);
        }
    }

    // NEW: Method to update book with file (you need to add this to BookDAO)
    private boolean updateBookWithFile(int bookId, String title, String author, int genreId,
                                       String description, int publicationYear, String publisher, int pageCount,
                                       String filePath, long fileSize, String fileType) {
        // You'll need to implement this method in BookDAO
        // For now, we'll use the basic update
        return bookDAO.updateBook(bookId, title, author, genreId, description,
                publicationYear, publisher, pageCount);
    }

    private boolean validateAllFields() {
        StringBuilder errors = new StringBuilder();

        if (titleField.getText().trim().isEmpty()) {
            errors.append("• Title is required\n");
        }

        if (authorField.getText().trim().isEmpty()) {
            errors.append("• Author is required\n");
        }

        if (genreComboBox.getValue() == null) {
            errors.append("• Genre is required\n");
        }

        if (yearField.getText().trim().isEmpty()) {
            errors.append("• Publication year is required\n");
        } else if (!isNumeric(yearField.getText().trim())) {
            errors.append("• Publication year must be a number\n");
        } else {
            int year = Integer.parseInt(yearField.getText().trim());
            if (year <= 0 || year > java.time.Year.now().getValue() + 5) {
                errors.append("• Publication year must be valid\n");
            }
        }

        if (!pageCountField.getText().isEmpty() && !isNumeric(pageCountField.getText().trim())) {
            errors.append("• Page count must be a number\n");
        }

        // NEW: File is optional for now, but you can make it required by uncommenting:
        // if (selectedFile == null && !isEditMode) {
        //     errors.append("• Please select a PDF file\n");
        // }

        if (errors.length() > 0) {
            showAlert("Validation Error", "Please fix the following errors:\n\n" + errors.toString());
            return false;
        }

        return true;
    }

    private void clearForm() {
        titleField.clear();
        authorField.clear();
        genreComboBox.setValue(null);
        yearField.clear();
        publisherField.clear();
        pageCountField.clear();
        descriptionArea.clear();
        fileNameLabel.setText("No file selected");
        fileInfoLabel.setText("Select a PDF file to upload");
        selectedFile = null;
        progressBar.setVisible(false);
        updateStatus("Form cleared");
    }

    private void cancel() {
        System.out.println("❌ Book form cancelled");
        goBackToAdmin();
    }

    private void goBackToAdmin() {
        SceneManager.switchToScene("admin-books");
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