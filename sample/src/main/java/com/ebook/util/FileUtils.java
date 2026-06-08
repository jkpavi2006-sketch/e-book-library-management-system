package com.ebook.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class FileUtils {
    public static final long MAX_FILE_SIZE = 50 * 1024 * 1024; // 50MB

    // Check if file is PDF
    public static boolean isPdfFile(String fileName) {
        if (fileName == null) return false;
        return fileName.toLowerCase().endsWith(".pdf");
    }

    // Format file size for display
    public static String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        else if (size < 1024 * 1024) return (size / 1024) + " KB";
        else return (size / (1024 * 1024)) + " MB";
    }

    // Save uploaded file to server
    public static String saveUploadedFile(File file, String fileName) throws IOException {
        // Create uploads directory if it doesn't exist
        Path uploadDir = Paths.get("uploads");
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }

        // Generate unique filename to avoid conflicts
        String uniqueFileName = System.currentTimeMillis() + "_" + fileName;
        Path targetPath = uploadDir.resolve(uniqueFileName);

        // Copy file to uploads directory
        Files.copy(file.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        System.out.println("✅ File saved: " + targetPath.toString());
        return targetPath.toString();
    }

    // Check if file exists and is readable
    public static boolean isFileValid(File file) {
        return file != null && file.exists() && file.canRead() && file.length() > 0;
    }

    // Get file extension
    public static String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }

    // Validate file before upload
    public static String validateFile(File file) {
        if (file == null) {
            return "No file selected";
        }

        if (!file.exists()) {
            return "File does not exist";
        }

        if (file.length() == 0) {
            return "File is empty";
        }

        if (file.length() > MAX_FILE_SIZE) {
            return "File size exceeds maximum limit of " + formatFileSize(MAX_FILE_SIZE);
        }

        if (!isPdfFile(file.getName())) {
            return "Only PDF files are allowed";
        }

        return null; // No errors
    }
}