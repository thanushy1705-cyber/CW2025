package com.comp2042.logic.bricks;

import com.comp2042.MatrixOperations;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the "O" Tetromino in Tetris (square shape).
 * <p>
 * This class implements the {@link Brick} interface.
 * The O Tetromino is a 2x2 square, so it has only one rotation state.
 * The shape matrix is stored internally and returned as a deep copy to ensure immutability.
 */
public final class OBrick implements Brick {

    private final List<int[][]> brickMatrix = new ArrayList<>();

    /**
     * Constructs a new O-shaped Tetromino.
     * <p>
     * Initializes the 2x2 square matrix for the O Tetromino.
     */
    public OBrick() {
        brickMatrix.add(new int[][]{
                {0, 0, 0, 0},
                {0, 4, 4, 0},
                {0, 4, 4, 0},
                {0, 0, 0, 0}
        });
    }

    /**
     * Returns a deep copy of the shape matrix for this O Tetromino.
     * <p>
     * Using deep copy ensures that the internal representation cannot be modified externally.
     *
     * @return a list containing the 2D int array representing the square O Tetromino
     */
    @Override
    public List<int[][]> getShapeMatrix() {
        return MatrixOperations.deepCopyList(brickMatrix);
    }

}
