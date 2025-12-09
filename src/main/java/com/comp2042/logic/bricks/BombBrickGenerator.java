package com.comp2042.logic.bricks;

/**
 * Generates BombBricks for Level 4 (Bomb Mode).
 * Wraps the standard RandomBrickGenerator to create bricks with bombs.
 */
public class BombBrickGenerator implements BrickGenerator {

    /** Standard brick generator for creating base bricks */
    private final RandomBrickGenerator baseGenerator;

    /**
     * Creates a new BombBrickGenerator.
     * Initializes the underlying random brick generator.
     */
    public BombBrickGenerator() {
        this.baseGenerator = new RandomBrickGenerator();
    }

    /**
     * Generates a new random brick with bomb functionality.
     * Creates a standard brick and wraps it with BombBrick.
     *
     * @return A new BombBrick with randomly placed bomb block
     */
    @Override
    public Brick getBrick() {
        // Get a random brick from the base generator
        Brick baseBrick = baseGenerator.getBrick();

        // Wrap it with bomb functionality
        return new BombBrick(baseBrick);
    }

    /**
     * Generates the next brick (same as getBrick for this generator).
     *
     * @return A new BombBrick with randomly placed bomb block
     */
    @Override
    public Brick getNextBrick() {
        // Same as getBrick for this generator
        return getBrick();
    }
}