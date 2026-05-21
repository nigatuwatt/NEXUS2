package com.nexus;

import com.nexus.util.SceneNavigator;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        NexusContext.init(NexusContext.defaultProjectRoot());
        // Clean classpath route pointing to the root resources folder
        SceneNavigator.show(stage, "/fxml/login.fxml",
                "Addis Ababa Nexus — Sign In", 480, 360);
    }

    // --- THE MAIN METHOD IS DEFINED HERE ---
    public static void main(String[] args) {
        // This launches the JavaFX lifecycle and triggers the start() method above
        launch(args);
    }
}