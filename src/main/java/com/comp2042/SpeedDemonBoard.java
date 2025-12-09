package com.comp2042;

import com.comp2042.logic.bricks.Brick;
import com.comp2042.logic.bricks.BrickGenerator;
import com.comp2042.logic.bricks.RandomBrickGenerator;
import java.awt.*;
import java.util.LinkedList;
import java.util.Queue;
import java.util.ArrayList;
import java.util.List;

/**
 * Game board implementation for Level 2 (Speed Demon Mode).
 *
 * <p>This board manages brick spawning, movement, rotation, collision detection,
 * line clearing, scoring, preview generation, and speed progression.
 * Speed increases every 10 cleared lines, and Level 3 is unlocked at 7,000+ points.</p>
 *
 * <p>Implements the {@link Board} interface to support full Tetris gameplay logic.</p>
 */
public class SpeedDemonBoard implements Board {

    private final int width;
    private final int height;
    private final BrickGenerator brickGenerator;
    private final BrickRotator brickRotator;
    private int[][] currentGameMatrix;
    private Point currentOffset;
    private final Score score;
    private final Queue<Brick> upcomingBricks = new LinkedList<>();
    private static final int PREVIEW_COUNT = 3;

    /**
     * The current level the player is on.
     * Level influences difficulty settings such as fall speed and unlocks new modes.
     */
    protected int level = 0;

    /**
     * The total number of lines the player has cleared across the current game session.
     * Used for level progression, score calculation, and triggering speed increases.
     */
    protected int totalLinesCleared = 0;
    private Brick currentBrick = null;
    private boolean level3Unlocked = false;

    /**
     * Indicates whether Level 3 has been unlocked based on score.
     *
     * @return true if Level 3 is unlocked, false otherwise
     */
    public boolean isLevel3Unlocked() {
        return level3Unlocked;
    }

    /**
     * Creates a new SpeedDemonBoard with the specified width and height.
     * Initializes the game matrix, score system, brick generator, and preview queue.
     *
     * @param width  the number of rows in the board
     * @param height the number of columns in the board
     */
    public SpeedDemonBoard(int width, int height) {
        this.width = width;
        this.height = height;
        currentGameMatrix = new int[width][height];
        brickGenerator = new RandomBrickGenerator();
        brickRotator = new BrickRotator();
        score = new Score();
        for (int i = 0; i < PREVIEW_COUNT; i++) {
            upcomingBricks.add(brickGenerator.getBrick());
        }
    }

    /**
     * Moves the active brick one cell downward.
     *
     * @return true if movement is successful, false if blocked
     */
    @Override
    public boolean moveBrickDown() {
        return moveBrick(0, 1);
    }

    /**
     * Moves the active brick one cell to the left.
     *
     * @return true if movement is successful, false if blocked
     */
    @Override
    public boolean moveBrickLeft() {
        return moveBrick(-1, 0);
    }

    /**
     * Moves the active brick one cell to the right.
     *
     * @return true if movement is successful, false if blocked
     */
    @Override
    public boolean moveBrickRight() {
        return moveBrick(1, 0);
    }

    private boolean moveBrick(int dx, int dy) {
        Point next = new Point(currentOffset.x + dx, currentOffset.y + dy);
        if (!MatrixOperations.intersect(currentGameMatrix, brickRotator.getCurrentShape(), next.x, next.y)) {
            currentOffset = next;
            return true;
        }
        return false;
    }

    /**
     * Rotates the current brick counterclockwise if rotation is valid.
     *
     * @return true if rotation succeeds, false if the new shape collides
     */
    @Override
    public boolean rotateLeftBrick() {
        int[][] nextShape = brickRotator.getNextShape().getShape();
        if (!MatrixOperations.intersect(currentGameMatrix, nextShape, currentOffset.x, currentOffset.y)) {
            brickRotator.setCurrentShape(brickRotator.getNextShape().getPosition());
            return true;
        }
        return false;
    }

    /**
     * Assigns the given brick as the active falling brick and resets its rotation.
     *
     * @param brick the brick to activate
     */
    public void setCurrentBrick(Brick brick) {
        this.currentBrick = brick;
        brickRotator.setBrick(brick);
        try { brickRotator.setCurrentShape(0); } catch (Exception ignored) {}
    }

