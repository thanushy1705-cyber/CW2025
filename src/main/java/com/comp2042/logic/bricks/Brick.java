package com.comp2042.logic.bricks;

/**
 * Represents a Tetris brick (tetromino) with one or more rotation states.
 * Implementations should provide the shape matrices for all rotations.
 */
import java.util.List;

/**
 * Returns a list of 2D integer arrays representing the shape of the brick
 * in all its rotation states.
 *
 * Each element in the list corresponds to a rotation:
 * - get(0) → initial/default rotation
 * - get(1), get(2), etc. → subsequent rotations
 *
 * The integers in the matrix represent:
 * 0 → empty cell
 * 1-7 → occupied cell with color/type code
 * List of 2D int arrays representing the brick’s shapes
 */
public interface Brick {

    /**
     * Returns a list of rotation states for this shape.
     * Each element in the list is a 2D matrix representing
     * the brick layout for a specific rotation.
     *
     * a list of 2D integer matrices representing all rotation states
     */
    List<int[][]> getShapeMatrix();
}
