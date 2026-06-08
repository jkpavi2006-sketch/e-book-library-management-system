package com.ebook.controller;

import com.ebook.dao.BookDAO;
import com.ebook.model.User;
import com.ebook.util.FileUtils; // Make sure this import exists
import com.ebook.util.SceneManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.List;

public class BookUploadController {

    @FXML private TextField titleField;
    @FXML private TextField authorField;
    @FXML private ComboBox<String> genreComboBox;
    @FXML private TextField yearField;
    @FXML private TextField publisherField;
    @FXML private TextField pageCountField;
    @FXML private TextArea descriptionArea;

    @FXML private Button browseButton;
    @FXML private Button uploadButton;
    @FXML private Button clearButton;
    @FXML private Button backButton;

    @FXML private Label fileNameLabel;
    @FXML private Label fileInfoLabel;
    @FXML private Label statusLabel;
    @FXML private ProgressBar progressBar;

    private BookDAO bookDAO = new BookDAO();
    private File selectedFile;

    @FXML
    public void initialize() {
        System.out.println("✅ BookUploadController initialized");
        setupEventHandlers();
        loadGenres();
        setupFormValidation();
    }

    private void setupEventHandlers() {
        browseButton.setOnAction(e -> browseFile());
        uploadButton.setOnAction(e -> uploadBook());
        clearButton.setOnAction(e -> clearForm());
        backButton.setOnAction(e -> goBackToAdmin());
    }

    private void loadGenres() {
        try {
            ObservableList<String> genres = FXCollections.observableArrayList(bookDAO.getAllGenres());
            genreComboBox.setItems(genres);
            System.out.println("✅ Loaded " + genres.size() + " genres for upload form");
        } catch (Exception e) {
            System.err.println("❌ Error loading genres: " + e.getMessage());
            updateStatus("Error loading genres");
        }
    }

    private void setupFormValidation() {
        // Real-time validation
        titleField.textProperty().addListener((observable, oldValue, newValue) -> validateForm());
        authorField.textProperty().addListener((observable, oldValue, newValue) -> validateForm());
        genreComboBox.valueProperty().addListener((observable, oldValue, newValue) -> validateForm());
        yearField.textProperty().addListener((observable, oldValue, newValue) -> validateForm());
    }

    private void validateForm() {
        boolean hasFile = selectedFile != null;
        boolean isValid = !titleField.getText().trim().isEmpty() &&
                !authorField.getText().trim().isEmpty() &&
                genreComboBox.getValue() != null &&
                !yearField.getText().trim().isEmpty() &&
                isNumeric(yearField.getText().trim()) &&
                hasFile;

        uploadButton.setDisable(!isValid);
    }

    private boolean isNumeric(String str) {
        try {
            Integer.parseInt(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void browseFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select PDF Book File");

        // Set extension filter for PDF files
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

            validateForm();
        }
    }

    private void uploadBook() {
        if (!validateAllFields()) {
            return;
        }

        try {
            // Show progress
            progressBar.setVisible(true);
            uploadButton.setDisable(true);
            updateStatus("Uploading book...");

            // Get form data
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            String genreName = genreComboBox.getValue();
            int genreId = bookDAO.getGenreIdByName(genreName);
            String description = descriptionArea.getText().trim();
            int publicationYear = Integer.parseInt(yearField.getText().trim());
            String publisher = publisherField.getText().trim();
            int pageCount = pageCountField.getText().isEmpty() ? 0 : Integer.parseInt(pageCountField.getText().trim());

            // Get current user (uploader)
            User currentUser = LoginController.getCurrentUser();
            int uploadedBy = currentUser != null ? currentUser.getUserId() : 1;

            // Save file to server
            String filePath = FileUtils.saveUploadedFile(selectedFile, selectedFile.getName());
            long fileSize = selectedFile.length();
            String fileType = "application/pdf";

            // Add book to database
            boolean success = bookDAO.addBook(title, author, genreId, description,
                    publicationYear, publisher, pageCount,
                    uploadedBy, filePath, fileSize, fileType);

            if (success) {
                showAlert("Success", "Book '" + title + "' uploaded successfully!\n\n" +
                        "File: " + selectedFile.getName() + "\n" +
                        "Size: " + FileUtils.formatFileSize(fileSize));
                clearForm();
                updateStatus("Book uploaded successfully!");
            } else {
                showAlert("Error", "Failed to upload book. Please try again.");
                updateStatus("Upload failed");
            }

        } catch (Exception e) {
            System.err.println("❌ Error uploading book: " + e.getMessage());
            showAlert("Upload Error", "An error occurred while uploading: " + e.getMessage());
            updateStatus("Upload error: " + e.getMessage());
        } finally {
            progressBar.setVisible(false);
            uploadButton.setDisable(false);
        }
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
            int currentYear = java.time.Year.now().getValue();
            if (year <= 0 || year > currentYear + 5) {
                errors.append("• Publication year must be between 1 and " + (currentYear + 5) + "\n");
            }
        }

        if (selectedFile == null) {
            errors.append("• Please select a PDF file\n");
        }

        if (!pageCountField.getText().isEmpty() && !isNumeric(pageCountField.getText().trim())) {
            errors.append("• Page count must be a number\n");
        }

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
        uploadButton.setDisable(true);
        updateStatus("Form cleared");
    }

    private void goBackToAdmin() {
        System.out.println("🔙 Returning to admin panel");
        SceneManager.switchToScene("admin-books");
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