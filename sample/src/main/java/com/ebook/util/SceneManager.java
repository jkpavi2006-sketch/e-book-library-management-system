package com.ebook.util;

import com.ebook.controller.BookFormController;
import com.ebook.model.Book;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class SceneManager {
    private static Stage primaryStage;
    private static final String VIEW_PATH = "/com/ebook/view/";

    // Set the primary stage when application starts
    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
        System.out.println("✅ SceneManager: Primary stage set");

        // Apply theme when stage is set
        if (primaryStage.getScene() != null) {
            ThemeManager.applyTheme(primaryStage.getScene());
        }
    }

    // Original method without data passing (for backward compatibility)
    public static void switchToScene(String fxmlName) {
        switchToScene(fxmlName, null);
    }

    // New method with data passing support
    public static void switchToScene(String fxmlName, Object controllerData) {
        try {
            System.out.println("🔄 SceneManager: Switching to " + fxmlName +
                    (controllerData != null ? " with data" : ""));

            if (primaryStage == null) {
                System.err.println("❌ SceneManager: primaryStage is null! Cannot switch scene.");
                return;
            }

            String fxmlFile = VIEW_PATH + fxmlName + ".fxml";
            System.out.println("📁 Loading FXML: " + fxmlFile);

            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(fxmlFile));
            Parent root = loader.load();

            // Pass data to controller if needed
            if (controllerData != null) {
                Object controller = loader.getController();
                if (controller != null) {
                    passDataToController(controller, controllerData, fxmlName);
                } else {
                    System.err.println("⚠️ SceneManager: Controller is null for " + fxmlName);
                }
            }

            Scene scene = new Scene(root);

            // NEW: Apply current theme to new scene
            ThemeManager.applyTheme(scene);

            primaryStage.setScene(scene);
            primaryStage.setTitle("E-Book Library - " + capitalize(fxmlName));
            primaryStage.show();

            System.out.println("✅ SceneManager: Successfully loaded " + fxmlName +
                    (controllerData != null ? " with data passing" : ""));

        } catch (IOException e) {
            System.err.println("❌ SceneManager: Error loading " + fxmlName + ": " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("❌ SceneManager: Unexpected error loading " + fxmlName + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    // NEW: Toggle theme for current scene
    public static void toggleTheme() {
        if (primaryStage != null && primaryStage.getScene() != null) {
            ThemeManager.toggleTheme(primaryStage.getScene());
        }
    }

    // NEW: Set specific theme
    public static void setDarkMode(boolean enable) {
        if (primaryStage != null && primaryStage.getScene() != null) {
            ThemeManager.setDarkMode(enable, primaryStage.getScene());
        }
    }

    // Method to handle data passing to different controllers
    private static void passDataToController(Object controller, Object data, String fxmlName) {
        try {
            System.out.println("📤 Passing data to " + fxmlName + " controller");

            if (controller instanceof BookFormController && data instanceof Book) {
                BookFormController bookFormController = (BookFormController) controller;
                Book book = (Book) data;
                bookFormController.setBookData(book);
                System.out.println("✅ Data passed to BookFormController: " + book.getTitle());
            }
            // Add more controller types here as needed in the future
            // else if (controller instanceof SomeOtherController && data instanceof SomeData) {
            //     ((SomeOtherController) controller).setSomeData((SomeData) data);
            // }
            else {
                System.out.println("ℹ️ No specific data handler for " + controller.getClass().getSimpleName() +
                        " with data type: " + data.getClass().getSimpleName());
            }

        } catch (Exception e) {
            System.err.println("❌ Error passing data to controller: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    // Utility method to get current scene name (for debugging)
    public static String getCurrentSceneName() {
        if (primaryStage != null && primaryStage.getScene() != null) {
            String title = primaryStage.getTitle();
            if (title != null && title.contains("-")) {
                return title.split("-")[1].trim();
            }
        }
        return "Unknown";
    }
}