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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import java.util.ArrayList;
import javafx.scene.text.Font;
import javafx.util.Duration;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * GUI Controller for Level 4 (Bomb Mode).
 */
public class Level4GuiController implements Initializable {

    /**
     * Features bomb blocks that explode in 3x3 areas and 5-minute time limit.
     */
    public Level4GuiController() {
    }

    private MusicDirectory musicDirectory = MusicDirectory.getInstance();
    private static final int BRICK_SIZE = 32;
    private static final int PREVIEW_SCALE = 1;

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
    private Label timerLabel;

    private BombController gameController;
    private Board board;
    private Rectangle[][] displayMatrix;
    private InputEventListener eventListener;
    private Rectangle[][] rectangles;
    private Timeline timeLine;
    private final BooleanProperty isPause = new SimpleBooleanProperty();
    private final BooleanProperty isGameOver = new SimpleBooleanProperty();
    private final ArrayList<Rectangle> ghostRects = new ArrayList<>();
    private boolean ghostEnabled = true;
    private boolean viewInitialized = false;
    // Level 4: Speed 200ms (same as Level 2), with 5 MINUTE TIMER!
    private static final int LEVEL4_SPEED = 200;
    private static final int TIME_LIMIT_SECONDS = 300; // 5 minutes = 300 seconds
    private int remainingSeconds = TIME_LIMIT_SECONDS;
    private Timeline timerTimeline;

    private Button level5Button = null;

    /**
     * Initializes Level 4 GUI.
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
             * P: Pause/Resume, G: Toggle ghost,
             * SHIFT: Hard drop, Arrow keys/WASD: Movement/Rotation, N: New game
             *
             * @param keyEvent The key press event
             */
            @Override
            public void handle(KeyEvent keyEvent) {
                if (keyEvent.getCode() == KeyCode.P) {
                    togglePause();
                    keyEvent.consume();
                    return;
                }
                if (keyEvent.getCode() == KeyCode.G) {
                    ghostEnabled = !ghostEnabled;
                    refreshGhostFromCurrentViewData();
                    keyEvent.consume();
                    return;
                }

                if (isPause.getValue() == Boolean.FALSE && isGameOver.getValue() == Boolean.FALSE) {
                    if (keyEvent.getCode() == KeyCode.SHIFT) {
                        System.out.println("[Level4GuiController] SHIFT pressed - hard drop");
                        if (eventListener instanceof BombController controller) {
                            controller.hardDrop();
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

        Platform.runLater(() -> {
            startLevel4Game();
        });
    }

    /**
     * Starts Level 4 Bomb Tetris game.
     */
    public void startLevel4Game() {
        System.out.println("[Level4] Starting BOMB TETRIS game...");

        viewInitialized = false;

        gamePanel.getChildren().clear();
        brickPanel.getChildren().clear();
        preview1.getChildren().clear();
        preview2.getChildren().clear();
        preview3.getChildren().clear();
        ghostRects.clear();

        BombController controller = new BombController(this);

        this.gameController = controller;
        this.eventListener = controller;
        this.board = controller.getBoard();

        if (timeLine != null) {
            timeLine.stop();
        }

        timeLine = new Timeline(new KeyFrame(
                Duration.millis(LEVEL4_SPEED),
                e -> moveDown(new MoveEvent(EventType.DOWN, EventSource.THREAD))
        ));
        timeLine.setCycleCount(Timeline.INDEFINITE);
        timeLine.play();

        // Start background music
        musicDirectory.playBackgroundMusic();

        // Start the 5-minute countdown timer!
        startTimer();

        isPause.setValue(false);
        isGameOver.setValue(false);

        System.out.println("[Level4] BOMB TETRIS started successfully! 5 minutes on the clock! ⏰💣");
    }

    /**
     * START THE 5-MINUTE COUNTDOWN TIMER
     */
    private void startTimer() {
        remainingSeconds = TIME_LIMIT_SECONDS;
        updateTimerDisplay();

        if (timerTimeline != null) {
            timerTimeline.stop();
        }

        timerTimeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (!isPause.getValue() && !isGameOver.getValue()) {
                remainingSeconds--;
                updateTimerDisplay();

                // Check if time's up!
                if (remainingSeconds <= 0) {
                    timeUp();
                }

                // Warning at 30 seconds!
                if (remainingSeconds == 30) {
                    showMessage("30 SECONDS LEFT!");
                }
            }
        }));
        timerTimeline.setCycleCount(Timeline.INDEFINITE);
        timerTimeline.play();
    }

