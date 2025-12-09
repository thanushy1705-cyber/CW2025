package com.comp2042;

import com.comp2042.logic.bricks.Brick;

/**
 * Handles rotation logic for a Brick.
 */
public class BrickRotator {

    /**
     * Tracks the current rotation index and provides access
     * to current and upcoming shape matrices.
     */
    public BrickRotator() {
    }

    /** The brick whose rotation states are being managed. */
    private Brick brick;

    /** Index of the brick's current rotation shape. */
    private int currentShape = 0;

    /**
     * Calculates and returns the next rotation state of the brick
     * without modifying the current one.
     * Wraps around when reaching the final rotation index.
     *
     * @return NextShapeInfo containing the upcoming rotation matrix
     *         and its corresponding index.
     */
    public NextShapeInfo getNextShape() {
        int nextShape = currentShape;
        nextShape = (++nextShape) % brick.getShapeMatrix().size();
        return new NextShapeInfo(brick.getShapeMatrix().get(nextShape), nextShape);
    }

    /**
     * Retrieves the rotation matrix of the brick
     * corresponding to its current rotation index.
     *
     * @return a 2D int array representing the current rotation matrix.
     */
    public int[][] getCurrentShape() {
        return brick.getShapeMatrix().get(currentShape);
    }

    /**
     * Sets the active rotation index for the brick.
     * Does not perform bounds checking — assumes valid index.
     *
     * @param currentShape the desired rotation index.
     */
    public void setCurrentShape(int currentShape) {
        this.currentShape = currentShape;
    }

    /**
     * Assigns a Brick to this rotator and resets rotation to default (0).
     *
     * @param brick the brick whose rotation states will be controlled.
     */
    public void setBrick(Brick brick) {
        this.brick = brick;
        currentShape = 0;
    }
}
