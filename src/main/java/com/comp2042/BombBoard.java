package com.comp2042;

import com.comp2042.logic.bricks.Brick;
import com.comp2042.logic.bricks.BrickGenerator;
import com.comp2042.logic.bricks.BombBrickGenerator;
import java.awt.*;
import java.util.LinkedList;
import java.util.Queue;
import java.util.ArrayList;
import java.util.List;

/**
 * BombBoard implements Level 4 gameplay mechanics.
 * Features bomb blocks (color 8) that explode in a 3x3 area when a line is cleared.
 * Players must reach 10,000 points within 5 minutes while bombs clear surrounding blocks.
 * Unlocks Level 5 at 10,000+ points.
 */
public class BombBoard implements Board {

    /** Board width in columns */
    private final int width;

    /** Board height in rows */
    private final int height;

    /** Generator that creates bricks with bombs */
    private final BrickGenerator brickGenerator;

    /** Manages brick rotation states */
    private final BrickRotator brickRotator;

    /** Current game board state (rows x columns) */
    private int[][] currentGameMatrix;

    /** Current position of the active brick (x=column, y=row) */
    private Point currentOffset;

    /** Player's score tracker */
    private final Score score;

    /** Queue of upcoming bricks for preview */
    private final Queue<Brick> upcomingBricks = new LinkedList<>();

    /** Number of bricks to show in preview */
    private static final int PREVIEW_COUNT = 3;

    /** Current level (increases every 10 lines cleared) */
    protected int level = 0;

    /** Total lines cleared in the game */
    protected int totalLinesCleared = 0;

    /** Currently active brick */
    private Brick currentBrick = null;

    /** Whether Level 5 has been unlocked (10,000+ points) */
    private boolean level5Unlocked = false;

    /** Color code for bomb blocks (rendered as red) */
    private static final int BOMB_COLOR = 8; // Red bomb

    /** Bonus points awarded for each bomb explosion */
    private static final int BOMB_BONUS = 500; // +500 for bomb explosion

    /**
     * Checks if Level 5 has been unlocked.
     *
     * @return true if player has scored 10,000+ points
     */
    public boolean isLevel5Unlocked() {
        return level5Unlocked;
    }

