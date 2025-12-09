package com.comp2042;

/**
 * Holds the result of a "move down" action in the Tetris game.
 * Encapsulates both the row-clear information (if any)
 * and the updated view data for rendering the falling brick.
 */
public final class DownData {

    /** Details about cleared rows after moving down, or null if none were cleared. */
    private final ClearRow clearRow;

    /** Updated view data for the active brick after the downward movement. */
    private final ViewData viewData;

    /**
     * Creates a DownData object containing information about the result
     * of moving the brick downward.
     *
     * @param clearRow  information about any rows cleared as a result of the move
     * @param viewData  updated brick rendering information after the move
     */
    public DownData(ClearRow clearRow, ViewData viewData) {
        this.clearRow = clearRow;
        this.viewData = viewData;
    }

    /**
     * Returns information about cleared rows resulting from the downward movement.
     * May be null if no rows were cleared.
     *
     * @return a ClearRow object or null
     */
    public ClearRow getClearRow() {
        return clearRow;
    }

    /**
     * Returns the updated view data for rendering the active brick.
     *
     * @return a ViewData object representing the brick's new state
     */
    public ViewData getViewData() {
        return viewData;
    }
}
