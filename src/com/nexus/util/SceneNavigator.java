package com.nexus.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public final class SceneNavigator {
    
    // Private constructor to prevent instantiation of utility class
    private SceneNavigator() {
    }

    /**
     * Navigates between system views cleanly by loading resource paths from the classpath.
     * * @param stage The active primary JavaFX window stage context
     * @param fxmlPath The path to the FXML file starting with a forward slash (e.g., "/fxml/dashboard.fxml")
     * @param title The text title to display on the window border
     * @param width Window width bounds
     * @param height Window height bounds
     * @throws IOException If the resource cannot be located or loaded
     */
    public static void show(Stage stage, String fxmlPath, String title, int width, int height) throws IOException {
        // Find the resource inside the project binary/classpath bundle
        URL fxmlUrl = SceneNavigator.class.getResource(fxmlPath);
        
        if (fxmlUrl == null) {
            throw new java.io.FileNotFoundException("Resource Error: Could not locate FXML view asset at path: " + fxmlPath);
        }

        // Initialize the JavaFX loader using the safe resource URL context
        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();
        
        Scene scene = stage.getScene();
        if (scene == null) {
            scene = new Scene(root, width, height);
            stage.setScene(scene);
        } else {
            stage.getScene().setRoot(root);
        }

        // Apply global style rules safely using the resource resolver
        String css = findCss();
        if (css != null) {
            scene.getStylesheets().setAll(css);
        }
        
        stage.setTitle(title);
        stage.show();
    }

    /**
     * Resolves the app.css file location dynamically without hardcoding system disk paths.
     * @return External form URL string of the stylesheet, or null if missing.
     */
    private static String findCss() {
        URL cssUrl = SceneNavigator.class.getResource("/css/app.css");
        if (cssUrl != null) {
            return cssUrl.toExternalForm();
        }
        return null;
    }
}