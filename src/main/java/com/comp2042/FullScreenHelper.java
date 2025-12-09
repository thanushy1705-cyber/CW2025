package com.comp2042;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * Utility class for managing fullscreen mode across level transitions.
 */
public class FullScreenHelper {

    /**
     * Ensures consistent fullscreen behavior when loading new scenes.
     */
    public FullScreenHelper() {
    }

    /**
     * Applies fullscreen mode to the given stage.
     * Hides the fullscreen exit hint for cleaner presentation.
     *
     * @param stage The JavaFX stage to make fullscreen
     */
    public static void applyFullScreen(Stage stage) {
        if (!stage.isFullScreen()) {
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("");
        }
    }

    /**
     * Loads a new FXML scene and maintains fullscreen mode.
     * Returns the FXMLLoader so the caller can access the controller.
     *
     * @param currentStage The stage to load the scene into
     * @param fxmlPath Path to the FXML file (e.g., "/Level2Layout.fxml")
     * @return The FXMLLoader used to load the scene (for accessing controller)
     */
    public static FXMLLoader loadSceneFullScreen(Stage currentStage, String fxmlPath) {
        try {
            // Load the FXML
            FXMLLoader loader = new FXMLLoader(FullScreenHelper.class.getResource(fxmlPath));
            Parent root = loader.load();

            Scene currentScene = currentStage.getScene();

            if (currentScene == null) {
                // First time - create new scene
                Scene newScene = new Scene(root, 800, 900);
                currentStage.setScene(newScene);

                // Force fullscreen on next frame
                Platform.runLater(() -> {
                    currentStage.setFullScreen(true);
                    currentStage.setFullScreenExitHint("");
                });
            } else {
                // Scene exists - just replace root
                currentScene.setRoot(root);

                // Re-apply fullscreen if needed
                if (!currentStage.isFullScreen()) {
                    Platform.runLater(() -> {
                        currentStage.setFullScreen(true);
                        currentStage.setFullScreenExitHint("");
                    });
                }
            }

            return loader; // Return loader so caller can get controller

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to load: " + fxmlPath);
            return null;
        }
    }
}