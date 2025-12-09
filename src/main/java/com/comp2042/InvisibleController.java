package com.comp2042;

/**
 * Controller for Level 3 (Invisible Mode) gameplay.
 * Manages game logic where locked blocks become semi-transparent (20% opacity).
 * Players must rely on memory to place pieces effectively.
 */
public class InvisibleController implements InputEventListener {

    /** The game board with invisible mechanics */
    private Board board;

    /** GUI controller for Level 3 display */
    private final Level3GuiController viewGuiController;

    /**
     * Creates a new InvisibleController for Level 3.
     * Initializes the InvisibleBoard and sets up the GUI.
     *
     * @param c The Level3GuiController to manage display
     */
    public InvisibleController(Level3GuiController c) {
        this.viewGuiController = c;

        // Create InvisibleBoard (25 rows, 10 columns - same as Level 1)
        this.board = new InvisibleBoard(25, 10);

        board.createNewBrick();
        viewGuiController.setEventListener(this);
        viewGuiController.initGameView(board.getBoardMatrix(), board.getViewData());
        viewGuiController.bindScore(board.getScore().scoreProperty());
        viewGuiController.initUpcomingPreviews(board.getUpcomingViewDataList());
    }

    /**
     * Gets the current game board.
     *
     * @return The InvisibleBoard instance
     */
    public Board getBoard() {
        return this.board;
    }

    /**
     * Handles downward movement of the active brick.
     * When brick can't move down, merges it, clears rows, awards points,
     * and spawns the next brick. Locked blocks become invisible.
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

            // Spawn next brick (game over if spawn blocked)
            if (board.createNewBrick()) {
                viewGuiController.gameOver();
            }

            // Update GUI (locked blocks rendered with 20% opacity)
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
     * Drops brick, locks it, clears rows, awards bonus points, and spawns next brick.
     */
    public void hardDrop() {
        if (board == null) return;

        // Record score before drop
        int prevScore = board.getScore().scoreProperty().get();

        // Execute hard drop
        if (board instanceof InvisibleBoard ib) {
            try {
                ib.hardDrop();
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