    /**
     * Returns the BrickRotator that manages brick shape rotations.
     *
     * @return the BrickRotator instance
     */
    public BrickRotator getBrickRotator() {
        return brickRotator;
    }

    /**
     * Resets the position of the active brick to the standard spawn location.
     */
    public void resetCurrentOffset() {
        this.currentOffset = new Point(3, 1);
    }

    /**
     * Spawns the next brick in the preview queue.
     * Also refills the preview queue and checks for spawn collisions.
     *
     * @return true if a spawn collision occurs (game over), false otherwise
     */
    @Override
    public boolean createNewBrick() {
        Brick next = upcomingBricks.poll();
        if (next == null) {
            next = brickGenerator.getBrick();
        }

        if (next == null) {
            System.err.println("[SpeedDemonBoard] createNewBrick: BrickGenerator returned null.");
            return true;
        }

        currentBrick = next;
        brickRotator.setBrick(currentBrick);

        while (upcomingBricks.size() < PREVIEW_COUNT) {
            upcomingBricks.add(brickGenerator.getBrick());
        }

        currentOffset = new Point(3, 1);

        int[][] shape = brickRotator.getCurrentShape();
        if (shape == null) {
            try {
                shape = currentBrick.getShapeMatrix().get(0);
                System.err.println("[SpeedDemonBoard] createNewBrick: using fallback shape from Brick.");
            } catch (Exception e) {
                System.err.println("[SpeedDemonBoard] createNewBrick: no shape available for spawned brick. Game over.");
                return true;
            }
        }

        System.out.println("[SpeedDemonBoard] Spawning brick: " + currentBrick.getClass().getSimpleName()
                + " at offset (" + currentOffset.x + "," + currentOffset.y + "), shape non-null: " + (shape != null));

        boolean spawnConflict = MatrixOperations.intersect(currentGameMatrix, shape,
                (int) currentOffset.getX(), (int) currentOffset.getY());

        return spawnConflict;
    }

    /**
     * Returns the current board matrix containing all merged bricks.
     *
     * @return a 2D array representing the board state
     */
    @Override
    public int[][] getBoardMatrix() {
        return currentGameMatrix;
    }

    /**
     * Returns the current ViewData containing the active brick, its offset,
     * and the next upcoming brick shape for the preview UI.
     *
     * @return a ViewData object containing the current visual game state
     */
    @Override
    public ViewData getViewData() {
        int[][] nextShape = null;
        Brick nextBrick = upcomingBricks.peek();
        if (nextBrick != null) {
            nextShape = nextBrick.getShapeMatrix().get(0);
        }
        return new ViewData(brickRotator.getCurrentShape(), (int) currentOffset.getX(),
                (int) currentOffset.getY(), nextShape);
    }

    /**
     * Produces a list of ViewData objects representing the next few upcoming bricks.
     * Used to update the GUI preview panel.
     *
     * @return a list of upcoming brick previews (size equals PREVIEW_COUNT)
     */
    public List<ViewData> getUpcomingViewDataList() {
        List<ViewData> list = new ArrayList<>();
        int count = 0;
        for (Brick b : upcomingBricks) {
            if (count++ >= PREVIEW_COUNT) break;
            int[][] shape = b.getShapeMatrix().get(0);
            list.add(new ViewData(shape, 0, 0, shape));
        }
        while (list.size() < PREVIEW_COUNT) {
            int[][] placeholder = new int[][]{{0}};
            list.add(new ViewData(placeholder, 0, 0, placeholder));
        }
        return list;
    }

    /**
     * Merges the active brick into the background matrix at its current position.
     */
    @Override
    public void mergeBrickToBackground() {
        currentGameMatrix = MatrixOperations.merge(currentGameMatrix, brickRotator.getCurrentShape(),
                (int) currentOffset.getX(), (int) currentOffset.getY());
    }

