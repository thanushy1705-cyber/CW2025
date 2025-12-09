package com.comp2042;

/**
 * Controller for Level 5 (Reverse Tetris / Endless Mode) gameplay.
 * The board starts 55% filled with random blocks.
 * Players must clear the board completely to progress.
 * Each board clear increases difficulty and speed.
 */
public class ReverseController implements InputEventListener {

    /** The game board with reverse Tetris mechanics */
    private ReverseBoard board;

    /** GUI controller for Level 5 display */
    private final Level5GuiController viewGuiController;

    /**
     * Creates a new ReverseController for Level 5.
     * Initializes the ReverseBoard with pre-filled blocks and sets up the GUI.
     *
     * @param c The Level5GuiController to manage display
     */
    public ReverseController(Level5GuiController c) {
        this.viewGuiController = c;

        // Create ReverseBoard (10 columns, 25 rows)
        this.board = new ReverseBoard(10, 25);

        board.createNewBrick();
        viewGuiController.setEventListener(this);
        viewGuiController.initGameView(board.getBoardMatrix(), board.getViewData());
        viewGuiController.bindScore(board.getScore().scoreProperty());
        viewGuiController.initUpcomingPreviews(board.getUpcomingViewDataList());
        viewGuiController.updateStatsDisplay();
    }

    /**
     * Gets the current game board.
     *
     * @return The ReverseBoard instance
     */
    public ReverseBoard getBoard() {
        return this.board;
    }

    /**
     * Handles downward movement of the active brick.
     * Checks for board clear condition after each piece locks.
     * When board is completely cleared, triggers refill and difficulty increase.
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

            // Lock brick and clear lines
            board.mergeBrickToBackground();
            clearRow = board.clearRows();

            // Calculate actual score gained
            int newScore = board.getScore().scoreProperty().get();
            int appliedBonus = newScore - prevScore;

            // Show score notification
            if (appliedBonus > 0) {
                viewGuiController.showScoreNotification(appliedBonus);
            }

            // Check if board is completely cleared (WIN condition!)
            if (board.isBoardClear()) {
                viewGuiController.onBoardCleared();
            }

            // Spawn next brick (game over if spawn blocked)
            if (board.createNewBrick()) {
                viewGuiController.gameOver();
            }

            // Update GUI
            viewGuiController.initUpcomingPreviews(board.getUpcomingViewDataList());
            viewGuiController.refreshGameBackground(board.getBoardMatrix());
            viewGuiController.updateStatsDisplay();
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
     * Board starts 55% filled with random blocks.
     */
    @Override
    public void createNewGame() {
        board.newGame();
        viewGuiController.refreshGameBackground(board.getBoardMatrix());
        viewGuiController.initUpcomingPreviews(board.getUpcomingViewDataList());
        viewGuiController.updateStatsDisplay();
    }

    /**
     * Computes the Y position where the ghost brick should be displayed.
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
     * Checks for board clear condition after drop.
     * If board is cleared, triggers celebration and refill.
     */
    public void hardDrop() {
        if (board == null) return;

        // Record score before drop
        int prevScore = board.getScore().scoreProperty().get();

        // Execute hard drop
        board.hardDrop();

        // Calculate and show score bonus
        int newScore = board.getScore().scoreProperty().get();
        int appliedBonus = newScore - prevScore;

        if (appliedBonus > 0) {
            viewGuiController.showScoreNotification(appliedBonus);
        }

        // Check if board is completely cleared (WIN condition!)
        if (board.isBoardClear()) {
            viewGuiController.onBoardCleared();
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
        viewGuiController.updateStatsDisplay();
    }
}