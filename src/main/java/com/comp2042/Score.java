package com.comp2042;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

/**
 * Tracks the current score and high score for the Tetris game.
 */
public final class Score {

    /**
     * Supports score incrementing, reset, and detecting when the high score has been broken.
     */
    public Score() {
    }

    private final IntegerProperty score = new SimpleIntegerProperty(0);
    private int highScore = 0; // Track high score
    private boolean highScoreBroken = false; // Track if we already played the sound this game

    /**
     * Returns the IntegerProperty for the current score.
     * Useful for binding UI elements to automatically update.
     *
     * @return the current score property
     */
    public IntegerProperty scoreProperty() {
        return score;
    }

    /**
     * Adds points to the current score and checks if the high score was broken.
     * If the high score is broken, sets the highScoreBroken flag and prints a message.
     *
     * @param i the number of points to add
     */
    public void add(int i){
        int oldScore = score.getValue();
        score.setValue(oldScore + i);

        // Check if high score was just broken
        if (!highScoreBroken && oldScore < highScore && score.getValue() >= highScore) {
            highScoreBroken = true;
            // Notify that high score was broken
            System.out.println("[Score] HIGH SCORE BROKEN! New: " + score.getValue());
        }
    }

    /**
     * Resets the current score to zero for a new game.
     * Updates the high score if the current score exceeded it,
     * and resets the highScoreBroken flag.
     */
    public void reset() {
        // Save high score before reset
        if (score.getValue() > highScore) {
            highScore = score.getValue();
        }
        score.setValue(0);
        highScoreBroken = false; // Reset flag for new game
    }

    /**
     * Returns the highest score achieved across all games.
     *
     * @return the high score
     */
    public int getHighScore() {
        return highScore;
    }

    /**
     * Returns whether the high score has been broken in the current game session.
     *
     * @return true if high score was broken, false otherwise
     */
    public boolean isHighScoreBroken() {
        return highScoreBroken;
    }
}