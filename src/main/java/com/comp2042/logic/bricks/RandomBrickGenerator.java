package com.comp2042.logic.bricks;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Generates Tetromino bricks randomly for a Tetris game.
 * <p>
 * Implements the {@link BrickGenerator} interface.
 * Maintains a small queue of upcoming bricks to ensure smooth gameplay.
 * Provides methods to get the next brick and peek at the upcoming brick.
 */
public class RandomBrickGenerator implements BrickGenerator {

    private final List<Brick> brickList;

    private final Deque<Brick> nextBricks = new ArrayDeque<>();

    /**
     * Constructs a new random brick generator.
     * <p>
     * Initializes the full set of 7 Tetromino types (I, J, L, O, S, T, Z)
     * and fills the initial queue with two randomly selected bricks.
     */
    public RandomBrickGenerator() {
        brickList = new ArrayList<>();
        brickList.add(new IBrick());
        brickList.add(new JBrick());
        brickList.add(new LBrick());
        brickList.add(new OBrick());
        brickList.add(new SBrick());
        brickList.add(new TBrick());
        brickList.add(new ZBrick());
        nextBricks.add(brickList.get(ThreadLocalRandom.current().nextInt(brickList.size())));
        nextBricks.add(brickList.get(ThreadLocalRandom.current().nextInt(brickList.size())));
    }

    /**
     * Returns the next brick from the queue and generates a new one if needed.
     *
     * @return the next {@link Brick} to be used in the game
     */
    @Override
    public Brick getBrick() {
        if (nextBricks.size() <= 1) {
            nextBricks.add(brickList.get(ThreadLocalRandom.current().nextInt(brickList.size())));
        }
        return nextBricks.poll();
    }

    /**
     * Peeks at the upcoming brick without removing it from the queue.
     *
     * @return the next {@link Brick} in the queue
     */
    @Override
    public Brick getNextBrick() {
        return nextBricks.peek();
    }
}
