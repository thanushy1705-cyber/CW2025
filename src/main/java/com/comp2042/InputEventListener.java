package com.comp2042;

/**
 * Listener interface for handling input-related events in the Tetris game.
 * Defines callbacks for movement, rotation, and game initialization actions.
 */
public interface InputEventListener {

    /**
     * Handles the event where the active brick moves downward.
     * May trigger row clearing and return the updated board state.
     *
     * @param event the downward movement event containing source and type data
     * @return DownData containing updated view data and row-clear information
     */
    DownData onDownEvent(MoveEvent event);

    /**
     * Handles the event where the active brick moves left.
     *
     * @param event the left movement event
     * @return ViewData representing updated brick position after the move
     */
    ViewData onLeftEvent(MoveEvent event);

    /**
     * Handles the event where the active brick moves right.
     *
     * @param event the right movement event
     * @return ViewData with updated position after the move
     */
    ViewData onRightEvent(MoveEvent event);

    /**
     * Handles the event where the active brick rotates counterclockwise.
     *
     * @param event the rotation event
     * @return ViewData representing the new rotation state of the brick
     */
    ViewData onRotateEvent(MoveEvent event);

    /**
     * Initializes a new game session.
     * Resets the board, score, and upcoming bricks.
     */
    void createNewGame();
}