    /**
     * Update the timer label display
     */
    private void updateTimerDisplay() {
        if (timerLabel != null) {
            int minutes = remainingSeconds / 60;
            int seconds = remainingSeconds % 60;
            String timeText = String.format("%d:%02d", minutes, seconds);
            timerLabel.setText(timeText);

            if (remainingSeconds <= 30) {
                timerLabel.setTextFill(Color.RED);
            } else if (remainingSeconds <= 60) {
                timerLabel.setTextFill(Color.ORANGE);
            } else {
                timerLabel.setTextFill(Color.WHITE);
            }
        }
    }

    /**
     * TIME'S UP! Game over!
     */
    private void timeUp() {
        if (timerTimeline != null) timerTimeline.stop();
        if (timeLine != null) timeLine.stop();

        showMessage("⏰ TIME'S UP!");
        showMessage("Failed to reach 10,000!");

        gameOver();
    }

    /**
     * Shows score notification (special for bombs).
     *
     * @param points Score points
     */
    public void showScoreNotification(int points) {
        if (points <= 0) return;

        // Special notification for bomb bonus!
        if (points >= 500) {
            NotificationPanel bombNotif = new NotificationPanel("💣 BOMB! +" + points);
            groupNotification.getChildren().add(bombNotif);
            bombNotif.showScore(groupNotification.getChildren());
        } else {
            NotificationPanel notificationPanel = new NotificationPanel("+" + points);
            groupNotification.getChildren().add(notificationPanel);
            notificationPanel.showScore(groupNotification.getChildren());
        }
    }

    /**
     * Initializes game view.
     *
     * @param boardMatrix Board state
     * @param brick First brick
     */
    public void initGameView(int[][] boardMatrix, ViewData brick) {
        if (viewInitialized) {
            System.out.println("[Level4] initGameView called but view already initialized - skipping!");
            return;
        }

        System.out.println("[Level4] Initializing game view...");

        gamePanel.getChildren().clear();
        brickPanel.getChildren().clear();

        displayMatrix = new Rectangle[boardMatrix.length][boardMatrix[0].length];
        for (int i = 2; i < boardMatrix.length; i++) {
            for (int j = 0; j < boardMatrix[i].length; j++) {
                Rectangle rectangle = new Rectangle(BRICK_SIZE, BRICK_SIZE);
                rectangle.setFill(Color.TRANSPARENT);
                displayMatrix[i][j] = rectangle;
                gamePanel.add(rectangle, j, i - 2);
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

        double xPos = brick.getxPosition() * (BRICK_SIZE + 1) + 10;
        double yPos = (brick.getyPosition() - 2) * (BRICK_SIZE + 1) + 10;
        brickPanel.setTranslateX(xPos);
        brickPanel.setTranslateY(yPos);

        isPause.setValue(Boolean.FALSE);
        isGameOver.setValue(Boolean.FALSE);

        refreshGhostFromCurrentViewData();

        viewInitialized = true;
        System.out.println("[Level4] Game view initialized successfully!");
    }

    /**
     * COLOR 8 = RED BOMB!
     */
    private Paint getFillColor(int i) {
        Color[] colors = {
                Color.TRANSPARENT,                   // 0
                Color.rgb(255, 128, 128),           // 1
                Color.rgb(255, 182, 193),           // 2
                Color.rgb(255, 179, 128),           // 3
                Color.rgb(222, 184, 135),           // 4
                Color.rgb(255, 224, 192),           // 5
                Color.rgb(173, 216, 230),           // 6
                Color.rgb(193, 175, 255),           // 7
                Color.rgb(255, 0, 0)                // 8 = RED BOMB!
        };

        if (i >= 0 && i < colors.length) {
            return colors[i];
        } else {
            return Color.WHITE;
        }
    }

    /**
     * Refreshes active brick.
     *
     * @param brick Brick data
     */
    public void refreshBrick(ViewData brick) {
        if (isPause.getValue() == Boolean.FALSE) {
            for (int i = 0; i < brick.getBrickData().length; i++) {
                for (int j = 0; j < brick.getBrickData()[i].length; j++) {
                    setRectangleData(brick.getBrickData()[i][j], rectangles[i][j]);
                }
            }

            double xPos = brick.getxPosition() * (BRICK_SIZE + 1) + 10;
            double yPos = (brick.getyPosition() - 2) * (BRICK_SIZE + 1) + 10;

            brickPanel.setTranslateX(xPos);
            brickPanel.setTranslateY(yPos);

            refreshGhostFromCurrentViewData();
        }
    }

    /**
     * Refreshes background board.
     *
     * @param board Board state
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
     * Refreshes background board.
     *
     */
    public void updateCurrentViewData(ViewData viewData) {
        refreshBrick(viewData);
    }

    private void setRectangleData(int color, Rectangle rectangle) {
        rectangle.setFill(getFillColor(color));
        rectangle.setArcHeight(9);
        rectangle.setArcWidth(9);
    }

    private void moveDown(MoveEvent event) {
        if (isPause.getValue() == Boolean.FALSE) {
            DownData downData = eventListener.onDownEvent(event);
            refreshBrick(downData.getViewData());
            checkAndShowLevel5Button();
        }
        gamePanel.requestFocus();
    }

    /**
     * Sets event listener.
     *
     * @param eventListener Listener
     */
    public void setEventListener(InputEventListener eventListener) {
        this.eventListener = eventListener;
        if (eventListener instanceof BombController bc) {
            this.gameController = bc;
            try {
                this.board = bc.getBoard();
            } catch (Exception ignored) {
                this.board = null;
            }
        }
    }

    /**
     * Binds score label.
     *
     * @param score Score property
     */
    public void bindScore(IntegerProperty score) {
        scoreLabel.textProperty().bind(score.asString());
    }

    /**
     * Handles game over.
     */
    public void gameOver() {
        // stop timeline and mark game over
        if (timeLine != null) timeLine.stop();
        gameOverPanel.setVisible(true);
        isGameOver.setValue(Boolean.TRUE);
        // clear ghost on game over
        clearGhost();

        // 5-second countdown to home page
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
            startCountdownToHome(); // Start fancy countdown!
        });

        buttonBox.getChildren().addAll(playAgainButton, mainMenuButton);
        popupContainer.getChildren().addAll(titleText, buttonBox);
        overlay.getChildren().add(popupContainer);
        rootPane.getChildren().add(overlay);
    }

