package com.comp2042;

/**
 * Represents the origin of an event in the Tetris game.
 * Used to distinguish whether an action was triggered
 * by the user (e.g., key press) or by the game loop thread.
 */
public enum EventSource {
    /** Event triggered by direct player input. */
    USER,
    /** Event triggered programmatically, typically by the game loop or gravity thread. */
    THREAD
}
