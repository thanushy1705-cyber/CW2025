package com.comp2042;

/**
 * Controller for the Speed Demon level of Tetris.
 * Handles all game logic for moving bricks, detecting collisions,
 * scoring, and interacting with the Level2 GUI.
 *
 * <p>Implements InputEventListener to handle user input events.</p>
 */
public class SpeedDemonController implements InputEventListener {

    private Board board;
    private final Level2GuiController viewGuiController;

    /**
     * Constructs a SpeedDemonController and initializes the game board and GUI.
     *
     * @param c the Level2GuiController to link with this controller
     */
    public SpeedDemonController(Level2GuiController c) {
        this.viewGuiController = c;

        this.board = new SpeedDemonBoard(25, 10);

        board.createNewBrick();
        viewGuiController.setEventListener(this);
        viewGuiController.initGameView(board.getBoardMatrix(), board.getViewData());
        viewGuiController.bindScore(board.getScore().scoreProperty());
        viewGuiController.initUpcomingPreviews(board.getUpcomingViewDataList());
    }

    /**
     * Returns the current game board.
     *
     * @return the Board object
     */
    public Board getBoard() {
        return this.board;
    }

    /**
     * Handles downward movement events for the active brick.
     * Moves the brick down, merges it if it cannot move further,
     * clears completed rows, updates the score, and spawns a new brick.
     * Also checks for speed increases in SpeedDemonBoard.
     *
     * @param event the MoveEvent representing the down action
     * @return DownData containing cleared row info and updated view data
     */
    @Override
    public DownData onDownEvent(MoveEvent event) {
        boolean canMove = board.moveBrickDown();
        ClearRow clearRow = null;

        if (!canMove) {
            int prevScore = board.getScore().scoreProperty().get();
            board.mergeBrickToBackground();
            clearRow = board.clearRows();

            int newScore = board.getScore().scoreProperty().get();
            int appliedBonus = newScore - prevScore;

            if (appliedBonus > 0) {
                viewGuiController.showScoreNotification(appliedBonus);
            }

            if (board.createNewBrick()) {
                viewGuiController.gameOver();
            }

            viewGuiController.initUpcomingPreviews(board.getUpcomingViewDataList());
            viewGuiController.refreshGameBackground(board.getBoardMatrix());

            // Check for speed increase every 10 lines
            if (board instanceof SpeedDemonBoard sdb) {
                viewGuiController.checkSpeedIncrease(sdb.getTotalLinesCleared());
            }
        }

        return new DownData(clearRow, board.getViewData());
    }

    /**
     * Handles left movement events for the active brick.
     *
     * @param event the MoveEvent representing the left action
     * @return ViewData reflecting the brick's new position
     */
    @Override
    public ViewData onLeftEvent(MoveEvent event) {
        board.moveBrickLeft();
        return board.getViewData();
    }

    /**
     * Handles right movement events for the active brick.
     *
     * @param event the MoveEvent representing the right action
     * @return ViewData reflecting the brick's new position
     */
    @Override
    public ViewData onRightEvent(MoveEvent event) {
        board.moveBrickRight();
        return board.getViewData();
    }

    /**
     * Handles rotation events for the active brick.
     *
     * @param event the MoveEvent representing the rotation action
     * @return ViewData reflecting the brick's new rotation
     */
    @Override
    public ViewData onRotateEvent(MoveEvent event) {
        board.rotateLeftBrick();
        return board.getViewData();
    }

    /**
     * Initializes a new game session by resetting the board
     * and refreshing all GUI components.
     */
    @Override
    public void createNewGame() {
        board.newGame();
        viewGuiController.refreshGameBackground(board.getBoardMatrix());
        viewGuiController.initUpcomingPreviews(board.getUpcomingViewDataList());
    }

    /**
     * Computes the Y-coordinate for the ghost brick (predicted landing position).
     *
     * @return the Y-coordinate of the ghost brick
     */
    public int computeGhostY() {
        return board.computeGhostY();
    }

    /**
     * Returns the current view data of the board for rendering.
     *
     * @return ViewData of the active brick and background
     */
    public ViewData getBoardViewData() {
        return board.getViewData();
    }

    /**
     * Performs a "hard drop" of the active brick, instantly moving it
     * to the bottom and applying any scoring bonuses.
     * Also handles row clearing, spawning the next brick, updating the GUI,
     * and checking for speed increases.
     */
    public void hardDrop() {
        if (board == null) return;

        int prevScore = board.getScore().scoreProperty().get();
        int hardDropBonus = 0;

        if (board instanceof SpeedDemonBoard sdb) {
            try {
                hardDropBonus = sdb.hardDrop();
            } catch (Exception e) {
                while (board.moveBrickDown()) { }
                board.mergeBrickToBackground();
                board.clearRows();
            }
        } else {
            while (board.moveBrickDown()) { }
            board.mergeBrickToBackground();
            board.clearRows();
        }

        int newScore = board.getScore().scoreProperty().get();
        int appliedBonus = newScore - prevScore;

        if (appliedBonus > 0) {
            viewGuiController.showScoreNotification(appliedBonus);
        }

        if (board.createNewBrick()) {
            viewGuiController.gameOver();
            return;
        }

        viewGuiController.initUpcomingPreviews(board.getUpcomingViewDataList());
        viewGuiController.refreshGameBackground(board.getBoardMatrix());
        viewGuiController.updateCurrentViewData(board.getViewData());

        // Check for speed increase
        if (board instanceof SpeedDemonBoard sdb) {
            viewGuiController.checkSpeedIncrease(sdb.getTotalLinesCleared());
        }
    }
}