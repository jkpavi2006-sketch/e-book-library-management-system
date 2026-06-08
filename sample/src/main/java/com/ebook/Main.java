package com.ebook;

import com.ebook.util.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Set the primary stage in SceneManager FIRST
            SceneManager.setPrimaryStage(primaryStage);

            // NEW: Set dark mode as default
            SceneManager.setDarkMode(true);

            // Set stage properties
            primaryStage.setTitle("E-Book Library System");
            primaryStage.setWidth(1000);
            primaryStage.setHeight(700);
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(600);

            // Start with login screen
            SceneManager.switchToScene("login");

        } catch (Exception e) {
            System.err.println("❌ Error starting application: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        System.out.println("🚀 Starting E-Book Library Application...");
        launch(args);
    }
}