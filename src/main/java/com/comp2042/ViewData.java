package com.comp2042;

/**
 * Holds the visual representation of a Tetris brick and its position on the board.
 * Also stores the next brick's shape for preview purposes.
 * Immutable: all data is returned as copies to prevent external modification.
 */
public final class ViewData {

    private final int[][] brickData;
    private final int xPosition;
    private final int yPosition;
    private final int[][] nextBrickData;

    /**
     * Constructs a ViewData object to represent the current state of a brick.
     *
     * @param brickData     the shape of the current brick
     * @param xPosition     the X-coordinate of the brick on the board
     * @param yPosition     the Y-coordinate of the brick on the board
     * @param nextBrickData the shape of the next brick for preview
     */
    public ViewData(int[][] brickData, int xPosition, int yPosition, int[][] nextBrickData) {
        this.brickData = brickData;
        this.xPosition = xPosition;
        this.yPosition = yPosition;
        this.nextBrickData = nextBrickData;
    }

    /**
     * Returns a deep copy of the current brick's shape matrix.
     *
     * @return a copy of the brickData matrix
     */
    public int[][] getBrickData() {
        return MatrixOperations.copy(brickData);
    }

    /**
     * Returns the X-coordinate of the brick on the board.
     *
     * @return the X position
     */
    public int getxPosition() {
        return xPosition;
    }

    /**
     * Returns the Y-coordinate of the brick on the board.
     *
     * @return the Y position
     */
    public int getyPosition() {
        return yPosition;
    }

    /**
     * Returns a deep copy of the next brick's shape matrix for preview.
     *
     * @return a copy of the next brick's shape
     */
    public int[][] getNextBrickData() {
        return MatrixOperations.copy(nextBrickData);
    }
}