    /**
     * FANCY! Countdown to home page with improved visuals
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
     * Starts new game.
     *
     * @param actionEvent Action event
     */
    public void newGame(ActionEvent actionEvent) {
        if (timeLine != null) timeLine.stop();
        if (timerTimeline != null) timerTimeline.stop();
        gameOverPanel.setVisible(false);

        viewInitialized = false;

        eventListener.createNewGame();
        gamePanel.requestFocus();

        timeLine = new Timeline(new KeyFrame(
                Duration.millis(LEVEL4_SPEED),
                e -> moveDown(new MoveEvent(EventType.DOWN, EventSource.THREAD))
        ));
        timeLine.setCycleCount(Timeline.INDEFINITE);
        timeLine.play();

        // Restart timer
        startTimer();

        isPause.setValue(Boolean.FALSE);
        isGameOver.setValue(Boolean.FALSE);
        setVisualPaused(false);
        refreshGhostFromCurrentViewData();
    }

    /**
     * Pauses/resumes game.
     *
     * @param actionEvent Action event
     */
    public void pauseGame(ActionEvent actionEvent) {
        togglePause();
        gamePanel.requestFocus();
    }

    /**
     * Toggles pause.
     */
    public void togglePause() {
        if (isGameOver.getValue() == Boolean.TRUE) return;

        boolean currentlyPaused = isPause.getValue() == Boolean.TRUE;
        if (currentlyPaused) {
            resume();
        } else {
            pause();
        }
    }

    /**
     * Pauses game.
     */
    public void pause() {
        if (timeLine != null && timeLine.getStatus() == Timeline.Status.RUNNING) {
            timeLine.pause();
        }
        isPause.setValue(Boolean.TRUE);
        setVisualPaused(true);
        NotificationPanel np = new NotificationPanel("Paused");
        groupNotification.getChildren().add(np);
        np.showScore(groupNotification.getChildren());
        clearGhost();
    }

    /**
     * Resumes game.
     */
    public void resume() {
        if (timeLine != null && timeLine.getStatus() != Timeline.Status.RUNNING) {
            timeLine.play();
        }
        isPause.setValue(Boolean.FALSE);
        setVisualPaused(false);
        NotificationPanel np = new NotificationPanel("Resumed");
        groupNotification.getChildren().add(np);
        np.showScore(groupNotification.getChildren());
        refreshGhostFromCurrentViewData();
    }

