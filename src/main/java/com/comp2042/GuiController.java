package com.comp2042;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import java.util.List;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.Group;
import javafx.scene.effect.Reflection;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import java.util.ArrayList;
import javafx.scene.text.Font;
import javafx.util.Duration;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.scene.layout.HBox;
import javafx.scene.control.Button;
import javafx.application.Platform;
import javafx.scene.effect.DropShadow;
import javafx.geometry.Insets;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.Parent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * Constructs a new GUI Controller for Level 1 (Normal Mode).
 */
public class GuiController implements Initializable {

    /**
     * Manages all visual elements, user input, animations, and UI interactions.
     * Features shape picker popup, hold/swap mechanics, ghost piece, and level progression.
     */
    public GuiController() {
    }

    private MusicDirectory musicDirectory = MusicDirectory.getInstance();
    private static final int BRICK_SIZE = 32;
    private static final int PREVIEW_SCALE = 1; // half-size bricks for preview
    // --- Shape picker overlay ---
    private Pane pickerOverlay = null;
    private boolean pickerOpen = false;

    @FXML
    private Pane rootPane;

    @FXML
    private ImageView bgImage;

    @FXML
    private Label scoreLabel;

    @FXML
    private GridPane gamePanel;

    @FXML
    private Group groupNotification;

    @FXML
    private GridPane brickPanel;

    @FXML
    private GameOverPanel gameOverPanel;

    @FXML
    private GridPane preview1;

    @FXML
    private GridPane preview2;

    @FXML
    private GridPane preview3;

    @FXML
    private Pane gamePane1;

    @FXML
    private Label spawnLabel;

    private GameController gameController;

    private Board board;

    public void updateSpawnLabel(int count) {
        spawnLabel.setText("Spawn: " + count + "/5");
        if (count == 0) {
            spawnLabel.setTextFill(Color.GRAY);
        } else {
            spawnLabel.setTextFill(Color.BLACK);
        }
    }

    private Rectangle[][] displayMatrix;
    private InputEventListener eventListener;
    private Rectangle[][] rectangles;
    private Timeline timeLine;
    private final BooleanProperty isPause = new SimpleBooleanProperty();
    private final BooleanProperty isGameOver = new SimpleBooleanProperty();
    private final ArrayList<Rectangle> ghostRects = new ArrayList<>();
    private boolean ghostEnabled = true;
    private String gameMode = "EASY";
    private Button level2Button = null; // Level 2 transition button

    @FXML
    private javafx.scene.control.Button powerButton;

    @FXML
    private javafx.scene.control.ProgressBar powerCooldownBar;

    private static final int POWER_COOLDOWN_MS = 1000; // 1 second cooldown
    private Timeline powerCooldownTimeline;

