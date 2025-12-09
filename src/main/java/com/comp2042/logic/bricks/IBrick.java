package com.comp2042.logic.bricks;

import com.comp2042.MatrixOperations;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the "I" Tetromino (straight line) in Tetris.
 * <p>
 * This class implements the {@link Brick} interface and provides two rotation states:
 * <ul>
 *     <li>Horizontal (default)</li>
 *     <li>Vertical</li>
 * </ul>
 * The shape matrices are stored internally and returned as deep copies to ensure immutability.
 */
public final class IBrick implements Brick {

    private final List<int[][]> brickMatrix = new ArrayList<>();

    /**
     * Constructs a new I-shaped Tetromino with its rotation states.
     * <p>
     * Rotation 0: horizontal line.
     * Rotation 1: vertical line.
     */
    public IBrick() {
        brickMatrix.add(new int[][]{
                {0, 0, 0, 0},
                {1, 1, 1, 1},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        });
        brickMatrix.add(new int[][]{
                {0, 1, 0, 0},
                {0, 1, 0, 0},
                {0, 1, 0, 0},
                {0, 1, 0, 0}
        });
    }

    /**
     * Returns a deep copy of the shape matrices for this I Tetromino.
     * <p>
     * Using deep copy ensures that the internal representation cannot be modified externally.
     *
     * @return a list of 2D int arrays representing each rotation of the I Tetromino
     */
    @Override
    public List<int[][]> getShapeMatrix() {
        return MatrixOperations.deepCopyList(brickMatrix);
    }
}