    /**
     * Creates a new BombBoard for Level 4.
     * Initializes the board with bomb brick generator and preview queue.
     */
    public BombBoard(int width, int height) {
        this.width = width;
        this.height = height;
        currentGameMatrix = new int[width][height];
        brickGenerator = new BombBrickGenerator();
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

    /**
     * Internal method to move the brick by a given offset.
     * Checks for collisions before moving.
     *
     * @param dx Horizontal offset (negative=left, positive=right)
     * @param dy Vertical offset (negative=up, positive=down)
     * @return true if move was successful, false if blocked
     */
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
     * Gets the brick rotator for managing rotation states.
     *
     * @return The BrickRotator instance
     */
    public BrickRotator getBrickRotator() {
        return brickRotator;
    }

    /**
     * Resets the brick spawn position to the center top of the board.
     */
    public void resetCurrentOffset() {
        this.currentOffset = new Point(3, 1);
    }

    /**
     * Creates and spawns a new brick at the top of the board.
     * Checks for spawn collision (game over condition).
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
            System.err.println("[BombBoard] createNewBrick: BrickGenerator returned null.");
            return true;
        }

        currentBrick = next;
        brickRotator.setBrick(currentBrick);

        // Refill preview queue
        while (upcomingBricks.size() < PREVIEW_COUNT) {
            upcomingBricks.add(brickGenerator.getBrick());
        }

        currentOffset = new Point(3, 1);

        int[][] shape = brickRotator.getCurrentShape();
        if (shape == null) {
            try {
                shape = currentBrick.getShapeMatrix().get(0);
                System.err.println("[BombBoard] createNewBrick: using fallback shape from Brick.");
            } catch (Exception e) {
                System.err.println("[BombBoard] createNewBrick: no shape available for spawned brick. Game over.");
                return true;
            }
        }

        System.out.println("[BombBoard] Spawning brick: " + currentBrick.getClass().getSimpleName()
                + " at offset (" + currentOffset.x + "," + currentOffset.y + "), shape non-null: " + (shape != null));

        boolean spawnConflict = MatrixOperations.intersect(currentGameMatrix, shape,
                (int) currentOffset.getX(), (int) currentOffset.getY());

        return spawnConflict;
    }

    /**
     * Gets the current board state matrix.
     *
     * @return 2D array representing the board (0=empty, 1-7=colors, 8=bomb)
     */
    @Override
    public int[][] getBoardMatrix() {
        return currentGameMatrix;
    }

    /**
     * Gets the current view data for rendering.
     *
     * @return ViewData containing brick shape, position, and next brick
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
     * Gets view data for all upcoming bricks in the preview queue.
     *
     * @return List of ViewData for each preview brick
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
     * Merges the active brick into the background board.
     * Called when the brick can no longer move down.
     */
    @Override
    public void mergeBrickToBackground() {
        currentGameMatrix = MatrixOperations.merge(currentGameMatrix, brickRotator.getCurrentShape(),
                (int) currentOffset.getX(), (int) currentOffset.getY());
    }

    /**
     * Clears complete rows and handles bomb explosions.
     * BOMB MECHANIC: When a bomb is in a cleared row, it explodes in a 3x3 area!
     * Awards bonus points for bombs and cleared lines.
     *
     * @return ClearRow data containing new matrix and lines cleared
     */
    @Override
    public ClearRow clearRows() {
        // First, check for bombs in the CURRENT matrix before clearing
        List<Point> bombLocations = new ArrayList<>();

        // Scan the entire board for bomb blocks
        for (int i = 0; i < currentGameMatrix.length; i++) {
            for (int j = 0; j < currentGameMatrix[i].length; j++) {
                if (currentGameMatrix[i][j] == BOMB_COLOR) {
                    // Check if this row will be cleared
                    boolean rowFull = true;
                    for (int col = 0; col < currentGameMatrix[i].length; col++) {
                        if (currentGameMatrix[i][col] == 0) {
                            rowFull = false;
                            break;
                        }
                    }
                    if (rowFull) {
                        bombLocations.add(new Point(j, i)); // Store bomb location
                    }
                }
            }
        }

        // Now do the normal clear
        ClearRow clearRow = MatrixOperations.checkRemoving(currentGameMatrix);
        currentGameMatrix = clearRow.getNewMatrix();

        // Calculate bomb bonus
        int bombBonus = 0;
        if (!bombLocations.isEmpty()) {
            // For each bomb that was in a cleared row, explode it!
            for (Point bombPos : bombLocations) {
                explodeBombAt(bombPos.x, bombPos.y);
                bombBonus += BOMB_BONUS;
            }
            System.out.println("[BombBoard] " + bombLocations.size() + " BOMB(S) EXPLODED! Bonus: " + bombBonus);
        }

        int linesCleared = clearRow.getLinesRemoved();
        if (linesCleared > 0) {
            int scoreBonus = calculateScoreBonus(linesCleared) + bombBonus;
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
     * Triggers a bomb explosion at the specified coordinates.
     * Clears a 3x3 area centered on the bomb position.
     *
     * @param bombCol Column position of the bomb
     * @param bombRow Row position of the bomb
     */
    private void explodeBombAt(int bombCol, int bombRow) {
        // Clear 3x3 area centered on bomb
        for (int r = bombRow - 1; r <= bombRow + 1; r++) {
            for (int c = bombCol - 1; c <= bombCol + 1; c++) {
                if (r >= 0 && r < currentGameMatrix.length &&
                        c >= 0 && c < currentGameMatrix[r].length) {
                    currentGameMatrix[r][c] = 0; // Clear the block
                }
            }
        }

        System.out.println("[BombBoard] 💣 Bomb exploded at (" + bombRow + "," + bombCol + ") - 3x3 cleared!");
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
     * Clears the board, resets score, level, and refills preview queue.
     */
    @Override
    public void newGame() {
        currentGameMatrix = new int[width][height];
        score.reset();
        currentBrick = null;
        level5Unlocked = false;
        totalLinesCleared = 0;
        level = 0;
        upcomingBricks.clear();
        for (int i = 0; i < PREVIEW_COUNT; i++) {
            upcomingBricks.add(brickGenerator.getBrick());
        }
        createNewBrick();
    }

    /**
     * Computes the Y position where the active brick would land if dropped.
     * Used for displaying the ghost brick.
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
     * Calculates score bonus based on number of lines cleared simultaneously.
     * Single: 100, Double: 300, Triple: 500, Tetris: 800
     *
     * @param linesCleared Number of lines cleared (1-4)
     * @return Base score bonus (before bomb bonuses)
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
     * Level increases every 10 lines.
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
     * @return Current level (0-based)
     */
    public int getLevel() {
        return level;
    }

    /**
     * Gets the total number of lines cleared.
     *
     * @return Total lines cleared in current game
     */
    public int getTotalLinesCleared() {
        return totalLinesCleared;
    }

    /**
     * Performs a hard drop (instant drop to bottom).
     * Awards 2 points per cell dropped.
     *
     * @return Hard drop bonus score awarded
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
     * Checks if the player has reached 10,000 points to unlock Level 5.
     * Called after each line clear.
     */
    public void checkLevelUp() {
        int currentScore = score.scoreProperty().get();
        if (currentScore >= 10000 && !level5Unlocked) {
            level5Unlocked = true;
            System.out.println("[BombBoard] LEVEL 5 UNLOCKED!");
        }
    }
}