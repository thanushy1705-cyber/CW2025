package com.comp2042.logic.bricks;

import com.comp2042.MatrixOperations;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the "L" Tetromino in Tetris.
 * <p>
 * This class implements the {@link Brick} interface and provides four rotation states:
 * <ul>
 *     <li>Rotation 0: horizontal L shape</li>
 *     <li>Rotation 1: vertical L pointing down-right</li>
 *     <li>Rotation 2: horizontal inverted L</li>
 *     <li>Rotation 3: vertical L pointing up-right</li>
 * </ul>
 * The shape matrices are stored internally and returned as deep copies to ensure immutability.
 */
public final class LBrick implements Brick {

    private final List<int[][]> brickMatrix = new ArrayList<>();

    /**
     * Constructs a new L-shaped Tetromino with its rotation states.
     * <p>
     * The constructor initializes four rotation matrices for the L Tetromino.
     */
    public LBrick() {
        brickMatrix.add(new int[][]{
                {0, 0, 0, 0},
                {0, 3, 3, 3},
                {0, 3, 0, 0},
                {0, 0, 0, 0}
        });
        brickMatrix.add(new int[][]{
                {0, 0, 0, 0},
                {0, 3, 3, 0},
                {0, 0, 3, 0},
                {0, 0, 3, 0}
        });
        brickMatrix.add(new int[][]{
                {0, 0, 0, 0},
                {0, 0, 3, 0},
                {3, 3, 3, 0},
                {0, 0, 0, 0}
        });
        brickMatrix.add(new int[][]{
                {0, 3, 0, 0},
                {0, 3, 0, 0},
                {0, 3, 3, 0},
                {0, 0, 0, 0}
        });
    }

    /**
     * Returns a deep copy of the shape matrices for this L Tetromino.
     * <p>
     * Using deep copy ensures that the internal representation cannot be modified externally.
     *
     * @return a list of 2D int arrays representing each rotation of the L Tetromino
     */
    @Override
    public List<int[][]> getShapeMatrix() {
        return MatrixOperations.deepCopyList(brickMatrix);
    }
}
