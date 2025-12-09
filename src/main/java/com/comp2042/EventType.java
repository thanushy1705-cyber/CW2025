package com.comp2042;

/**
 * Defines the different types of actions or events
 * that can be triggered in the Tetris game.
 * These represent user inputs or automated movements
 * that affect the active brick.
 */
public enum EventType {
    /** Move the active brick downward by one row. */
    DOWN,
    /** Move the active brick one column to the left. */
    LEFT,
    /** Move the active brick one column to the right. */
    RIGHT,
    /** Rotate the active brick counter-clockwise. */
    ROTATE
}
