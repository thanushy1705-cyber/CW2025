package com.comp2042;

import com.comp2042.logic.bricks.Brick;
import com.comp2042.logic.bricks.BrickGenerator;
import com.comp2042.logic.bricks.RandomBrickGenerator;
import java.awt.*;
import java.util.LinkedList;
import java.util.Queue;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Implements a "Reverse Tetris" board:
 * - The board starts partially filled.
 * - Player's goal: clear all blocks instead of surviving.
 * - Difficulty increases after each cleared board.
 */
public class ReverseBoard implements Board {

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
    private final Random random = new Random();
    // REVERSE TETRIS STATS
    private int boardsCleared = 0;
    private double fillPercentage = 0.50; // Start at 50%
    private int totalBlocksRemaining = 0;
    private long startTime = 0;
    // NEW: number of top rows guaranteed clear for spawning (increase to guarantee space)
    private static final int TOP_CLEAR_ROWS = 15;
    // maximum allowed fill percentage (85%)
    private static final double MAX_FILL_PERCENT = 0.85;

    /**
     * Creates a ReverseBoard with specified dimensions.
     *
     * @param width  number of columns
     * @param height number of rows
     */
    public ReverseBoard(int width, int height) {
        this.width = width;   // 10 columns
        this.height = height; // 20 rows
        currentGameMatrix = new int[height][width]; // [20][10] - rows x cols
        brickGenerator = new RandomBrickGenerator();
        brickRotator = new BrickRotator();
        score = new Score();
        for (int i = 0; i < PREVIEW_COUNT; i++) {
            upcomingBricks.add(brickGenerator.getBrick());
        }

        // Fill the board initially!
        fillBoardRandomly();
        startTime = System.currentTimeMillis();
    }

