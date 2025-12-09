package com.comp2042;

import java.util.List;
/**
 * Represents the core functionality of a Tetris game board.
 * Handles brick movement, rotation, collision, scoring,
 * row clearing, and providing data for rendering.
 */
public interface Board {

    /**
     * Attempts to move the active brick one step downward.
     * @return true if the brick successfully moved; false if blocked or locked.
     */
    boolean moveBrickDown();

    /**
     * Attempts to move the active brick one step to the left.
     * @return true if the brick moved left; false if movement is not possible.
     */
    boolean moveBrickLeft();

    /**
     * Attempts to move the active brick one step to the right.
     * @return true if the brick moved right; false if blocked.
     */
    boolean moveBrickRight();

    /**
     * Attempts to rotate the active brick counterclockwise.
     * Performs collision checks and wall kick logic if supported.
     * @return true if rotation was successful; false otherwise.
     */
    boolean rotateLeftBrick();

    /**
     * Creates and spawns a new falling brick at the top of the board.
     * Usually called after the previous brick locks into the background.
     * @return true if the new brick was successfully created;
     *         false if spawning fails (e.g., game over condition).
     */
    boolean createNewBrick();

    /**
     * Returns the board matrix containing both the background blocks
     * and the active brick merged into a unified 2D grid.
     * @return a 2D int array representing all cells on the board.
     */
    int[][] getBoardMatrix();

    /**
     * Returns the current view data of the falling brick,
     * including its type, rotation state, and coordinates.
     * Used by the UI renderer.
     * @return a ViewData object containing brick rendering information.
     */
    ViewData getViewData();

    /**
     * Merges the current falling brick into the background grid,
     * permanently locking it in place.
     * Usually followed by row-clearing logic.
     */
    void mergeBrickToBackground();

    /**
     * Checks the board for full rows and clears them.
     * @return a ClearRow object containing info about
     *         how many rows were cleared and scoring updates.
     */
    ClearRow clearRows();

    /**
     * Returns the Score object used for tracking points,
     * line clears, or other score-related stats.
     * @return a Score object.
     */
    Score getScore();

    /**
     * Resets the board to initial empty state.
     * Clears background grid, score, active brick, and next pieces.
     */
    void newGame();

    /**
     * Provides a list of upcoming brick view data for preview.
     * Used for the “Next pieces” display on the UI.
     * @return list of ViewData objects representing future bricks.
     */
    List<ViewData> getUpcomingViewDataList();

    /**
     * Computes the Y-position where the current brick would land
     * if dropped instantly (ghost piece).
     * Does not modify the actual board state.
     * @return the calculated ghost Y-coordinate.
     */
    int computeGhostY();
}