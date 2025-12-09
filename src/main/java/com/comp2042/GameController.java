package com.comp2042;
import com.comp2042.logic.bricks.Brick;
import com.comp2042.logic.bricks.IBrick;
import com.comp2042.logic.bricks.JBrick;
import com.comp2042.logic.bricks.LBrick;
import com.comp2042.logic.bricks.OBrick;
import com.comp2042.logic.bricks.SBrick;
import com.comp2042.logic.bricks.TBrick;
import com.comp2042.logic.bricks.ZBrick;

/**
 * Controller for Level 1 (Normal Mode) gameplay.
 * Manages game logic, user input, swap/hold mechanics, and shape-shifting.
 * Features 5 shapeshifts and hold/swap functionality per game.
 */
public class GameController implements InputEventListener {

    /** The game board instance */
    private Board board = new SimpleBoard(25, 10);

    /** GUI controller for display */
    private final GuiController viewGuiController;

    /** Maximum number of shapeshifts/swaps allowed */
    private static final int MAX_SPAWN = 5;

    /** Current number of shapeshifts/swaps remaining */
    private int currentSpawn = MAX_SPAWN;

    /** Track available shapeshifts (same as currentSpawn) */
    private int remainingSpawns = 5;

    /**
     * Gets the number of remaining shapeshifts/swaps.
     *
     * @return Number of spawns remaining
     */
    public int getRemainingSpawns() {
        return remainingSpawns;
    }

    /**
     * Resets the spawn counter to maximum (5).
     */
    public void resetSpawns() {
        remainingSpawns = 5;
    }

    /**
     * Creates a new GameController for Level 1.
     * Initializes the board, creates first brick, and sets up GUI bindings.
     *
     * @param c The GuiController to manage display
     */
    public GameController(GuiController c) {
        this.viewGuiController = c;
        board.createNewBrick();
        viewGuiController.setEventListener(this);
        viewGuiController.initGameView(board.getBoardMatrix(), board.getViewData());
        viewGuiController.bindScore(board.getScore().scoreProperty());
        viewGuiController.initUpcomingPreviews(board.getUpcomingViewDataList());

        // Show initial spawn count
        updateGuiSpawn();
    }

    /**
     * Uses one spawn/shapeshift from the player's available count.
     * Shows message if no spawns remain.
     */
    public void useSpawn() {
        if (currentSpawn > 0) {
            currentSpawn--;
            updateGuiSpawn();
        } else {
            System.out.println("No spawns left!");
            viewGuiController.showMessage("No swaps left!");
        }
    }

    /**
     * Resets spawn counter to maximum (5).
     */
    public void resetSpawn() {
        currentSpawn = MAX_SPAWN;
        updateGuiSpawn();
    }

    /**
     * Updates the GUI spawn label with current count.
     */
    private void updateGuiSpawn() {
        if (viewGuiController != null) {
            viewGuiController.updateSpawnLabel(currentSpawn);
        }
    }

    /**
     * Changes the active brick to a different tetromino type.
     * Consumes one spawn and checks for collision at current position.
     *
     * @param type Letter code for brick type (I, J, L, O, S, T, Z)
     * @return true if shapeshift was successful, false if blocked or no spawns
     */
    public boolean shapeshiftTo(String type) {
        if (type == null || board == null) return false;

        if (remainingSpawns <= 0) {
            viewGuiController.showMessage("No shapeshifts left!");
            return false;
        }

        Brick newBrick = switch (type.trim().toUpperCase()) {
            case "I" -> new IBrick();
            case "J" -> new JBrick();
            case "L" -> new LBrick();
            case "O" -> new OBrick();
            case "S" -> new SBrick();
            case "T" -> new TBrick();
            case "Z" -> new ZBrick();
            default -> null;
        };

        if (newBrick == null) {
            viewGuiController.showMessage("Unknown shape: " + type);
            return false;
        }

        if (board instanceof SimpleBoard sb) {
            boolean ok = sb.shapeshiftTo(newBrick);
            if (!ok) {
                viewGuiController.showMessage("Shape shift blocked!");
                return false;
            } else {
                useSpawn(); // decrement remaining Spawns and update GUI
                viewGuiController.updateCurrentViewData(board.getViewData());
                viewGuiController.refreshGameBackground(board.getBoardMatrix());
                viewGuiController.initUpcomingPreviews(board.getUpcomingViewDataList());
                viewGuiController.showMessage("Shapeshifted to " + type.toUpperCase());
                return true;
            }
        }

        return false;
    }

    /**
     * Gets the current board instance.
     *
     * @return The Board object
     */
    public Board getBoard() {
        return this.board;
    }

    /**
     * Handles downward movement of the active brick.
     * When brick locks, clears rows, awards points, and spawns next brick.
     *
     * @param event The move event (user input or automatic fall)
     * @return DownData containing cleared row info and updated view data
     */
    @Override
    public DownData onDownEvent(MoveEvent event) {
        boolean canMove = board.moveBrickDown();
        ClearRow clearRow = null;

        if (!canMove) {
            // record previous score before merge/clear
            int prevScore = board.getScore().scoreProperty().get();
            board.mergeBrickToBackground();
            clearRow = board.clearRows();

            // compute how many points were actually added by clearRows()/SimpleBoard/hardDrop logic
            int newScore = board.getScore().scoreProperty().get();
            int appliedBonus = newScore - prevScore;

            // show notification using the true applied value (this avoids using ClearRow.getScoreBonus())
            if (appliedBonus > 0) {
                viewGuiController.showScoreNotification(appliedBonus);
            }

            if (board.createNewBrick()) {
                viewGuiController.gameOver();
            }

            viewGuiController.initUpcomingPreviews(board.getUpcomingViewDataList());
            viewGuiController.refreshGameBackground(board.getBoardMatrix());
        } else {
            if (event.getEventSource() == EventSource.USER) {
            }
        }

        return new DownData(clearRow, board.getViewData());
    }