    /**
     * FILL BOARD WITH RANDOM BLOCKS (fillPercentage filled to start)
     * BUT LEAVE TOP_TOP_CLEAR_ROWS CLEAR FOR SPAWNING!
     */
    private void fillBoardRandomly() {
        // Clear the board first
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                currentGameMatrix[row][col] = 0;
            }
        }

        // Only fill bottom rows (leave top TOP_CLEAR_ROWS rows CLEAR for spawning!)
        List<Point> availableCells = new ArrayList<>();
        for (int row = TOP_CLEAR_ROWS; row < height; row++) {
            for (int col = 0; col < width; col++) {
                availableCells.add(new Point(row, col)); // store as (row, col)
            }
        }

        // Calculate cells to fill based on available area
        int totalAvailableCells = availableCells.size();
        int cellsToFill = (int) (totalAvailableCells * fillPercentage);

        // Shuffle and fill
        java.util.Collections.shuffle(availableCells, random);
        for (int i = 0; i < Math.min(cellsToFill, availableCells.size()); i++) {
            Point p = availableCells.get(i);
            int randomColor = random.nextInt(7) + 1; // Colors 1-7
            // p.x is row, p.y is col
            currentGameMatrix[p.x][p.y] = randomColor;
        }

        // Count total blocks
        countRemainingBlocks();
        System.out.println("[ReverseBoard] Board filled! Blocks to clear: " + totalBlocksRemaining
                + " (Top " + TOP_CLEAR_ROWS + " rows clear for spawning)");
    }

    /**
     * Count how many blocks are left on the board
     */
    private void countRemainingBlocks() {
        totalBlocksRemaining = 0;
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                if (currentGameMatrix[row][col] != 0) {
                    totalBlocksRemaining++;
                }
            }
        }
    }

    /**
     * Check if board is completely clear (WIN condition!)
     */
    public boolean isBoardClear() {
        return totalBlocksRemaining == 0;
    }

    /**
     * Board cleared! Refill and increase difficulty!
     */
    public void onBoardCleared() {
        boardsCleared++;

        // Award bonus!
        long timeElapsed = (System.currentTimeMillis() - startTime) / 1000; // seconds
        int clearBonus = 1000; // Base bonus
        if (timeElapsed < 120) { // Under 2 minutes
            clearBonus += 500;
        }
        score.add(clearBonus);

        // Increase difficulty
        fillPercentage = Math.min(MAX_FILL_PERCENT, fillPercentage + 0.02); // cap at MAX_FILL_PERCENT

        // Refill board
        fillBoardRandomly();
        startTime = System.currentTimeMillis();

        System.out.println("[ReverseBoard] 🎉 Board " + boardsCleared + " cleared! New fill: " + (int) (fillPercentage * 100) + "%");
    }

    /** Checks if board is completely cleared. */
    public int getBoardsCleared() {
        return boardsCleared;
    }

    /**
     * Called when the board is fully cleared.
     * Awards bonus, increases fill percentage, and refills the board.
     */
    public int getTotalBlocksRemaining() {
        return totalBlocksRemaining;
    }

    /**
     * Moves the current brick down one row if possible.
     *
     * @return true if move is successful
     */
    @Override
    public boolean moveBrickDown() {
        return moveBrick(0, 1);
    }

    /**
     * Moves the current brick left by one column if possible.
     *
     * @return true if move is successful
     */
    @Override
    public boolean moveBrickLeft() {
        return moveBrick(-1, 0);
    }

    /**
     * Moves the current brick right by one column if possible.
     *
     * @return true if move is successful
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
     * Rotates the current brick left if possible.
     *
     * @return true if rotation successful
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
     * Sets the current brick.
     *
     * @param brick the new brick to set
     */
    public void setCurrentBrick(Brick brick) {
        this.currentBrick = brick;
        brickRotator.setBrick(brick);
        try {
            brickRotator.setCurrentShape(0);
        } catch (Exception ignored) {
        }
    }

    /**
     * Returns the BrickRotator for the current brick.
     *
     * @return BrickRotator object
     */
    public BrickRotator getBrickRotator() {
        return brickRotator;
    }

    /**
     * Reset the offset to the canonical spawn position:
     * - centered horizontally (width/2 - 2)
     * - top row (0)
     *
     * NOTE: currentOffset.x = column, currentOffset.y = row
     */
    public void resetCurrentOffset() {
        int spawnCol = Math.max(0, width / 2 - 2);
        int spawnRow = 0;
        this.currentOffset = new Point(spawnCol, spawnRow);
    }

    /**
     * Creates a new brick at the spawn position and updates the preview queue.
     *
     * @return true if spawn fails (game over), false if spawn successful
     */
    @Override
    public boolean createNewBrick() {
        Brick next = upcomingBricks.poll();
        if (next == null) {
            next = brickGenerator.getBrick();
        }

        if (next == null) {
            System.err.println("[ReverseBoard] createNewBrick: BrickGenerator returned null.");
            return true;
        }

        currentBrick = next;
        brickRotator.setBrick(currentBrick);

        while (upcomingBricks.size() < PREVIEW_COUNT) {
            upcomingBricks.add(brickGenerator.getBrick());
        }

        // canonical spawn position (column, row)
        int spawnCol = Math.max(0, width / 2 - 2);
        int spawnRow = 0;
        currentOffset = new Point(spawnCol, spawnRow);

        int[][] shape = brickRotator.getCurrentShape();
        if (shape == null) {
            try {
                shape = currentBrick.getShapeMatrix().get(0);
                System.err.println("[ReverseBoard] createNewBrick: using fallback shape from Brick.");
            } catch (Exception e) {
                System.err.println("[ReverseBoard] createNewBrick: no shape available for spawned brick. Game over.");
                return true;
            }
        }

        // if center spawn conflicts, try small horizontal offsets (left/right)
        boolean spawnConflict = MatrixOperations.intersect(currentGameMatrix, shape,
                (int) currentOffset.getX(), (int) currentOffset.getY());

        if (spawnConflict) {
            // try shifting -2, -1, +1, +2 columns
            int[] offsets = {-2, -1, 1, 2};
            boolean found = false;
            for (int o : offsets) {
                int testCol = spawnCol + o;
                if (testCol < 0 || testCol + shape[0].length > width) continue;
                if (!MatrixOperations.intersect(currentGameMatrix, shape, testCol, spawnRow)) {
                    currentOffset = new Point(testCol, spawnRow);
                    found = true;
                    spawnConflict = false;
                    System.out.println("[ReverseBoard] spawn adjusted to col " + testCol + " to avoid collision.");
                    break;
                }
            }
            // If still conflict after tries -> treat as spawn conflict (game over)
            if (!found && spawnConflict) {
                System.err.println("[ReverseBoard] createNewBrick: spawn conflict at all tested positions -> game over/failed spawn.");
                return true;
            }
        }

        return spawnConflict;
    }

    /**
     * Returns the current board matrix (2D array of colors/values).
     *
     * @return board matrix
     */
    @Override
    public int[][] getBoardMatrix() {
        return currentGameMatrix;
    }

    /**
     * Returns the ViewData object for rendering the current brick and next brick preview.
     *
     * @return current ViewData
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
     * Returns a list of ViewData objects for the upcoming preview bricks.
     *
     * @return list of ViewData for preview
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
     * Merges the current brick into the board background permanently.
     */
    @Override
    public void mergeBrickToBackground() {
        currentGameMatrix = MatrixOperations.merge(currentGameMatrix, brickRotator.getCurrentShape(),
                (int) currentOffset.getX(), (int) currentOffset.getY());
    }

    /**
     * Clears any complete rows on the board and updates score and level.
     *
     * @return ClearRow object containing details of rows cleared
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

            try {
                java.lang.reflect.Method m = clearRow.getClass().getMethod("setScoreBonus", int.class);
                m.invoke(clearRow, scoreBonus);
            } catch (NoSuchMethodException nsme) {
            } catch (Exception e) {
            }
        }

        // Update remaining blocks count
        countRemainingBlocks();

        return clearRow;
    }

    /**
     * Returns the Score object of the board.
     *
     * @return Score object
     */
    @Override
    public Score getScore() {
        return score;
    }

    /**
     * Resets the board and starts a new game.
     */
    @Override
    public void newGame() {
        currentGameMatrix = new int[height][width]; // height x width!
        score.reset();
        currentBrick = null;
        totalLinesCleared = 0;
        level = 0;
        boardsCleared = 0;
        fillPercentage = 0.55;
        upcomingBricks.clear();
        for (int i = 0; i < PREVIEW_COUNT; i++) {
            upcomingBricks.add(brickGenerator.getBrick());
        }
        fillBoardRandomly();
        startTime = System.currentTimeMillis();
        createNewBrick();
    }

    /**
     * Computes the y-coordinate for the ghost (shadow) piece.
     *
     * @return y-coordinate of ghost piece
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
     * Calculates score bonus for cleared lines.
     *
     * @param linesCleared number of lines cleared at once
     * @return bonus points
     */
    public int calculateScoreBonus(int linesCleared) {
        int baseScore;
        switch (linesCleared) {
            case 1:
                baseScore = 100;
                break;
            case 2:
                baseScore = 300;
                break;
            case 3:
                baseScore = 500;
                break;
            case 4:
                baseScore = 800;
                break;
            default:
                baseScore = 0;
                break;
        }
        return baseScore;
    }

    /**
     * Updates the level based on the number of lines cleared.
     *
     * @param linesCleared number of lines cleared in last action
     */
    public void updateLevel(int linesCleared) {
        totalLinesCleared += linesCleared;
        level = totalLinesCleared / 10;
    }

    /**
     * Returns the current level.
     *
     * @return current level
     */
    public int getLevel() {
        return level;
    }

    /**
     * Returns total lines cleared so far.
     *
     * @return total lines cleared
     */
    public int getTotalLinesCleared() {
        return totalLinesCleared;
    }

    /**
     * Performs a hard drop of the current brick:
     * - Drops it to the lowest possible position
     * - Merges into the board
     * - Clears any rows
     * - Awards bonus points based on cells dropped
     *
     * @return points awarded for hard drop
     */
    public int hardDrop() {
        int cellsDropped = 0;
        while (moveBrickDown()) {
            cellsDropped++;
        }
        mergeBrickToBackground();
        clearRows();
        int hardDropBonus = cellsDropped * 2;
        score.add(hardDropBonus);
        return hardDropBonus;
    }
}