    /**
     * Sets pause visual effect.
     *
     * @param paused Pause state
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
     * Initializes previews.
     *
     * @param upcoming Preview list
     */
    public void initUpcomingPreviews(List<ViewData> upcoming) {
        updatePreviewGrid(preview1, upcoming.size() > 0 ? upcoming.get(0) : null);
        updatePreviewGrid(preview2, upcoming.size() > 1 ? upcoming.get(1) : null);
        updatePreviewGrid(preview3, upcoming.size() > 2 ? upcoming.get(2) : null);
    }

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

    private void refreshGhostFromViewData(ViewData brick) {
        clearGhost();

        if (brick == null || isPause.getValue() || isGameOver.getValue() || !ghostEnabled) {
            return;
        }

        int ghostY = -1;
        if (eventListener instanceof BombController) {
            ghostY = ((BombController) eventListener).computeGhostY();
        } else {
            return;
        }

        int baseX = brick.getxPosition();
        int[][] data = brick.getBrickData();

        for (int i = 0; i < data.length; i++) {
            for (int j = 0; j < data[i].length; j++) {
                if (data[i][j] != 0) {
                    Rectangle rect = new Rectangle(BRICK_SIZE, BRICK_SIZE);
                    rect.setFill(Color.rgb(150, 150, 150, 0.85));
                    rect.setArcWidth(9);
                    rect.setArcHeight(9);

                    gamePanel.add(rect, baseX + j, ghostY + i - 2);
                    ghostRects.add(rect);
                }
            }
        }
    }

    private void clearGhost() {
        if (ghostRects.isEmpty()) return;
        for (Rectangle r : ghostRects) {
            gamePanel.getChildren().remove(r);
        }
        ghostRects.clear();
    }

    private void refreshGhostFromCurrentViewData() {
        if (eventListener instanceof BombController) {
            ViewData current = ((BombController) eventListener).getBoardViewData();
            if (current != null) refreshGhostFromViewData(current);
        }
    }

    /**
     * Shows message.
     *
     * @param message Text
     */
    public void showMessage(String message) {
        if (message == null || message.isEmpty()) return;
        NotificationPanel np = new NotificationPanel(message);
        groupNotification.getChildren().add(np);
        np.showScore(groupNotification.getChildren());
    }

    /**
     * Checks Level 5 unlock.
     */
    public void checkAndShowLevel5Button() {
        if (board instanceof BombBoard bb) {
            int currentScore = bb.getScore().scoreProperty().get();
            boolean unlocked = bb.isLevel5Unlocked();

            if (unlocked && level5Button == null) {
                showLevel5ReadyButton();
            }
        }
    }

    private void showLevel5ReadyButton() {
        if (level5Button != null) return;

        // Stop timelines
        if (timeLine != null) timeLine.pause();
        if (timerTimeline != null) timerTimeline.stop();
        isPause.setValue(Boolean.TRUE);

        // PLAY SOUND ONLY ONCE HERE!
        musicDirectory.playUpgradeLevel();

        level5Button = new Button("UPGRADED LEVEL 5");
        level5Button.setStyle(
                "-fx-font-size: 24px; " +
                        "-fx-font-weight: bold; " +
                        "-fx-background-color: #FFD700; " +
                        "-fx-text-fill: black; " +
                        "-fx-padding: 20 40; " +
                        "-fx-background-radius: 10; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 15, 0, 0, 3);"
        );

        level5Button.setOnAction(e -> {
            musicDirectory.playClickSound();
            transitionToLevel5();
        });

        if (rootPane != null) {
            javafx.scene.layout.StackPane.setAlignment(level5Button, javafx.geometry.Pos.CENTER);
            rootPane.getChildren().add(level5Button);
        }
    }

    /**
     * Transitions to Level 5.
     */
    public void transitionToLevel5() {
        System.out.println("[Level4GuiController] Transitioning to Level 5 - REVERSE TETRIS! 🔄");

        // Remove the button
        if (level5Button != null && rootPane != null) {
            rootPane.getChildren().remove(level5Button);
            level5Button = null;
        }

        try {
            // Load Level 5 FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Level5Layout.fxml"));
            Parent root = loader.load();

            // Get controller
            Level5GuiController level5Controller = loader.getController();

            // Create new scene
            Scene scene = new Scene(root);

            // Replace stage scene
            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showMessage("Failed to load Level 5!");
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

        // Create overlay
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