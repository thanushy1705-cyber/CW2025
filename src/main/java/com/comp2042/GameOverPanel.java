package com.comp2042;

import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

/**
 * UI panel displayed when the player loses the game.
 * Shows a centered "GAME OVER" label styled using CSS.
 */
public class GameOverPanel extends BorderPane {

    /**
     * Constructs the Game Over panel by creating and styling
     * the "GAME OVER" label and placing it at the center
     * of the BorderPane layout.
     */
    public GameOverPanel() {
        final Label gameOverLabel = new Label("GAME OVER");
        gameOverLabel.getStyleClass().add("gameOverStyle");
        setCenter(gameOverLabel);
    }

}
