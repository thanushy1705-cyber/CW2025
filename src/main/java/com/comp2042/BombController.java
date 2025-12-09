package com.comp2042;

/**
 * Controller for Level 4 (Bomb Mode) gameplay.
 * Manages game logic, user input, and communication between BombBoard and Level4GuiController.
 * Handles bomb explosions when lines containing bombs are cleared.
 */
public class BombController implements InputEventListener {

    /** The game board with bomb mechanics */
    private Board board;

    /** GUI controller for Level 4 display */
    private final Level4GuiController viewGuiController;

    /**
     * Creates a new BombController for Level 4.
     * Initializes the BombBoard, creates the first brick, and sets up the GUI.
     *
     * @param c The Level4GuiController to manage display
     */
    public BombController(Level4GuiController c) {
        this.viewGuiController = c;

        // Create BombBoard (25 rows, 10 columns)
        this.board = new BombBoard(25, 10);

        board.createNewBrick();
        viewGuiController.setEventListener(this);
        viewGuiController.initGameView(board.getBoardMatrix(), board.getViewData());
        viewGuiController.bindScore(board.getScore().scoreProperty());
        viewGuiController.initUpcomingPreviews(board.getUpcomingViewDataList());
    }

    /**
     * Gets the current game board.
     *
     * @return The BombBoard instance
     */
    public Board getBoard() {
        return this.board;
    }

    /**
     * Handles downward movement of the active brick.
     * When brick can't move down, merges it, clears rows (triggering bomb explosions),
     * awards points, and spawns the next brick.
     *
     * @param event The move event (user input or automatic fall)
     * @return DownData containing cleared row info and updated view data
     */
    @Override
    public DownData onDownEvent(MoveEvent event) {
        boolean canMove = board.moveBrickDown();
        ClearRow clearRow = null;

        if (!canMove) {
            // Record score before merge/clear
            int prevScore = board.getScore().scoreProperty().get();

            // Lock brick and clear lines (bombs explode here!)
            board.mergeBrickToBackground();
            clearRow = board.clearRows();

            // Calculate actual score gained
            int newScore = board.getScore().scoreProperty().get();
            int appliedBonus = newScore - prevScore;

            // Show score notification
            if (appliedBonus > 0) {
                viewGuiController.showScoreNotification(appliedBonus);
            }

            // Spawn next brick (game over if spawn blocked)
            if (board.createNewBrick()) {
                viewGuiController.gameOver();
            }

            // Update GUI
            viewGuiController.initUpcomingPreviews(board.getUpcomingViewDataList());
            viewGuiController.refreshGameBackground(board.getBoardMatrix());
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
     * Starts a new game by resetting the board and refreshing the GUI.
     */
    @Override
    public void createNewGame() {
        board.newGame();
        viewGuiController.refreshGameBackground(board.getBoardMatrix());
        viewGuiController.initUpcomingPreviews(board.getUpcomingViewDataList());
    }

    /**
     * Computes the Y position where the ghost brick should be displayed.
     * Ghost shows where the brick will land if dropped.
     *
     * @return Row index for ghost brick display
     */
    public int computeGhostY() {
        return board.computeGhostY();
    }

    /**
     * Gets the current view data for the active brick.
     *
     * @return ViewData containing brick shape, position, and next brick
     */
    public ViewData getBoardViewData() {
        return board.getViewData();
    }

    /**
     * Performs a hard drop (instant drop to bottom).
     * Drops brick, locks it, clears rows (with bomb explosions),
     * awards bonus points, and spawns next brick.
     */
    public void hardDrop() {
        if (board == null) return;

        // Record score before drop
        int prevScore = board.getScore().scoreProperty().get();

        // Execute hard drop with bomb board logic
        if (board instanceof BombBoard bb) {
            try {
                bb.hardDrop();
            } catch (Exception e) {
                // Fallback: manual drop
                while (board.moveBrickDown()) { }
                board.mergeBrickToBackground();
                board.clearRows();
            }
        } else {
            // Generic fallback
            while (board.moveBrickDown()) { }
            board.mergeBrickToBackground();
            board.clearRows();
        }

        // Calculate and show score bonus
        int newScore = board.getScore().scoreProperty().get();
        int appliedBonus = newScore - prevScore;

        if (appliedBonus > 0) {
            viewGuiController.showScoreNotification(appliedBonus);
        }

        // Spawn next brick (game over if blocked)
        if (board.createNewBrick()) {
            viewGuiController.gameOver();
            return;
        }

        // Update GUI
        viewGuiController.initUpcomingPreviews(board.getUpcomingViewDataList());
        viewGuiController.refreshGameBackground(board.getBoardMatrix());
        viewGuiController.updateCurrentViewData(board.getViewData());
    }
}