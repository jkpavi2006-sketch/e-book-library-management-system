package com.ebook.util;

import javafx.scene.Scene;

public class ThemeManager {
    private static boolean darkMode = true; // Default to dark mode
    private static final String DARK_THEME = "/com/ebook/view/dark-theme.css";

    public static void toggleTheme(Scene scene) {
        darkMode = !darkMode;
        applyTheme(scene);
    }

    public static void setDarkMode(boolean enable, Scene scene) {
        darkMode = enable;
        applyTheme(scene);
    }

    public static void applyTheme(Scene scene) {
        // Clear existing stylesheets
        scene.getStylesheets().clear();

        if (darkMode) {
            scene.getStylesheets().add(ThemeManager.class.getResource(DARK_THEME).toExternalForm());
            System.out.println("🌙 Dark theme applied");
        } else {
            System.out.println("☀️ Light theme applied");
        }
    }

    public static boolean isDarkMode() {
        return darkMode;
    }
}