    /**
     * Clears completed rows, updates score, increases level progression,
     * and attaches score bonus information to the ClearRow object.
     *
     * @return a ClearRow object containing the updated matrix and removed row count
     */
    @Override
    public ClearRow clearRows() {
        ClearRow clearRow = MatrixOperations.checkRemoving(currentGameMatrix);
        currentGameMatrix = clearRow.getNewMatrix();

        int linesCleared = clearRow.getLinesRemoved();
        if (linesCleared > 0) {
            int scoreBonus = calculateScoreBonus(linesCleared);
            updateLevel(linesCleared);
            score.add(scoreBonus);

            checkLevelUp();

            try {
                java.lang.reflect.Method m = clearRow.getClass().getMethod("setScoreBonus", int.class);
                m.invoke(clearRow, scoreBonus);
            } catch (NoSuchMethodException nsme) {
            } catch (Exception e) {
            }
        }

        return clearRow;
    }

    /**
     * Returns the score object tracking the player's current score.
     *
     * @return the Score instance
     */
    @Override
    public Score getScore() {
        return score;
    }

    /**
     * Resets the board to its initial state, clears all progress,
     * resets score, regenerates preview bricks, and spawns a new brick.
     */
    @Override
    public void newGame() {
        currentGameMatrix = new int[width][height];
        score.reset();
        currentBrick = null;
        level3Unlocked = false;
        totalLinesCleared = 0;
        level = 0;
        upcomingBricks.clear();
        for (int i = 0; i < PREVIEW_COUNT; i++) {
            upcomingBricks.add(brickGenerator.getBrick());
        }
        createNewBrick();
    }

    /**
     * Computes the Y-position where the active brick will land if dropped instantly.
     *
     * @return the landing Y-coordinate for the ghost brick
     */
    @Override
    public int computeGhostY() {
        if (brickRotator == null || brickRotator.getCurrentShape() == null || currentOffset == null) {
            return 0;
        }

        int[][] shape = brickRotator.getCurrentShape();
        int baseX = (int) currentOffset.getX();
        int testY = (int) currentOffset.getY();

        while (true) {
            int nextY = testY + 1;
            boolean conflict = MatrixOperations.intersect(currentGameMatrix, shape, baseX, nextY);
            if (conflict) {
                break;
            } else {
                testY = nextY;
            }
        }

        return testY;
    }

    /**
     * Calculates the score bonus earned based on the number of lines cleared at once.
     *
     * @param linesCleared number of lines cleared simultaneously
     * @return the score bonus value
     */
    public int calculateScoreBonus(int linesCleared) {
        int baseScore;
        switch (linesCleared) {
            case 1: baseScore = 100; break;
            case 2: baseScore = 300; break;
            case 3: baseScore = 500; break;
            case 4: baseScore = 800; break;
            default: baseScore = 0; break;
        }
        return baseScore;
    }

    /**
     * Updates the level progress based on newly cleared lines.
     *
     * @param linesCleared number of lines cleared in the action
     */
    public void updateLevel(int linesCleared) {
        totalLinesCleared += linesCleared;
        level = totalLinesCleared / 10;
    }

    /**
     * Returns the current speed level, which increases every 10 cleared lines.
     *
     * @return current level value
     */
    public int getLevel() {
        return level;
    }

    /**
     * Returns the total number of lines cleared since the start of the game.
     *
     * @return total cleared line count
     */
    public int getTotalLinesCleared() {
        return totalLinesCleared;
    }

    /**
     * Performs a hard drop, instantly sending the active brick to the bottom,
     * applying score bonuses, clearing rows, and returning the drop bonus.
     *
     * @return the bonus points awarded for the hard drop
     */
    public int hardDrop() {
        int cellsDropped = 0;
        while(moveBrickDown()) {
            cellsDropped++;
        }
        mergeBrickToBackground();
        clearRows();
        int hardDropBonus = cellsDropped * 2;
        score.add(hardDropBonus);
        return hardDropBonus;
    }

    /**
     * Performs a hard drop, instantly sending the active brick to the bottom,
     * applying score bonuses, clearing rows, and returning the drop bonus.
     *
     * the bonus points awarded for the hard drop
     */
    public void checkLevelUp() {
        int currentScore = score.scoreProperty().get();
        if (currentScore >= 7000 && !level3Unlocked) {
            level3Unlocked = true;
            System.out.println("[SpeedDemonBoard] LEVEL 3 UNLOCKED!");
        }
    }
}