package com.comp2042.logic.bricks;

import com.comp2042.MatrixOperations;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the "J" Tetromino in Tetris.
 * This class implements the {@link Brick} interface and provides four rotation states:
 * <ul>
 *     <li>Rotation 0: horizontal J shape</li>
 *     <li>Rotation 1: vertical J pointing down-left</li>
 *     <li>Rotation 2: horizontal inverted J</li>
 *     <li>Rotation 3: vertical J pointing up-left</li>
 * </ul>
 * The shape matrices are stored internally and returned as deep copies to ensure immutability.
 */
public final class JBrick implements Brick {

    private final List<int[][]> brickMatrix = new ArrayList<>();

    /**
     * Constructs a new J-shaped Tetromino with its rotation states.
     * <p>
     * The constructor initializes four rotation matrices for the J Tetromino.
     */
    public JBrick() {
        brickMatrix.add(new int[][]{
                {0, 0, 0, 0},
                {2, 2, 2, 0},
                {0, 0, 2, 0},
                {0, 0, 0, 0}
        });
        brickMatrix.add(new int[][]{
                {0, 0, 0, 0},
                {0, 2, 2, 0},
                {0, 2, 0, 0},
                {0, 2, 0, 0}
        });
        brickMatrix.add(new int[][]{
                {0, 0, 0, 0},
                {0, 2, 0, 0},
                {0, 2, 2, 2},
                {0, 0, 0, 0}
        });
        brickMatrix.add(new int[][]{
                {0, 0, 2, 0},
                {0, 0, 2, 0},
                {0, 2, 2, 0},
                {0, 0, 0, 0}
        });
    }

    /**
     * Returns a deep copy of the shape matrices for this J Tetromino.
     * <p>
     * Using deep copy ensures that the internal representation cannot be modified externally.
     *
     * @return a list of 2D int arrays representing each rotation of the J Tetromino
     */
    @Override
    public List<int[][]> getShapeMatrix() {
        return MatrixOperations.deepCopyList(brickMatrix);
    }
}