    /**
     * Handles left movement of the active brick.
     *
     * @param event The move event
     * @return Updated view data for the brick's new position
     */
    @Override
    public ViewData onLeftEvent(MoveEvent event) {
        board.moveBrickLeft();
        return board.getViewData();
    }

    /**
     * Handles right movement of the active brick.
     *
     * @param event The move event
     * @return Updated view data for the brick's new position
     */
    @Override
    public ViewData onRightEvent(MoveEvent event) {
        board.moveBrickRight();
        return board.getViewData();
    }

    /**
     * Handles rotation of the active brick.
     *
     * @param event The move event
     * @return Updated view data for the brick's new rotation
     */
    @Override
    public ViewData onRotateEvent(MoveEvent event) {
        board.rotateLeftBrick();
        return board.getViewData();
    }

    /**
     * Starts a new game by resetting the board and spawn counter.
     */
    @Override
    public void createNewGame() {
        board.newGame();
        resetSpawn();
        viewGuiController.refreshGameBackground(board.getBoardMatrix());
        viewGuiController.initUpcomingPreviews(board.getUpcomingViewDataList());
    }

    /**
     * Computes the Y position where the active brick would land if dropped.
     * Used for displaying the ghost brick.
     *
     * @return Row index where brick would land
     */
    public int computeGhostY() {
        return board.computeGhostY();
    }

    /**
     * Gets the current view data from the board.
     *
     * @return ViewData for the active brick
     */
    public ViewData getBoardViewData() {
        return board.getViewData();
    }

    /**
     * Attempts to hold/swap the current brick.
     * Consumes one spawn if successful.
     * Shows remaining swaps after each use.
     */
    public void tryHold() {
        if (board instanceof SimpleBoard) {
            boolean swapped = ((SimpleBoard) board).tryHoldCurrent();

            if (swapped) {
                // only now do we decrease spawn
                useSpawn();

                // refresh previews and board visuals
                viewGuiController.initUpcomingPreviews(board.getUpcomingViewDataList());
                viewGuiController.refreshGameBackground(board.getBoardMatrix());
                viewGuiController.updateCurrentViewData(board.getViewData());

                // show remaining swaps
                int remaining = ((SimpleBoard) board).getRemainingSwaps();
                viewGuiController.showMessage("Swap used — " + remaining + " left");
            } else {
                // either hold was not allowed for this spawn, or swaps exhausted
                int remaining = ((SimpleBoard) board).getRemainingSwaps();
                if (remaining <= 0) {
                    viewGuiController.showMessage("Swap limit reached");
                } else {
                    viewGuiController.showMessage("Cannot swap right now");
                }
            }
        }
    }

    /**
     * Gets the currently held brick.
     *
     * @return The held Brick, or null if no brick is held
     */
    public com.comp2042.logic.bricks.Brick getHeldBrick() {
        if (board instanceof SimpleBoard) {
            return ((SimpleBoard) board).getHeldBrick();
        }
        return null;
    }

    /**
     * Performs a hard drop (instant drop to bottom).
     * Awards bonus points for cells dropped and spawns next brick.
     */
    public void hardDrop() {
        if (board == null) return;

        // If the concrete board supports hardDrop (SimpleBoard), call it; otherwise fallback
        int prevScore = board.getScore().scoreProperty().get();
        int hardDropBonus = 0;

        if (board instanceof SimpleBoard sb) {
            try {
                hardDropBonus = sb.hardDrop(); // sb.hardDrop() merges & clearRows & adds score
            } catch (Exception e) {
                while (board.moveBrickDown()) { /* loop */ }
                board.mergeBrickToBackground();
                board.clearRows();
            }
        } else {
            while (board.moveBrickDown()) { /* loop */ }
            board.mergeBrickToBackground();
            board.clearRows();
        }

        int newScore = board.getScore().scoreProperty().get();
        int appliedBonus = newScore - prevScore;

        if (appliedBonus > 0) {
            viewGuiController.showScoreNotification(appliedBonus);
        }

        // spawn next piece; if spawn blocked -> game over
        if (board.createNewBrick()) {
            viewGuiController.gameOver();
            return;
        }

        // update GUI visuals (previews, board background, active brick view)
        viewGuiController.initUpcomingPreviews(board.getUpcomingViewDataList());
        viewGuiController.refreshGameBackground(board.getBoardMatrix());
        viewGuiController.updateCurrentViewData(board.getViewData());
    }

    /**
     * Triggers a superpower ability (currently only SHAPESHIFT).
     *
     * @param type Type of superpower ("SHAPESHIFT")
     * @param param Parameter for the power (brick letter for shapeshift)
     * @return true if power was used successfully
     */
    public boolean triggerSuperpower(String type, String param) {
        if ("SHAPESHIFT".equals(type)) {
            // implement shapeshift logic
            if (remainingSpawns > 0) {
                shapeshiftTo(param); //  existing shapeshift logic
                remainingSpawns--;
                return true;
            } else {
                return false; // no spawns left
            }
        }
        return false;
    }
}