package com.comp2042;

/**
 * Holds information about the next rotation shape of a Tetris brick.
 * Stores the shape matrix and its rotation index.
 */
public final class NextShapeInfo {

    private final int[][] shape;
    private final int position;

    /**
     * Creates a NextShapeInfo object containing the brick's next shape
     * and its corresponding rotation index.
     *
     * @param shape    the 2D array representing the next brick shape
     * @param position the index of this rotation in the brick's rotation sequence
     */
    public NextShapeInfo(final int[][] shape, final int position) {
        this.shape = shape;
        this.position = position;
    }

    /**
     * Returns a deep copy of the next shape matrix.
     * Defensive copy prevents external modification of internal data.
     *
     * @return a copy of the next rotation shape matrix
     */
    public int[][] getShape() {
        return MatrixOperations.copy(shape);
    }

    /**
     * Returns the rotation index of the next shape.
     *
     * @return the rotation position
     */
    public int getPosition() {
        return position;
    }
}
