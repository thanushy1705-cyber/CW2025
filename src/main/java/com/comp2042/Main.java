package com.comp2042;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main entry point for the Tetris game application.
 */
public class Main extends Application {

    /**
     * Launches the home page where players can start the game, view rules, and adjust settings.
     */
    public Main() {
    }

    /**
     * Starts the JavaFX application.
     * Loads the home page and displays it in fullscreen mode.
     *
     * @param primaryStage The primary stage for this application
     * @throws Exception If FXML loading fails
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        // Load HOME PAGE instead of game directly
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/HomePage.fxml"));
        Parent root = fxmlLoader.load();

        // Set up the stage
        primaryStage.setTitle("Tetris - Main Menu");
        Scene scene = new Scene(root, 800, 900);
        primaryStage.setScene(scene);

        // Enable fullscreen mode
        primaryStage.setFullScreen(true);
        primaryStage.setFullScreenExitHint("");

        primaryStage.show();
    }

    /**
     * Main method to launch the JavaFX application.
     *
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        launch(args);
    }
}