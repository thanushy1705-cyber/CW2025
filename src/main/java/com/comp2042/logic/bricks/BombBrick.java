package com.comp2042.logic.bricks;

import com.comp2042.MatrixOperations;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * BombBrick wraps a standard Tetris brick and adds bomb functionality.
 * Each rotation of the brick has one random block replaced with a bomb (color 8).
 * When a line containing a bomb is cleared, it triggers a 3x3 explosion.
 */
public class BombBrick implements Brick {

    /** The underlying standard brick (I, J, L, O, S, T, or Z) */
    private final Brick baseBrick;

    /** List of shape matrices with bombs added to each rotation */
    private final List<int[][]> brickMatrix = new ArrayList<>();

    /** Color code for bomb blocks (rendered as red) */
    private static final int BOMB_COLOR = 8;

    /** Random number generator for bomb placement */
    private static final Random random = new Random();

    /**
     * Creates a bomb brick by wrapping a standard brick.
     * For each rotation of the base brick, randomly replaces one block with a bomb.
     *
     * @param baseBrick The standard brick to wrap with bomb functionality
     */
    public BombBrick(Brick baseBrick) {
        this.baseBrick = baseBrick;

        // Get the original shapes
        List<int[][]> originalShapes = baseBrick.getShapeMatrix();

        // For each rotation, add a bomb to one random block
        for (int[][] shape : originalShapes) {
            int[][] bombShape = deepCopy2D(shape);
            addBombToShape(bombShape);
            brickMatrix.add(bombShape);
        }
    }

    /**
     * Creates a deep copy of a 2D integer array.
     * Necessary to avoid modifying the original brick's shape data.
     *
     * @param original The 2D array to copy
     * @return A new 2D array with the same values
     */
    private int[][] deepCopy2D(int[][] original) {
        if (original == null) return null;
        int[][] copy = new int[original.length][];
        for (int i = 0; i < original.length; i++) {
            copy[i] = original[i].clone();
        }
        return copy;
    }

    /**
     * Randomly replaces one non-zero block in the shape with a bomb.
     * Finds all occupied cells, then picks one at random to be the bomb block.
     *
     * @param shape The shape matrix to modify (modified in place)
     */
    private void addBombToShape(int[][] shape) {
        // Find all non-zero blocks
        List<int[]> blocks = new ArrayList<>();
        for (int i = 0; i < shape.length; i++) {
            for (int j = 0; j < shape[i].length; j++) {
                if (shape[i][j] != 0) {
                    blocks.add(new int[]{i, j});
                }
            }
        }

        // If there are blocks, randomly pick one to be a bomb
        if (!blocks.isEmpty()) {
            int[] bombPos = blocks.get(random.nextInt(blocks.size()));
            shape[bombPos[0]][bombPos[1]] = BOMB_COLOR;
        }
    }

    /**
     * Returns a deep copy of all rotation matrices for this bomb brick.
     *
     * @return List of 2D arrays representing each rotation state
     */
    @Override
    public List<int[][]> getShapeMatrix() {
        return MatrixOperations.deepCopyList(brickMatrix);
    }

    /**
     * Gets the original base brick that this bomb brick wraps.
     *
     * @return The underlying standard brick
     */
    public Brick getBaseBrick() {
        return baseBrick;
    }
}