    /**
     * Initializes the GUI controller.
     * Sets up background, key handlers, game over panel, and background music.
     *
     * @param location URL location (unused)
     * @param resources Resource bundle (unused)
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        Font.loadFont(getClass().getClassLoader().getResource("digital.ttf").toExternalForm(), 38);
        try {
            Image img = new Image(getClass().getResource("/new_background.jpg").toExternalForm());
            bgImage.setImage(img);
            bgImage.fitWidthProperty().bind(rootPane.widthProperty());
            bgImage.fitHeightProperty().bind(rootPane.heightProperty());
            bgImage.setPreserveRatio(false);
            bgImage.toBack();

        } catch (NullPointerException e) {
            System.err.println("Background image not found! Check path and filename.");
        }

        gamePanel.setFocusTraversable(true);
        gamePanel.requestFocus();
        gamePanel.setOnKeyPressed(new EventHandler<KeyEvent>() {


            /**
             * Handles all keyboard input for game controls.
             * P: Pause/Resume, G: Toggle ghost, C: Swap/Hold, X: Shape picker,
             * SHIFT: Hard drop, Arrow keys/WASD: Movement/Rotation, N: New game
             *
             * @param keyEvent The key press event
             */
            @Override
            public void handle(KeyEvent keyEvent) {
                // Toggle pause with P
                if (keyEvent.getCode() == KeyCode.P) {
                    togglePause();
                    keyEvent.consume();
                    return;
                }
                // Toggle ghost with G
                if (keyEvent.getCode() == KeyCode.G) {
                    ghostEnabled = !ghostEnabled;
                    refreshGhostFromCurrentViewData();
                    keyEvent.consume();
                    return;
                }
                // Swap with C
                if (keyEvent.getCode() == KeyCode.C) {
                    System.out.println("[GuiController] C key pressed - attempting hold");
                    if (eventListener instanceof GameController controller) {
                        controller.tryHold();
                    }
                    keyEvent.consume();
                    return;
                }
                // Shapeshift with X
                if (keyEvent.getCode() == KeyCode.X) {
                    System.out.println("[GuiController] X pressed - opening shape picker");
                    showShapePickerPopup();
                    keyEvent.consume();
                    return;
                }

                // Hard drop with SHIFT (both left and right SHIFT map to KeyCode.SHIFT)
                if (isPause.getValue() == Boolean.FALSE && isGameOver.getValue() == Boolean.FALSE) {
                    if (keyEvent.getCode() == KeyCode.SHIFT) {
                        System.out.println("[GuiController] SHIFT pressed - hard drop");
                        if (eventListener instanceof GameController controller) {
                            controller.hardDrop();
                            // refresh visuals after hard drop
                            try { updateCurrentViewData(board.getViewData()); } catch (Exception ignored) {}
                            try { refreshGameBackground(board.getBoardMatrix()); } catch (Exception ignored) {}
                            try { initUpcomingPreviews(board.getUpcomingViewDataList()); } catch (Exception ignored) {}
                        }
                        keyEvent.consume();
                        return;
                    }

                    if (keyEvent.getCode() == KeyCode.LEFT || keyEvent.getCode() == KeyCode.A) {
                        refreshBrick(eventListener.onLeftEvent(new MoveEvent(EventType.LEFT, EventSource.USER)));
                        keyEvent.consume();
                    }
                    if (keyEvent.getCode() == KeyCode.RIGHT || keyEvent.getCode() == KeyCode.D) {
                        refreshBrick(eventListener.onRightEvent(new MoveEvent(EventType.RIGHT, EventSource.USER)));
                        keyEvent.consume();
                    }
                    if (keyEvent.getCode() == KeyCode.UP || keyEvent.getCode() == KeyCode.W) {
                        refreshBrick(eventListener.onRotateEvent(new MoveEvent(EventType.ROTATE, EventSource.USER)));
                        keyEvent.consume();
                    }
                    if (keyEvent.getCode() == KeyCode.DOWN || keyEvent.getCode() == KeyCode.S) {
                        moveDown(new MoveEvent(EventType.DOWN, EventSource.USER));
                        keyEvent.consume();
                    }
                }
                if (keyEvent.getCode() == KeyCode.N) {
                    newGame(null);
                }
            }
        });
        gameOverPanel.setVisible(false);

        final Reflection reflection = new Reflection();
        reflection.setFraction(0.8);
        reflection.setTopOpacity(0.9);
        reflection.setTopOffset(-12);
        System.out.println("[GuiController] Starting background music in initialize...");
        musicDirectory.playBackgroundMusic();
        System.out.println("[GuiController] Background music started!");
    }

    /**
     * Shows the shape picker popup overlay.
     * Pauses the game while picker is open.
     * Creates a grid of buttons for each tetromino type (I, J, L, O, S, T, Z).
     */
    private void showShapePickerPopup() {
        if (pickerOpen) return;
        pickerOpen = true;

        // Pause timeline & mark paused
        if (timeLine != null && timeLine.getStatus() == Timeline.Status.RUNNING) {
            timeLine.pause();
        }
        isPause.setValue(Boolean.TRUE);

        Pane attachRoot = null;
        if (rootPane != null) {
            attachRoot = rootPane;
        } else if (gamePanel != null && gamePanel.getScene() != null && gamePanel.getScene().getRoot() instanceof Pane) {
            attachRoot = (Pane) gamePanel.getScene().getRoot();
        } else if (bgImage != null && bgImage.getScene() != null && bgImage.getScene().getRoot() instanceof Pane) {
            attachRoot = (Pane) bgImage.getScene().getRoot();
        }

        if (attachRoot == null) {
            System.err.println("[GuiController] showShapePickerPopup: no attachable root found - aborting.");
            pickerOpen = false;
            // Resume timeline if we paused it
            if (timeLine != null && timeLine.getStatus() != Timeline.Status.RUNNING) {
                timeLine.play();
            }
            isPause.setValue(Boolean.FALSE);
            return;
        }

        // Create overlay if necessary
        if (pickerOverlay == null) {
            pickerOverlay = new Pane();
            pickerOverlay.setStyle("-fx-background-color: rgba(0,0,0,0.55);");
            pickerOverlay.setPrefSize(attachRoot.getWidth(), attachRoot.getHeight());

            // Create centered white container for buttons
            StackPane centerContainer = new StackPane();
            centerContainer.setPrefWidth(380);
            centerContainer.setPrefHeight(260);
            centerContainer.setLayoutX((attachRoot.getWidth() - centerContainer.getPrefWidth()) / 2.0);
            centerContainer.setLayoutY((attachRoot.getHeight() - centerContainer.getPrefHeight()) / 2.0);

            // White card
            VBox card = new VBox(12);
            card.setPadding(new Insets(14));
            card.setPrefWidth(360);
            card.setStyle("-fx-background-color: white; -fx-background-radius: 8;");
            card.setEffect(new DropShadow(12, Color.web("rgba(0,0,0,0.35)")));

            Text title = new Text("Choose a Tetromino");
            title.setFont(Font.font(18));
            card.getChildren().add(title);

            GridPane grid = new GridPane();
            grid.setHgap(8);
            grid.setVgap(8);

            String[] types = {"I","J","L","O","S","T","Z"};
            int col = 0, row = 0;
            for (String t : types) {
                Button b = new Button(t);
                b.setPrefSize(52, 48);
                b.setStyle("-fx-font-weight:bold; -fx-font-size:16; -fx-background-radius:6;");
                b.setOnAction(evt -> {
                    closeShapePickerPopup();
                    if (gameController != null) {
                        boolean used = gameController.triggerSuperpower("SHAPESHIFT", t);
                        if (used) {
                            try { playPowerFlashAnimation(); } catch (Exception ignored) {}
                            try { startPowerCooldown(); } catch (Exception ignored) {}
                            try { updatePowerButtonState(); } catch (Exception ignored) {}
                        }
                        try { updateCurrentViewData(board.getViewData()); } catch (Exception ignored) {}
                        try { refreshGameBackground(board.getBoardMatrix()); } catch (Exception ignored) {}
                    } else {
                        shapeshiftTo(t);
                    }
                });
                grid.add(b, col, row);
                col++;
                if (col >= 4) { col = 0; row++; }
            }
            card.getChildren().add(grid);

            // Cancel button row
            HBox bottom = new HBox(8);
            bottom.setAlignment(javafx.geometry.Pos.CENTER);
            Button cancel = new Button("Cancel");
            cancel.setPrefWidth(120);
            cancel.setOnAction(e -> closeShapePickerPopup());
            bottom.getChildren().add(cancel);
            card.getChildren().add(bottom);

            centerContainer.getChildren().add(card);
            pickerOverlay.getChildren().add(centerContainer);

            // Resize listeners: keep overlay full-size and center container centered
            attachRoot.widthProperty().addListener((obs, oldV, newV) -> {
                pickerOverlay.setPrefWidth(newV.doubleValue());
                centerContainer.setLayoutX((newV.doubleValue() - centerContainer.getPrefWidth()) / 2.0);
            });
            attachRoot.heightProperty().addListener((obs, oldV, newV) -> {
                pickerOverlay.setPrefHeight(newV.doubleValue());
                centerContainer.setLayoutY((newV.doubleValue() - centerContainer.getPrefHeight()) / 2.0);
            });

            // Key: Escape cancels
            pickerOverlay.setOnKeyPressed(k -> {
                if (k.getCode() == KeyCode.ESCAPE) {
                    closeShapePickerPopup();
                    k.consume();
                }
            });

            // ensure overlay can receive focus
            pickerOverlay.setFocusTraversable(true);
        }

        Pane finalAttach = attachRoot;
        Platform.runLater(() -> {
            if (!finalAttach.getChildren().contains(pickerOverlay)) {
                finalAttach.getChildren().add(pickerOverlay);
                System.out.println("[GuiController] Picker overlay added to: " + finalAttach.getClass().getSimpleName() +
                        " childrenCount=" + finalAttach.getChildren().size());
            } else {
                System.out.println("[GuiController] Picker overlay already present.");
            }
            pickerOverlay.requestFocus();
        });
    }

    /**
     * Close the picker and resume the game.
     */
    private void closeShapePickerPopup() {
        if (!pickerOpen) return;
        pickerOpen = false;

        try {
            if (pickerOverlay != null) {
                Parent parent = pickerOverlay.getParent();
                if (parent instanceof Pane parentPane) {
                    Platform.runLater(() -> {
                        parentPane.getChildren().remove(pickerOverlay);
                        System.out.println("[GuiController] Picker overlay removed from: " + parentPane.getClass().getSimpleName() +
                                " childrenCount=" + parentPane.getChildren().size());
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("[GuiController] closeShapePickerPopup: error removing overlay: " + e.getMessage());
        }

        // Resume timeline and clear paused flag
        if (timeLine != null && timeLine.getStatus() != Timeline.Status.RUNNING) {
            timeLine.play();
        }
        isPause.setValue(Boolean.FALSE);

        if (gamePanel != null) gamePanel.requestFocus();
    }

    /**
     * Small screen flash to indicate a successful power use.
     * Safe to call even if rootPane is null; wrapped in try/catch.
     */
    private void playPowerFlashAnimation() {
        try {
            Rectangle flash = new Rectangle(rootPane.getWidth(), rootPane.getHeight());
            flash.setFill(Color.web("#ffffff"));
            flash.setOpacity(0.0);
            rootPane.getChildren().add(flash);
            Timeline flashTl = new Timeline(
                    new KeyFrame(Duration.ZERO, new javafx.animation.KeyValue(flash.opacityProperty(), 0.0)),
                    new KeyFrame(Duration.millis(80), new javafx.animation.KeyValue(flash.opacityProperty(), 0.25)),
                    new KeyFrame(Duration.millis(220), new javafx.animation.KeyValue(flash.opacityProperty(), 0.0))
            );
            flashTl.setOnFinished(ev -> rootPane.getChildren().remove(flash));
            flashTl.play();
        } catch (Exception ignored) { }
    }

    /**
     * Start a short visual cooldown for the power button / cooldown bar.
     * If powerButton / powerCooldownBar are null (not created), it will still disable the button briefly.
     */
    private void startPowerCooldown() {
        try {
            // If a progress bar exists, animate it. Otherwise use a simple PauseTransition.
            if (powerCooldownBar != null && powerButton != null) {
                powerButton.setDisable(true);
                powerCooldownBar.setProgress(0.0);
                Timeline tl = new Timeline(
                        new KeyFrame(Duration.ZERO, new javafx.animation.KeyValue(powerCooldownBar.progressProperty(), 0.0)),
                        new KeyFrame(Duration.millis(POWER_COOLDOWN_MS), new javafx.animation.KeyValue(powerCooldownBar.progressProperty(), 1.0))
                );
                tl.setOnFinished(e -> {
                    updatePowerButtonState();
                    powerCooldownBar.setProgress(0.0);
                });
                powerCooldownTimeline = tl;
                tl.play();
            } else if (powerButton != null) {
                powerButton.setDisable(true);
                javafx.animation.PauseTransition p = new javafx.animation.PauseTransition(Duration.millis(POWER_COOLDOWN_MS));
                p.setOnFinished(e -> {
                    try { powerButton.setDisable(false); } catch (Exception ignored) {}
                });
                p.play();
            }
        } catch (Exception ignored) {}
    }

    /**
     * Update the GUI state of the power button. Simple safe implementation:
     * - If gameController exists and powerButton is not null, we enable/disable the button conservatively.
     * - This is lightweight: GameController itself enforces availability when attempting the power.
     */
    private void updatePowerButtonState() {
        try {
            if (powerButton == null) return;
            if (gameController == null) {
                powerButton.setDisable(false);
                return;
            }
            try {
                java.lang.reflect.Method m = gameController.getClass().getMethod("getRemainingSpawns");
                Object val = m.invoke(gameController);
                if (val instanceof Integer) {
                    int remaining = (Integer) val;
                    powerButton.setDisable(remaining <= 0);
                    updateSpawnLabel(remaining);
                    return;
                }
            } catch (NoSuchMethodException nsme) {
            }
            powerButton.setDisable(false);
        } catch (Exception ignored) {}
    }

    /**
     * Show a small textual notification for the player.
     */
    public void showMessage(String message) {
        if (message == null || message.isEmpty()) return;
        NotificationPanel np = new NotificationPanel(message);
        groupNotification.getChildren().add(np);
        np.showScore(groupNotification.getChildren());
    }

    /**
     * Starts a new game with the specified mode.
     * Creates the board, controller, and initializes the timeline for auto-fall.
     */
    public void startNewGame(String mode) {
        this.gameMode = mode;

        // --- Create Board & Controller ---
        // Standard Tetris board: 10 columns x 20 rows
        SimpleBoard board = new SimpleBoard(10, 20);
        GameController controller = new GameController(this);

        this.board = board;
        this.gameController = controller;
        this.eventListener = controller;

        // --- Reset UI ---
        gamePanel.getChildren().clear();
        brickPanel.getChildren().clear();
        preview1.getChildren().clear();
        preview2.getChildren().clear();
        preview3.getChildren().clear();
        scoreLabel.setText("0");

        // Initialize first brick
        controller.createNewGame(); // controller internally uses the board

        // --- Start timeline for auto-fall ---
        if (timeLine != null) timeLine.stop(); // stop previous timeline if any

        int speed = mode.equalsIgnoreCase("HARD") ? 300 : 500; // HARD=300ms, EASY=500ms
        timeLine = new Timeline(new KeyFrame(
                Duration.millis(speed),
                e -> moveDown(new MoveEvent(EventType.DOWN, EventSource.THREAD))
        ));
        timeLine.setCycleCount(Timeline.INDEFINITE);
        timeLine.play();

        // Start background music
        musicDirectory.playBackgroundMusic();

        isPause.setValue(false);
        isGameOver.setValue(false);

        // --- Optional: refresh previews/ghost ---
        refreshGhostFromCurrentViewData();
        initUpcomingPreviews(board.getUpcomingViewDataList());
    }

    /**
     * Show a floating score notification (e.g. "+300") using the same NotificationPanel UI.
     */
    public void showScoreNotification(int points) {
        if (points <= 0) return; // nothing to show
        NotificationPanel notificationPanel = new NotificationPanel("+" + points);
        groupNotification.getChildren().add(notificationPanel);
        notificationPanel.showScore(groupNotification.getChildren());
    }

    /**
     * Initializes the game view with the board matrix and first brick.
     * Creates rectangle grids for the board and active brick.
     * Starts the auto-fall timeline.
     *
     * @param boardMatrix The game board state
     * @param brick The first brick's view data
     */
    public void initGameView(int[][] boardMatrix, ViewData brick) {
        displayMatrix = new Rectangle[boardMatrix.length][boardMatrix[0].length];
        for (int i = 2; i < boardMatrix.length; i++) {
            for (int j = 0; j < boardMatrix[i].length; j++) {
                Rectangle rectangle = new Rectangle(BRICK_SIZE, BRICK_SIZE);
                rectangle.setFill(Color.TRANSPARENT);
                displayMatrix[i][j] = rectangle;
                gamePanel.add(rectangle, j, i - 2);
                double xPos = brick.getxPosition() * (BRICK_SIZE + 1) + 10;
                double yPos = (brick.getyPosition() - 2) * (BRICK_SIZE + 1) + 10;

                brickPanel.setTranslateX(xPos);
                brickPanel.setTranslateY(yPos);

            }
        }

        rectangles = new Rectangle[brick.getBrickData().length][brick.getBrickData()[0].length];
        for (int i = 0; i < brick.getBrickData().length; i++) {
            for (int j = 0; j < brick.getBrickData()[i].length; j++) {
                Rectangle rectangle = new Rectangle(BRICK_SIZE, BRICK_SIZE);
                rectangle.setFill(getFillColor(brick.getBrickData()[i][j]));
                rectangles[i][j] = rectangle;
                brickPanel.add(rectangle, j, i);
            }
        }

        brickPanel.setTranslateX(brick.getxPosition() * (BRICK_SIZE + 1));
        brickPanel.setTranslateY((brick.getyPosition() - 2) * (BRICK_SIZE + 1));  // ← SUBTRACT 2!


        timeLine = new Timeline(new KeyFrame(
                Duration.millis(400),
                ae -> moveDown(new MoveEvent(EventType.DOWN, EventSource.THREAD))
        ));
        timeLine.setCycleCount(Timeline.INDEFINITE);
        timeLine.play();

        // Ensure initial flags
        isPause.setValue(Boolean.FALSE);
        isGameOver.setValue(Boolean.FALSE);

        // draw initial ghost
        refreshGhostFromCurrentViewData();
    }

    private Paint getFillColor(int i) {
        Color[] pastelColors = {
                Color.TRANSPARENT,                   // 0
                Color.rgb(255, 128, 128),  // Coral pink
                Color.rgb(255, 182, 193),  // Pastel Red (Light Pink)
                Color.rgb(255, 179, 128),  // Peach
                Color.rgb(222, 184, 135),  // Pastel Burlywood
                Color.rgb(255, 224, 192),  // Cream
                Color.rgb(173, 216, 230),  // Light sky blue
                Color.rgb(193, 175, 255),
        };

        if (i >= 0 && i < pastelColors.length) {
            return pastelColors[i];
        } else {
            return Color.WHITE; // default
        }
    }

    /**
     * Sets the game mode (EASY or HARD).
     *
     * @param mode Game mode string
     */
    public void setGameMode(String mode) {
        this.gameMode = mode;
        System.out.println("Game mode set to: " + mode);
    }

    /**
     * Refreshes the visual position and appearance of the active brick.
     * Also updates the ghost piece position.
     *
     * @param brick ViewData containing brick shape and position
     */
    public void refreshBrick(ViewData brick) {
        if (isPause.getValue() == Boolean.FALSE) {
            for (int i = 0; i < brick.getBrickData().length; i++) {
                for (int j = 0; j < brick.getBrickData()[i].length; j++) {
                    setRectangleData(brick.getBrickData()[i][j], rectangles[i][j]);
                }
            }

            // Account for gamePanel padding (10px) + gap (1px)
            double xPos = brick.getxPosition() * (BRICK_SIZE + 1) + 10;
            double yPos = (brick.getyPosition() - 2) * (BRICK_SIZE + 1) + 10;

            brickPanel.setTranslateX(xPos);
            brickPanel.setTranslateY(yPos);

            // draw initial ghost
            refreshGhostFromCurrentViewData();
        }
    }

    /**
     * Refreshes the background board display with locked bricks.
     * Also updates ghost piece.
     *
     * @param board 2D array of board state
     */
    public void refreshGameBackground(int[][] board) {
        for (int i = 2; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                setRectangleData(board[i][j], displayMatrix[i][j]);
            }
        }
        refreshGhostFromCurrentViewData();
    }

    /**
     * Public wrapper so external controllers can request a refresh of the active brick + ghost.
     * This calls the private refreshBrick(ViewData) internally.
     */
    public void updateCurrentViewData(ViewData viewData) {
        refreshBrick(viewData);
    }

    /**
     * Sets the visual appearance of a rectangle cell.
     *
     * @param color Color code for the cell
     * @param rectangle Rectangle to update
     */
    private void setRectangleData(int color, Rectangle rectangle) {
        rectangle.setFill(getFillColor(color));
        rectangle.setArcHeight(9);
        rectangle.setArcWidth(9);
    }

    /**
     * Handles downward movement of the brick (automatic or user-triggered).
     *
     * @param event Move event containing source information
     */
    private void moveDown(MoveEvent event) {
        if (isPause.getValue() == Boolean.FALSE) {
            DownData downData = eventListener.onDownEvent(event);
            refreshBrick(downData.getViewData());
            checkAndShowLevel2Button();
        }
        gamePanel.requestFocus();
    }

    /**
     * Sets the event listener (typically the GameController).
     *
     * @param eventListener The input event listener
     */
    public void setEventListener(InputEventListener eventListener) {
        this.eventListener = eventListener;
        if (eventListener instanceof GameController gc) {
            this.gameController = gc;
            try {
                this.board = gc.getBoard();
            } catch (Exception ignored) {
                this.board = null;
            }
        }
    }

    /**
     * Binds the score label to the score property for auto-updates.
     *
     * @param score IntegerProperty representing the score
     */
    public void bindScore(IntegerProperty score) {
        scoreLabel.textProperty().bind(score.asString());
    }

    /**
     * Handles game over state.
     * Stops timeline, shows game over panel, and starts countdown to home.
     */
    public void gameOver() {
        // stop timeline and mark game over
        if (timeLine != null) timeLine.stop();
        gameOverPanel.setVisible(true);
        isGameOver.setValue(Boolean.TRUE);
        // clear ghost on game over
        clearGhost();

        // 10-second countdown to home page
        show5SecondCountdown();
    }

    /**
     * Show Play Again / Main Menu popup, then handle countdown if going home
     */
    private void show5SecondCountdown() {
        // Wait 2 seconds after game over before showing options
        javafx.animation.PauseTransition initialDelay = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(2));

        initialDelay.setOnFinished(e -> {
            showPlayAgainOrHomePopup();
        });

        initialDelay.play();
    }

    /**
     * NEW! Show Play Again or Main Menu choice popup
     */
    private void showPlayAgainOrHomePopup() {
        // Create overlay with semi-transparent background
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.85);");

        VBox popupContainer = new VBox(30);
        popupContainer.setMaxWidth(500);
        popupContainer.setMaxHeight(250);
        popupContainer.setAlignment(javafx.geometry.Pos.CENTER);
        popupContainer.setPadding(new javafx.geometry.Insets(50));
        popupContainer.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #1a1a2e, #16213e);" +
                        "-fx-background-radius: 15;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.9), 30, 0, 0, 0);" +
                        "-fx-border-color: #4a5568;" +
                        "-fx-border-width: 3;" +
                        "-fx-border-radius: 15;"
        );

        // Title Text
        javafx.scene.text.Text titleText = new javafx.scene.text.Text("What's Next?");
        titleText.setStyle(
                "-fx-font-size: 36px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-fill: linear-gradient(to right, #FFD700, #FFA500);" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 10, 0, 0, 3);"
        );

        // Button Container
        javafx.scene.layout.HBox buttonBox = new javafx.scene.layout.HBox(25);
        buttonBox.setAlignment(javafx.geometry.Pos.CENTER);

        // PLAY AGAIN Button
        javafx.scene.control.Button playAgainButton = new javafx.scene.control.Button("PLAY AGAIN");
        playAgainButton.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #4CAF50, #45a049);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 15 35;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 15, 0, 0, 5);"
        );
        playAgainButton.setOnMouseEntered(ev -> playAgainButton.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #5CBF60, #50b555);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 15 35;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(76,175,80,0.8), 20, 0, 0, 5);" +
                        "-fx-scale-x: 1.05;" +
                        "-fx-scale-y: 1.05;"
        ));
        playAgainButton.setOnMouseExited(ev -> playAgainButton.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #4CAF50, #45a049);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 15 35;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 15, 0, 0, 5);"
        ));
        playAgainButton.setOnAction(event -> {
            musicDirectory.playClickSound();
            rootPane.getChildren().remove(overlay);
            newGame(null); // Restart the current level!
        });

        // MAIN MENU Button
        javafx.scene.control.Button mainMenuButton = new javafx.scene.control.Button("MAIN MENU");
        mainMenuButton.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #e94560, #d63651);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 15 35;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 15, 0, 0, 5);"
        );
        mainMenuButton.setOnMouseEntered(ev -> mainMenuButton.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #ff5470, #e94560);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 15 35;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(233,69,96,0.8), 20, 0, 0, 5);" +
                        "-fx-scale-x: 1.05;" +
                        "-fx-scale-y: 1.05;"
        ));
        mainMenuButton.setOnMouseExited(ev -> mainMenuButton.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #e94560, #d63651);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 15 35;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 15, 0, 0, 5);"
        ));
        mainMenuButton.setOnAction(event -> {
            musicDirectory.playClickSound();
            rootPane.getChildren().remove(overlay);
            startCountdownToHome();
        });

        buttonBox.getChildren().addAll(playAgainButton, mainMenuButton);
        popupContainer.getChildren().addAll(titleText, buttonBox);
        overlay.getChildren().add(popupContainer);
        rootPane.getChildren().add(overlay);
    }

    /**
     * FANCY! Countdown to home page
     */
    private void startCountdownToHome() {
        // Create overlay
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        VBox popupContainer = new VBox(30);
        popupContainer.setMaxWidth(500);
        popupContainer.setAlignment(javafx.geometry.Pos.CENTER);
        popupContainer.setPadding(new javafx.geometry.Insets(60));
        popupContainer.setStyle("-fx-background-color: transparent;");

        javafx.scene.text.Text countdownText = new javafx.scene.text.Text("5");
        countdownText.setStyle(
                "-fx-font-size: 140px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-fill: linear-gradient(to bottom, #FFD700, #FFA500);" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.9), 25, 0, 0, 8);"
        );

        popupContainer.getChildren().add(countdownText);
        overlay.getChildren().add(popupContainer);
        rootPane.getChildren().add(overlay);

        // Countdown from 5 to 1
        final int[] countdown = {5};
        Timeline countdownTimeline = new Timeline(
                new KeyFrame(javafx.util.Duration.seconds(1), event -> {
                    countdown[0]--;
                    if (countdown[0] > 0) {
                        countdownText.setText(String.valueOf(countdown[0]));
                        // Pulse effect
                        javafx.animation.ScaleTransition scale = new javafx.animation.ScaleTransition(
                                javafx.util.Duration.millis(300), countdownText
                        );
                        scale.setToX(1.2);
                        scale.setToY(1.2);
                        scale.setAutoReverse(true);
                        scale.setCycleCount(2);
                        scale.play();
                    } else {
                        rootPane.getChildren().remove(overlay);
                        showFancyReturningHomeMessage();
                    }
                })
        );
        countdownTimeline.setCycleCount(5);
        countdownTimeline.play();
    }

    /**
     * SUPER FANCY! Final "Returning to Home" message
     */
    private void showFancyReturningHomeMessage() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.92);");

        VBox container = new VBox(25);
        container.setMaxWidth(550);
        container.setMaxHeight(250);
        container.setAlignment(javafx.geometry.Pos.CENTER);
        container.setPadding(new javafx.geometry.Insets(60));
        container.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #1a1a2e, #16213e, #0f3460);" +
                        "-fx-background-radius: 20;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.9), 40, 0, 0, 0);" +
                        "-fx-border-color: linear-gradient(to right, #FFD700, #FFA500);" +
                        "-fx-border-width: 4;" +
                        "-fx-border-radius: 20;"
        );

        // Icon/Emoji
        javafx.scene.text.Text iconText = new javafx.scene.text.Text("🏠");
        iconText.setStyle("-fx-font-size: 80px;");

        // Main message
        javafx.scene.text.Text messageText = new javafx.scene.text.Text("Returning to Home Page");
        messageText.setStyle(
                "-fx-font-size: 32px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-fill: linear-gradient(to right, #FFD700, #FFA500, #FFD700);" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 15, 0, 0, 4);"
        );

        // Animated dots
        javafx.scene.text.Text dotsText = new javafx.scene.text.Text("...");
        dotsText.setStyle(
                "-fx-font-size: 32px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-fill: #FFA500;"
        );

        // Animate the dots
        Timeline dotsAnimation = new Timeline(
                new KeyFrame(javafx.util.Duration.seconds(0.5), e -> dotsText.setText(".")),
                new KeyFrame(javafx.util.Duration.seconds(1.0), e -> dotsText.setText("..")),
                new KeyFrame(javafx.util.Duration.seconds(1.5), e -> dotsText.setText("..."))
        );
        dotsAnimation.setCycleCount(Timeline.INDEFINITE);
        dotsAnimation.play();

        container.getChildren().addAll(iconText, messageText, dotsText);
        overlay.getChildren().add(container);
        rootPane.getChildren().add(overlay);

        // Redirect after 2 seconds
        javafx.animation.PauseTransition redirect = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(2));
        redirect.setOnFinished(redirectEvent -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/HomePage.fxml"));
                Parent homeRoot = loader.load();
                Stage stage = (Stage) rootPane.getScene().getWindow();
                Scene homeScene = new Scene(homeRoot, 800, 900);
                stage.setScene(homeScene);

                // enforce fullscreen for the new scene
                FullScreenHelper.applyFullScreen(stage);

                stage.show();
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });
        redirect.play();
    }

    /**
     * Starts a new game, resetting board and restarting timeline.
     *
     * @param actionEvent Action event (can be null)
     */
    public void newGame(ActionEvent actionEvent) {
        timeLine.stop();
        gameOverPanel.setVisible(false);
        eventListener.createNewGame();
        eventListener.createNewGame(); // reset spawn count
        gamePanel.requestFocus();
        timeLine.play();
        isPause.setValue(Boolean.FALSE);
        isGameOver.setValue(Boolean.FALSE);
        // restore opacities
        setVisualPaused(false);
        // refresh visuals including ghost
        refreshGhostFromCurrentViewData();
    }

    /**
     * Toggle pause/resume from a button or key press.
     * You can wire a Button in FXML to call pauseGame(ActionEvent) which calls this method.
     */
    public void pauseGame(ActionEvent actionEvent) {
        togglePause();
        gamePanel.requestFocus();
    }

    /**
     * Toggle (pause if running, resume if paused)
     */
    public void togglePause() {
        // if game over, don't allow resume
        if (isGameOver.getValue() == Boolean.TRUE) return;

        boolean currentlyPaused = isPause.getValue() == Boolean.TRUE;
        if (currentlyPaused) {
            resume();
        } else {
            pause();
        }
    }

    /**
     * Pauses the game, stops timeline, and shows pause notification.
     */
    public void pause() {
        if (timeLine != null && timeLine.getStatus() == Timeline.Status.RUNNING) {
            timeLine.pause();
        }
        isPause.setValue(Boolean.TRUE);
        setVisualPaused(true);
        // optional: show a small textual notification in the group
        NotificationPanel np = new NotificationPanel("Paused");
        groupNotification.getChildren().add(np);
        np.showScore(groupNotification.getChildren());
        // hide ghost while paused
        clearGhost();
    }

    /**
     * Resumes the game, restarts timeline, and shows resume notification.
     */
    public void resume() {
        if (timeLine != null && timeLine.getStatus() != Timeline.Status.RUNNING) {
            timeLine.play();
        }
        isPause.setValue(Boolean.FALSE);
        setVisualPaused(false);
        // optional: show a quick "Resumed" notification
        NotificationPanel np = new NotificationPanel("Resumed");
        groupNotification.getChildren().add(np);
        np.showScore(groupNotification.getChildren());
        // redraw ghost on resume
        refreshGhostFromCurrentViewData();
    }

    /**
     * Small visual cue: dim the panels while paused so players see an overlay effect.
     */
    private void setVisualPaused(boolean paused) {
        if (paused) {
            brickPanel.setOpacity(0.5);
            gamePanel.setOpacity(0.6);
        } else {
            brickPanel.setOpacity(1.0);
            gamePanel.setOpacity(1.0);
        }
    }

    /**
     * Initializes the three upcoming brick preview panels.
     *
     * @param upcoming List of ViewData for upcoming bricks
     */
    public void initUpcomingPreviews(List<ViewData> upcoming) {
        updatePreviewGrid(preview1, upcoming.size() > 0 ? upcoming.get(0) : null);
        updatePreviewGrid(preview2, upcoming.size() > 1 ? upcoming.get(1) : null);
        updatePreviewGrid(preview3, upcoming.size() > 2 ? upcoming.get(2) : null);
    }

    /**
     * Updates a single preview grid with brick data.
     *
     * @param previewGrid The GridPane to update
     * @param brick ViewData for the brick (null clears preview)
     */
    private void updatePreviewGrid(GridPane previewGrid, ViewData brick) {
        previewGrid.getChildren().clear();
        if (brick == null) return;

        int[][] data = brick.getBrickData();
        int cellSize = BRICK_SIZE / PREVIEW_SCALE;

        for (int i = 0; i < data.length; i++) {
            for (int j = 0; j < data[i].length; j++) {
                Rectangle r = new Rectangle(cellSize, cellSize);
                r.setFill(getFillColor(data[i][j]));
                r.setArcHeight(9);
                r.setArcWidth(9);
                previewGrid.add(r, j, i);
            }
        }
    }

    /**
     * Refreshes the ghost piece display from ViewData.
     *
     * @param brick ViewData for the active brick
     */
    private void refreshGhostFromViewData(ViewData brick) {
        clearGhost(); // remove old ghost

        if (brick == null || isPause.getValue() || isGameOver.getValue() || !ghostEnabled) {
            return; // don't draw
        }

        int ghostY = -1;
        if (eventListener instanceof GameController) {
            ghostY = ((GameController) eventListener).computeGhostY();
        } else {
            return;
        }

        int baseX = brick.getxPosition();
        int[][] data = brick.getBrickData();

        for (int i = 0; i < data.length; i++) {
            for (int j = 0; j < data[i].length; j++) {
                if (data[i][j] != 0) {
                    Rectangle rect = new Rectangle(BRICK_SIZE, BRICK_SIZE);
                    rect.setFill(Color.rgb(150, 150, 150, 0.85)); // translucent ghost
                    rect.setArcWidth(9);
                    rect.setArcHeight(9);

                    // Add ghost to gamePanel
                    gamePanel.add(rect, baseX + j, ghostY + i - 2);
                    ghostRects.add(rect);
                }
            }
        }
    }

    /**
     * Clears old ghost rectangles.
     */
    private void clearGhost() {
        if (ghostRects.isEmpty()) return;
        for (Rectangle r : ghostRects) {
            gamePanel.getChildren().remove(r); // use gamePanel, not gamePane1
        }
        ghostRects.clear();
    }

    /**
     * Refresh ghost using current board ViewData.
     */
    private void refreshGhostFromCurrentViewData() {
        if (eventListener instanceof GameController) {
            ViewData current = ((GameController) eventListener).getBoardViewData();
            if (current != null) refreshGhostFromViewData(current);
        }
    }

    /**
     * Convenience method to shapeshift to specified tetromino letter: "I","J","L","O","S","T","Z".
     * Shows a message on failure/success and refreshes GUI view data.
     */
    public void shapeshiftTo(String type) {
        if (type == null) return;
        com.comp2042.logic.bricks.Brick newShape = switch (type.trim().toUpperCase()) {
            case "I" -> new com.comp2042.logic.bricks.IBrick();
            case "J" -> new com.comp2042.logic.bricks.JBrick();
            case "L" -> new com.comp2042.logic.bricks.LBrick();
            case "O" -> new com.comp2042.logic.bricks.OBrick();
            case "S" -> new com.comp2042.logic.bricks.SBrick();
            case "T" -> new com.comp2042.logic.bricks.TBrick();
            case "Z" -> new com.comp2042.logic.bricks.ZBrick();
            default -> null;
        };

        if (newShape == null) {
            this.showMessage("Unknown shape: " + type);
            return;
        }

        if (board instanceof SimpleBoard) {
            boolean ok = ((SimpleBoard) board).shapeshiftTo(newShape);
            if (!ok) {
                this.showMessage("Shape shift blocked!");
            } else {
                this.updateCurrentViewData(board.getViewData());
                this.refreshGameBackground(board.getBoardMatrix());
                this.showMessage("Shapeshifted to " + type.toUpperCase());
            }
        }
    }

    /**
     * Checks if score threshold reached and shows Level 2 button if so.
     */
    public void checkAndShowLevel2Button() {
        if (board instanceof SimpleBoard sb) {
            int currentScore = sb.getScore().scoreProperty().get();
            boolean unlocked = sb.isLevel2Unlocked();

            // Show button when unlocked and button doesn't exist yet
            if (unlocked && level2Button == null) {
                showLevel2ReadyButton();
            }
        }
    }

    /**
     * Shows the "UPGRADED LEVEL 2" button and pauses game.
     */
    private void showLevel2ReadyButton() {
        if (level2Button != null) return;

        // Pause the game
        if (timeLine != null) timeLine.pause();
        isPause.setValue(Boolean.TRUE);
        // Play upgrade sound
        musicDirectory.playUpgradeLevel();
        // Create the button
        level2Button = new Button("UPGRADED LEVEL 2");
        level2Button.setStyle(
                "-fx-font-size: 24px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-background-color: #FF6B6B; " +
                        "-fx-text-fill: white; " +
                        "-fx-padding: 20 40; " +
                        "-fx-background-radius: 10; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 15, 0, 0, 3);"
        );

        level2Button.setOnAction(e -> {
            musicDirectory.playClickSound();
            transitionToLevel2();
        });

        if (rootPane != null) {
            StackPane.setAlignment(level2Button, javafx.geometry.Pos.CENTER);
            rootPane.getChildren().add(level2Button);
        }
    }

    /**
     * Transitions to Level 2 by loading SpeedDemonLayout.fxml.
     */
    public void transitionToLevel2() {
        System.out.println("[GuiController] Transitioning to Level 2!");

        if (level2Button != null && rootPane != null) {
            rootPane.getChildren().remove(level2Button);
            level2Button = null;
        }


        try {
            // Load Level 2 FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/SpeedDemonLayout.fxml"));
            Parent root = loader.load();

            Level2GuiController level2Controller = loader.getController();

            // Create a new scene
            Scene scene = new Scene(root);

            // Replace the current stage's scene
            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showMessage("Failed to load Level 2!");
        }
    }


    /**
     * Show quit confirmation popup during gameplay
     */
    public void showQuitPopup() {
        // Pause the game
        if (timeLine != null && timeLine.getStatus() == Timeline.Status.RUNNING) {
            timeLine.pause();
        }
        isPause.setValue(Boolean.TRUE);

        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.7);");

        VBox popupContainer = new VBox(30);
        popupContainer.setMaxWidth(450);
        popupContainer.setMaxHeight(250);
        popupContainer.setAlignment(javafx.geometry.Pos.CENTER);
        popupContainer.setPadding(new javafx.geometry.Insets(40));
        popupContainer.setStyle("-fx-background-color: #1a1a2e; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 20, 0, 0, 0);");

        javafx.scene.text.Text questionText = new javafx.scene.text.Text("Do you want to quit?");
        questionText.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-fill: white;");

        javafx.scene.layout.HBox buttonBox = new javafx.scene.layout.HBox(20);
        buttonBox.setAlignment(javafx.geometry.Pos.CENTER);

        javafx.scene.control.Button quitButton = new javafx.scene.control.Button("QUIT");
        quitButton.setStyle("""
        -fx-background-color: #e94560;
        -fx-text-fill: white;
        -fx-font-size: 16px;
        -fx-font-weight: bold;
        -fx-padding: 12 40;
        -fx-cursor: hand;
        -fx-background-radius: 8;
        """);
        quitButton.setOnAction(event -> {
            musicDirectory.playClickSound();
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/HomePage.fxml"));
                Parent homeRoot = loader.load();
                Stage stage = (Stage) rootPane.getScene().getWindow();
                Scene homeScene = new Scene(homeRoot, 800, 900);
                stage.setScene(homeScene);

                // enforce fullscreen for the new scene
                FullScreenHelper.applyFullScreen(stage);
                stage.show();

            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });

        javafx.scene.control.Button stayButton = new javafx.scene.control.Button("STAY");
        stayButton.setStyle("""
        -fx-background-color: #4CAF50;
        -fx-text-fill: white;
        -fx-font-size: 16px;
        -fx-font-weight: bold;
        -fx-padding: 12 40;
        -fx-cursor: hand;
        -fx-background-radius: 8;
        """);
        stayButton.setOnAction(event -> {
            musicDirectory.playClickSound();
            rootPane.getChildren().remove(overlay);
            if (timeLine != null) timeLine.play();
            isPause.setValue(Boolean.FALSE);
        });

        buttonBox.getChildren().addAll(quitButton, stayButton);
        popupContainer.getChildren().addAll(questionText, buttonBox);

        overlay.getChildren().add(popupContainer);
        rootPane.getChildren().add(overlay);
    }
}

