package com.comp2042;

import com.comp2042.logic.bricks.Brick;
import com.comp2042.logic.bricks.BrickGenerator;
import com.comp2042.logic.bricks.RandomBrickGenerator;
import java.awt.*;

/**
 * SimpleBoard represents a standard Tetris board with:
 * - Holding/swapping pieces
 * - Hard drop
 * - Preview queue
 * - Level and score tracking
 * - Level 2 unlock logic
 */
public class SimpleBoard implements Board {

    private final int width;
    private final int height;
    private final BrickGenerator brickGenerator;
    private final BrickRotator brickRotator;
    private int[][] currentGameMatrix;
    private Point currentOffset;
    private final Score score;
    private final java.util.Queue<Brick> upcomingBricks = new java.util.LinkedList<>();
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
    private Brick heldBrick = null;   // currently held piece
    private boolean canHold = true;   // allow one hold per spawn (true after spawn)
    // Keep explicit reference to the current Brick (BrickRotator does the shape/rotation)
    private Brick currentBrick = null;
    // swap limit
    private int swapCount = 0;
    private static final int MAX_SWAPS = 5;
    private boolean level2Unlocked = false;

    /**
     * Returns true if Level 2 is unlocked.
     *
     * @return true if player reached score threshold to unlock Level 2
     */
    public boolean isLevel2Unlocked() {
        return level2Unlocked;
    }

