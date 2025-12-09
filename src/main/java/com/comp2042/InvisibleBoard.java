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
 * Board implementation for Level 3 (Invisible Mode).
 * Locked bricks become 20% opacity, forcing players to rely on memory.
 * Unlocks Level 4 at 9,000+ points.
 */
public class InvisibleBoard implements Board {

    private final int width;
    private final int height;
    private final BrickGenerator brickGenerator;
    private final BrickRotator brickRotator;
    private int[][] currentGameMatrix;
    private Point currentOffset;
    private final Score score;
    private final Queue<Brick> upcomingBricks = new LinkedList<>();
    private static final int PREVIEW_COUNT = 3;
    protected int level = 0;
    protected int totalLinesCleared = 0;
    private Brick currentBrick = null;
    private boolean level4Unlocked = false;

    /**
     * Creates a new InvisibleBoard.
     *
     * @param width Board width in columns
     * @param height Board height in rows
     */
    public InvisibleBoard(int width, int height) {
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
     * Moves the active brick down by one row.
     *
     * @return true if move was successful, false if blocked
     */
    @Override
    public boolean moveBrickDown() {
        return moveBrick(0, 1);
    }

    /**
     * Moves the active brick left by one column.
     *
     * @return true if move was successful, false if blocked
     */
    @Override
    public boolean moveBrickLeft() {
        return moveBrick(-1, 0);
    }

    /**
     * Moves the active brick right by one column.
     *
     * @return true if move was successful, false if blocked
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
     * Rotates the active brick counterclockwise.
     *
     * @return true if rotation was successful, false if blocked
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
     * Sets the current active brick.
     *
     * @param brick The brick to make active
     */
    public void setCurrentBrick(Brick brick) {
        this.currentBrick = brick;
        brickRotator.setBrick(brick);
        try { brickRotator.setCurrentShape(0); } catch (Exception ignored) {}
    }

    /**
     * Gets the brick rotator.
     *
     * @return The BrickRotator instance
     */
    public BrickRotator getBrickRotator() {
        return brickRotator;
    }

    /**
     * Resets the brick spawn position to center top.
     */
    public void resetCurrentOffset() {
        this.currentOffset = new Point(3, 1);
    }

    /**
     * Creates and spawns a new brick at the top.
     *
     * @return true if spawn was blocked (game over), false if successful
     */
    @Override
    public boolean createNewBrick() {
        Brick next = upcomingBricks.poll();
        if (next == null) {
            next = brickGenerator.getBrick();
        }

        if (next == null) {
            System.err.println("[InvisibleBoard] createNewBrick: BrickGenerator returned null.");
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
                System.err.println("[InvisibleBoard] createNewBrick: using fallback shape from Brick.");
            } catch (Exception e) {
                System.err.println("[InvisibleBoard] createNewBrick: no shape available for spawned brick. Game over.");
                return true;
            }
        }

        System.out.println("[InvisibleBoard] Spawning brick: " + currentBrick.getClass().getSimpleName()
                + " at offset (" + currentOffset.x + "," + currentOffset.y + "), shape non-null: " + (shape != null));

        boolean spawnConflict = MatrixOperations.intersect(currentGameMatrix, shape,
                (int) currentOffset.getX(), (int) currentOffset.getY());

        return spawnConflict;
    }

    /**
     * Checks if Level 4 has been unlocked.
     *
     * @return true if player has scored 9,000+ points
     */
    public boolean isLevel4Unlocked() {
        return level4Unlocked;
    }

    /**
     * Checks if score reached 9,000 to unlock Level 4.
     */
    public void checkLevelUp() {
        int currentScore = score.scoreProperty().get();
        if (currentScore >= 9000 && !level4Unlocked) {
            level4Unlocked = true;
            System.out.println("[InvisibleBoard] LEVEL 4 UNLOCKED!");
        }
    }

    /**
     * Gets the current board state matrix.
     *
     * @return 2D array representing the board
     */
    @Override
    public int[][] getBoardMatrix() {
        return currentGameMatrix;
    }

    /**
     * Gets the current view data for rendering.
     *
     * @return ViewData containing brick shape and position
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
     * Gets view data for all upcoming bricks.
     *
     * @return List of ViewData for preview bricks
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
     * Merges the active brick into the background.
     */
    @Override
    public void mergeBrickToBackground() {
        currentGameMatrix = MatrixOperations.merge(currentGameMatrix, brickRotator.getCurrentShape(),
                (int) currentOffset.getX(), (int) currentOffset.getY());
    }

    /**
     * Clears complete rows and awards points.
     *
     * @return ClearRow data containing new matrix and lines cleared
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
     * Gets the player's score object.
     *
     * @return The Score instance
     */
    @Override
    public Score getScore() {
        return score;
    }

    /**
     * Resets the board for a new game.
     */
    @Override
    public void newGame() {
        currentGameMatrix = new int[width][height];
        score.reset();
        currentBrick = null;
        level4Unlocked = false;
        totalLinesCleared = 0;
        level = 0;
        upcomingBricks.clear();
        for (int i = 0; i < PREVIEW_COUNT; i++) {
            upcomingBricks.add(brickGenerator.getBrick());
        }
        createNewBrick();
    }

    /**
     * Computes the Y position for ghost brick display.
     *
     * @return Row index where brick would land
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
     * Calculates score bonus based on lines cleared.
     *
     * @param linesCleared Number of lines cleared (1-4)
     * @return Base score bonus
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
     * Updates the level based on total lines cleared.
     *
     * @param linesCleared Number of lines just cleared
     */
    public void updateLevel(int linesCleared) {
        totalLinesCleared += linesCleared;
        level = totalLinesCleared / 10;
    }

    /**
     * Gets the current level.
     *
     * @return Current level
     */
    public int getLevel() {
        return level;
    }

    /**
     * Gets total lines cleared.
     *
     * @return Total lines cleared
     */
    public int getTotalLinesCleared() {
        return totalLinesCleared;
    }

    /**
     * Performs a hard drop.
     *
     * @return Hard drop bonus score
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
}