package com.ebook.model;

public class Book {
    private int bookId;
    private String title;
    private String author;
    private int genreId;
    private String description;
    private int publicationYear;
    private String filePath;
    private long fileSize;
    private String fileType;

    // Default constructor
    public Book() {}

    // Constructor with parameters
    public Book(int bookId, String title, String author, int genreId, String description, int publicationYear) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.genreId = genreId;
        this.description = description;
        this.publicationYear = publicationYear;
    }

    // Getters and Setters
    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public int getGenreId() { return genreId; }
    public void setGenreId(int genreId) { this.genreId = genreId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getPublicationYear() { return publicationYear; }
    public void setPublicationYear(int publicationYear) { this.publicationYear = publicationYear; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    // Dummy property for table actions column
    public String getDummy() { return ""; }

    // Helper method to check if book has a file
    public boolean hasFile() {
        return filePath != null && !filePath.isEmpty();
    }

    // Helper method to format file size for display
    public String getFormattedFileSize() {
        if (fileSize < 1024) return fileSize + " B";
        else if (fileSize < 1024 * 1024) return (fileSize / 1024) + " KB";
        else return (fileSize / (1024 * 1024)) + " MB";
    }
}