    /**
     * Constructs a new SimpleBoard with the given width and height.
     * Initializes the game matrix, brick generator, rotator, score, and preview queue.
     *
     * @param width  Number of columns in the board
     * @param height Number of rows in the board
     */
    public SimpleBoard(int width, int height) {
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
     * Moves the current falling brick one row down.
     *
     * @return true if the brick successfully moved down, false if blocked
     */
    @Override
    public boolean moveBrickDown() {
        return moveBrick(0, 1);
    }

    /**
     * Moves the current falling brick one column to the left.
     *
     * @return true if the brick successfully moved left, false if blocked
     */
    @Override
    public boolean moveBrickLeft() {
        return moveBrick(-1, 0);
    }

    /**
     * Moves the current falling brick one column to the right.
     *
     * @return true if the brick successfully moved right, false if blocked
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
     * Rotates the current brick counter-clockwise.
     *
     * @return true if rotation succeeded without collision, false if blocked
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
     * Try to hold/swap current piece.
     * Returns true if a swap/hold actually occurred; false otherwise.
     */
    public boolean tryHoldCurrent() {
        // if swaps exhausted
        if (swapCount >= MAX_SWAPS) {
            return false;
        }

        if (!canHold) return false;

        if (currentBrick == null) {
            System.err.println("[SimpleBoard] tryHoldCurrent: no currentBrick to hold.");
            return false;
        }

        if (heldBrick == null) {
            // put current into hold, and spawn next from queue
            heldBrick = currentBrick;

            Brick next = upcomingBricks.poll();
            if (next == null) {
                next = brickGenerator.getBrick();
            }
            if (next == null) {
                System.err.println("[SimpleBoard] tryHoldCurrent: generator returned null for next brick.");
                return false;
            }
            currentBrick = next;
            brickRotator.setBrick(currentBrick);

            // Reset to spawn orientation if possible
            try { brickRotator.setCurrentShape(0); } catch (Exception ignored) {}

            // ensure spawn position
            currentOffset = new Point(3, 1);

            // refill preview safely
            while (upcomingBricks.size() < PREVIEW_COUNT) {
                upcomingBricks.add(brickGenerator.getBrick());
            }
        } else {
            // swap: put current into held and bring held into play
            Brick temp = currentBrick;
            currentBrick = heldBrick;
            heldBrick = temp;

            // apply to rotator and reset to spawn rotation/position
            brickRotator.setBrick(currentBrick);
            try { brickRotator.setCurrentShape(0); } catch (Exception ignored) {}
            currentOffset = new Point(3, 1);
        }

        // mark hold used for this spawn and count the swap
        canHold = false;
        swapCount++;
        return true;
    }

    /**
     * Returns the currently held brick.
     *
     * @return the held Brick, or null if none is held
     */
    public Brick getHeldBrick() {
        return heldBrick;
    }

    /**
     * Returns the number of swaps used so far.
     *
     * @return number of swaps performed
     */
    public int getSwapCount() {
        return swapCount;
    }

    /**
     * Returns the number of remaining swaps before reaching the swap limit.
     *
     * @return remaining swap count (0–5)
     */
    public int getRemainingSwaps() {
        return Math.max(0, MAX_SWAPS - swapCount);
    }

    /**
     * Set the current brick directly. Used by controller feature (shapeshift).
     */
    public void setCurrentBrick(Brick brick) {
        this.currentBrick = brick;
        brickRotator.setBrick(brick);
        try { brickRotator.setCurrentShape(0); } catch (Exception ignored) {}
    }

    /**
     * Expose BrickRotator so controller can access rotation/shape operations if needed.
     */
    public BrickRotator getBrickRotator() {
        return brickRotator;
    }

    /**
     * Reset spawn offset to standard spawn position.
     */
    public void resetCurrentOffset() {
        this.currentOffset = new Point(3, 1);
    }

    /**
     * Re-enable holding for the current spawn.
     */
    public void enableHold() {
        this.canHold = true;
    }

    /**
     * Attempt to replace the current falling brick with newBrick.
     * Returns true if the shapeshift succeeded (new brick placed), false if blocked.
     *
     * Behavior:
     * - Sets brickRotator and currentBrick to the new brick, resets rotation to 0.
     * - Tries to place the new shape at currentOffset; if blocked, attempts small wall-kicks:
     *   {0,0}, {-1,0}, {1,0}, {-2,0}, {2,0}, {0,-1}
     * - If none fit, reverts to the original brick and rotation and returns false.
     */
    public boolean shapeshiftTo(Brick newBrick) {
        if (newBrick == null) return false;
        if (currentOffset == null) {
            // no active piece — reject
            return false;
        }

        // remember old state so we can revert if needed
        Brick oldBrick = this.currentBrick;
        int savedRotation = 0;
        try {
            // try to capture current rotation index reflectively if BrickRotator stores it
            java.lang.reflect.Field f = brickRotator.getClass().getDeclaredField("currentPosition");
            f.setAccessible(true);
            savedRotation = f.getInt(brickRotator);
        } catch (Exception ignored) {
            // if not available, savedRotation remains 0
        }

        // swap in the new brick
        this.currentBrick = newBrick;
        brickRotator.setBrick(newBrick);
        try { brickRotator.setCurrentShape(0); } catch (Exception ignored) {}

        // try placement at current offset, and a few wall-kick translations if needed
        int baseX = (int) currentOffset.getX();
        int baseY = (int) currentOffset.getY();

        Point[] kicks = new Point[] {
                new Point(0, 0),
                new Point(-1, 0),
                new Point(1, 0),
                new Point(-2, 0),
                new Point(2, 0),
                new Point(0, -1)
        };

        int[][] candidateShape = brickRotator.getCurrentShape();
        boolean placed = false;
        Point chosenOffset = new Point(baseX, baseY);

        for (Point k : kicks) {
            int tryX = baseX + k.x;
            int tryY = baseY + k.y;
            boolean conflict = MatrixOperations.intersect(currentGameMatrix, candidateShape, tryX, tryY);
            if (!conflict) {
                chosenOffset.setLocation(tryX, tryY);
                placed = true;
                break;
            }
        }

        if (placed) {
            // commit chosen offset
            currentOffset.setLocation(chosenOffset);
            // keep canHold as-is (controller may decide to enable/disable)
            return true;
        } else {
            // revert to old brick and rotation
            this.currentBrick = oldBrick;
            brickRotator.setBrick(oldBrick);
            try { brickRotator.setCurrentShape(savedRotation); } catch (Exception ignored) {}
            return false;
        }
    }

    /**
     * Robust createNewBrick: returns true when spawn is blocked (game over).
     * Ensures currentBrick field is set, preview queue is refilled, sets spawn offset
     * before doing the collision check, and enables hold for this spawn.
     */
    @Override
    public boolean createNewBrick() {
        Brick next = upcomingBricks.poll();
        if (next == null) {
            next = brickGenerator.getBrick();
        }

        if (next == null) {
            // generator failed for some reason; treat as spawn-blocked
            System.err.println("[SimpleBoard] createNewBrick: BrickGenerator returned null.");
            return true;
        }

        // set current brick (important: avoid local shadowing)
        currentBrick = next;
        brickRotator.setBrick(currentBrick);

        // ensure preview queue size
        while (upcomingBricks.size() < PREVIEW_COUNT) {
            upcomingBricks.add(brickGenerator.getBrick());
        }

        // Set spawn coordinates BEFORE doing collision check
        currentOffset = new Point(3, 1);

        // Defensive: ensure a valid shape exists for collision check
        int[][] shape = brickRotator.getCurrentShape();
        if (shape == null) {
            try {
                shape = currentBrick.getShapeMatrix().get(0);
                System.err.println("[SimpleBoard] createNewBrick: using fallback shape from Brick.");
            } catch (Exception e) {
                System.err.println("[SimpleBoard] createNewBrick: no shape available for spawned brick. Game over.");
                return true; // spawn blocked
            }
        }

        // enable hold for this new spawn
        canHold = true;

        System.out.println("[SimpleBoard] Spawning brick: " + currentBrick.getClass().getSimpleName()
                + " at offset (" + currentOffset.x + "," + currentOffset.y + "), shape non-null: " + (shape != null));

        // if intersect returns true -> spawn overlaps background -> signal game over
        boolean spawnConflict = MatrixOperations.intersect(currentGameMatrix, shape,
                (int) currentOffset.getX(), (int) currentOffset.getY());

        return spawnConflict;
    }

    /**
     * Returns the current board matrix for rendering or logic.
     *
     * @return 2D integer array representing the board
     */
    @Override
    public int[][] getBoardMatrix() {
        return currentGameMatrix;
    }

    /**
     * Returns view data for rendering the current brick and next preview.
     *
     * @return ViewData object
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
     * Returns view data list for the upcoming preview bricks.
     *
     * @return List of ViewData for each preview brick
     */
    public java.util.List<ViewData> getUpcomingViewDataList() {
        java.util.List<ViewData> list = new java.util.ArrayList<>();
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
     * Merges the current brick into the board permanently.
     */
    @Override
    public void mergeBrickToBackground() {
        currentGameMatrix = MatrixOperations.merge(currentGameMatrix, brickRotator.getCurrentShape(), (int) currentOffset.getX(), (int) currentOffset.getY());
    }

    /**
     * Clears any full rows and updates the score and level.
     *
     * @return ClearRow object containing info on cleared rows and new matrix
     */
    @Override
    public ClearRow clearRows() {
        ClearRow clearRow = MatrixOperations.checkRemoving(currentGameMatrix);
        currentGameMatrix = clearRow.getNewMatrix();

        int linesCleared = clearRow.getLinesRemoved();
        if (linesCleared > 0) {
            // compute score based on current level (before increment)
            int scoreBonus = calculateScoreBonus(linesCleared);
            // increment level-tracking
            updateLevel(linesCleared);
            // apply score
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
     * Clears any full rows and updates the score and level.
     *
     * @return ClearRow object containing info on cleared rows and new matrix
     */
    @Override
    public Score getScore() {
        return score;
    }

    /**
     * Resets the board for a new game.
     * Clears matrix, score, swaps, held brick, and refills preview.
     */
    @Override
    public void newGame() {
        currentGameMatrix = new int[width][height];
        score.reset();
        heldBrick = null;
        currentBrick = null;
        canHold = true;
        swapCount = 0;
        level2Unlocked = false; // ← ADD THIS
        upcomingBricks.clear();
        for (int i = 0; i < PREVIEW_COUNT; i++) {
            upcomingBricks.add(brickGenerator.getBrick());
        }
        createNewBrick();
    }

    /**
     * Computes the ghost Y position of the current brick for shadow display.
     *
     * @return integer Y-coordinate of ghost piece
     */
    @Override
    public int computeGhostY() {
        if (brickRotator == null || brickRotator.getCurrentShape() == null || currentOffset == null) {
            return 0;
        }

        int[][] shape = brickRotator.getCurrentShape();
        int baseX = (int) currentOffset.getX();
        int testY = (int) currentOffset.getY();

        // Keep moving the shape down while there's NO conflict (intersect == false)
        while (true) {
            int nextY = testY + 1;
            boolean conflict = MatrixOperations.intersect(currentGameMatrix, shape, baseX, nextY);
            if (conflict) {
                break; // landing row found at testY
            } else {
                testY = nextY;
            }
        }

        return testY;
    }

    /**
     * Calculates the score bonus for clearing multiple lines at once.
     *
     * @param linesCleared number of lines cleared simultaneously
     * @return score bonus for the line clear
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
     * Updates level progression based on total lines cleared.
     * +1 level for every 10 cleared lines.
     *
     * @param linesCleared number of lines cleared in this action
     */
    public void updateLevel(int linesCleared) {
        totalLinesCleared += linesCleared;
        level = totalLinesCleared / 10; // +1 level every 10 lines
    }

    /**
     * Returns the current level value.
     *
     * @return current level
     */
    public int getLevel() {
        return level;
    }

    /**
     * Hard drop helper: moves the piece down until it locks, merges it and clears rows.
     * Returns hard-drop bonus points (NOT including line clear bonuses, which are already handled by clearRows()).
     */
    public int hardDrop() {
        int cellsDropped = 0;
        while(moveBrickDown()) {
            cellsDropped++;
        }
        // Now it cannot move further -> merge and clear. clearRows() will add line clear scores.
        mergeBrickToBackground();
        clearRows();
        // Hard drop bonus: 2 points per cell dropped (you can adjust multiplier)
        int hardDropBonus = cellsDropped * 2;
        score.add(hardDropBonus);
        return hardDropBonus;
    }

    /**
     * Checks whether the player's score has reached the threshold
     * required to unlock Level 2 (5,000 points).
     * If so, marks the board as Level 2 unlocked.
     */
    public void checkLevelUp() {
        int currentScore = score.scoreProperty().get();
        if (currentScore >= 5000 && !level2Unlocked) {
            level2Unlocked = true;
            System.out.println("[SimpleBoard] LEVEL 2 UNLOCKED!");
        }
    }
}
