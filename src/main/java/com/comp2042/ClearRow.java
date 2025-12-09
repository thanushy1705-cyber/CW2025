package com.comp2042;

/**
 * Represents the result of clearing rows on the Tetris board.
 * Stores how many lines were removed, the updated board matrix,
 * and any score bonus awarded for the clear.
 */
public final class ClearRow {

    /** Number of lines successfully removed. */
    private final int linesRemoved;

    /** New board matrix after row removal and collapsing. */
    private final int[][] newMatrix;

    /** Score bonus granted for clearing rows (e.g., single, double, Tetris). */
    private final int scoreBonus;

    /**
     * Creates a ClearRow result object containing information
     * about removed lines, the updated board state, and score rewards.
     *
     * @param linesRemoved number of rows cleared in the action
     * @param newMatrix the updated board matrix after rows are removed
     * @param scoreBonus the extra score earned from clearing rows
     */
    public ClearRow(int linesRemoved, int[][] newMatrix, int scoreBonus) {
        this.linesRemoved = linesRemoved;
        this.newMatrix = newMatrix;
        this.scoreBonus = scoreBonus;
    }

    /**
     * Returns how many lines were removed during the clear operation.
     *
     * @return the number of cleared rows
     */
    public int getLinesRemoved() {
        return linesRemoved;
    }

    /**
     * Returns a defensive copy of the updated board matrix.
     * Prevents external modification of the internal matrix.
     *
     * @return a deep copy of the new board matrix
     */
    public int[][] getNewMatrix() {
        return MatrixOperations.copy(newMatrix);
    }

    /**
     * Returns the score bonus earned for clearing the rows.
     *
     * @return bonus points awarded for this clear event
     */
    public int getScoreBonus() {
        return scoreBonus;
    }
}
