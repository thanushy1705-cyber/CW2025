package com.comp2042.logic.bricks;

/**
 * Generates and returns a new brick.
 *
 * This is typically used to spawn the next falling brick in the game.
 *
 * a new Brick instance
 */
public interface BrickGenerator {

    /**
     * Returns the currently active brick on the board.
     * This is the brick the player is currently controlling.
     *
     * the active Brick instance
     */
    Brick getBrick();

    /**
     * Returns the next brick that will spawn after the current one.
     * Used for preview functionality in the GUI.
     *
     * the upcoming Brick instance
     */
    Brick getNextBrick();
}
