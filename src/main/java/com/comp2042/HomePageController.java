package com.comp2042;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.text.Text;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * Controller for the home page / main menu.
 */
public class HomePageController {

    /**
     * Manages navigation to game modes, rules display, audio settings, and quit functionality.
     */
    public HomePageController() {
    }

    private MusicDirectory musicDirectory = MusicDirectory.getInstance();

    @FXML
    private StackPane rootPane;

    @FXML
    private Button startButton;

    @FXML
    private Button rulesButton;

    @FXML
    private Button settingsButton;

    @FXML
    private Button restartButton;

    @FXML
    private Button quitButton;
    @FXML
    private void initialize() {
        // Auto-play background music when homepage loads
        MusicDirectory.getInstance().playBackgroundMusic();
        System.out.println(" Home page loaded - Background music started");
    }

    /**
     * START GAME - Load Level 1
     */
    @FXML
    private void startGame() {
        musicDirectory.playClickSound();
        System.out.println("[HomePage] Starting game...");
        try {
            // Load the main game layout
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/gameLayout.fxml"));
            Parent gameRoot = loader.load();
            GuiController guiController = loader.getController();

            // Get current stage and switch scene
            Stage stage = (Stage) rootPane.getScene().getWindow();
            Scene gameScene = new Scene(gameRoot, 800, 900);
            stage.setScene(gameScene);
            stage.setTitle("Tetris - Level");

            // enforce fullscreen for the new scene
            FullScreenHelper.applyFullScreen(stage);

            // Initialize the game
            new GameController(guiController);

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load the game!", Alert.AlertType.ERROR);
        }
    }

    /**
     * RULE BOOK - Show rules popup overlay
     */
    @FXML
    private void showRules() {
        musicDirectory.playClickSound();
        System.out.println("[HomePage] Opening rule book...");

        // Create overlay background (dark transparent)
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.7);");

        // Create popup container
        VBox popupContainer = new VBox(0);
        popupContainer.setMaxWidth(650);
        popupContainer.setMaxHeight(600);
        popupContainer.setStyle("-fx-background-color: #1a1a2e; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 20, 0, 0, 0);");

        // TOP BAR with X button
        HBox topBar = new HBox();
        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.setPadding(new Insets(15, 20, 15, 20));
        topBar.setStyle("-fx-background-color: #16213e; -fx-border-color: #0f3460; -fx-border-width: 0 0 2 0; -fx-background-radius: 10 10 0 0;");

        Text titleText = new Text("📖 TETRIS RULE BOOK");
        titleText.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-fill: #FFD93D;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeButton = new Button("✖");
        closeButton.setStyle("""
            -fx-background-color: #e94560;
            -fx-text-fill: white;
            -fx-font-size: 18px;
            -fx-font-weight: bold;
            -fx-padding: 8 15;
            -fx-cursor: hand;
            -fx-background-radius: 5;
            """);
        closeButton.setOnAction(e -> {
            musicDirectory.playClickSound();
            rootPane.getChildren().remove(overlay);
        });

        topBar.getChildren().addAll(titleText, spacer, closeButton);

        // SCROLLABLE CONTENT
        VBox rulesContent = new VBox(15);
        rulesContent.setPadding(new Insets(30, 40, 30, 40));
        rulesContent.setStyle("-fx-background-color: #1a1a2e;");

        String rulesText = """
                🎮 CONTROLS:
                • Arrow Keys / WASD - Move & Rotate
                • SHIFT - Hard Drop
                • C - Swap Piece (Level 1 only)
                • X - Shape Shift (Level 1 only)
                • P - Pause/Resume
                • G - Toggle Ghost Piece
                • N - New Game
             
                📊 LEVEL 1 - NORMAL MODE (0 → 5000 pts)
                • Normal falling speed
                • Spawn & Shapeshift features available
                • 5 shapeshifts per game
                • Clear lines to score points
                
                📊 LEVEL 2 - SPEED DEMON (5000 → 7000 pts)
                • Bricks fall FASTER
                • Test your reflexes!
                • Same controls as Level 1
                
                📊 LEVEL 3 - INVISIBLE MODE (7000 → 9000 pts)
                • Locked bricks become less visible
                • You only see the falling piece
                • Rely on memory!
                
                📊 LEVEL 4 - BOMB MODE (9000 → 15000 pts)
                • Special bomb pieces appear
                • Bombs clear surrounding blocks
                • Extra points for line clears
                • Play the game within 5 minutes
                
                📊 LEVEL 5 - REVERSE TETRIS (15000+ pts)
                • Board starts 55% filled
                • Fill empty spaces to clear lines
                • Don't let it reach the top!
                • Endless mode with high scores
                
                💡 TIPS:
                • Plan ahead using the preview pieces
                • Use hard drop (SHIFT) for quick placement
                • Swap pieces strategically with C key
                • Practice makes perfect!
                """;

        Text rulesTextNode = new Text(rulesText);
        rulesTextNode.setStyle("-fx-font-size: 16px; -fx-font-family: 'Consolas', monospace; -fx-fill: white; -fx-line-spacing: 5;");
        rulesContent.getChildren().add(rulesTextNode);

        ScrollPane scrollPane = new ScrollPane(rulesContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #1a1a2e; -fx-background-color: #1a1a2e;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        popupContainer.getChildren().addAll(topBar, scrollPane);

        overlay.getChildren().add(popupContainer);
        rootPane.getChildren().add(overlay);
    }

    /**
     * AUDIO SETTINGS - Popup overlay with volume sliders
     */
    @FXML
    private void openSettings() {
        musicDirectory.playClickSound();
        System.out.println("[HomePage] Opening audio settings...");

        // Create overlay background
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.7);");

        // Create popup container
        VBox popupContainer = new VBox(0);
        popupContainer.setMaxWidth(600);
        popupContainer.setMaxHeight(550);
        popupContainer.setStyle("-fx-background-color: #1a1a2e; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 20, 0, 0, 0);");

        // TOP BAR
        HBox topBar = new HBox();
        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.setPadding(new Insets(15, 20, 15, 20));
        topBar.setStyle("-fx-background-color: #16213e; -fx-border-color: #0f3460; -fx-border-width: 0 0 2 0; -fx-background-radius: 10 10 0 0;");

        Text titleText = new Text("🔊 AUDIO SETTINGS");
        titleText.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-fill: #FFD93D;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeButton = new Button("✖");
        closeButton.setStyle("""
            -fx-background-color: #e94560;
            -fx-text-fill: white;
            -fx-font-size: 18px;
            -fx-font-weight: bold;
            -fx-padding: 8 15;
            -fx-cursor: hand;
            -fx-background-radius: 5;
            """);
        closeButton.setOnAction(e -> {
            musicDirectory.playClickSound();
            rootPane.getChildren().remove(overlay);
        });

        topBar.getChildren().addAll(titleText, spacer, closeButton);

        // CONTENT AREA
        VBox content = new VBox(25);
        content.setPadding(new Insets(30, 40, 30, 40));
        content.setStyle("-fx-background-color: #1a1a2e;");

        final Slider[] sliders = new Slider[3]; // Only sound effects, NOT background music
        VBox bgMusicBox = createAudioSlider("Background Music", "backgroundmusic.wav", null);
        VBox upgradeLevelBox = createAudioSlider("Upgrade Level", "upgradelevel.wav", sliders, 0);
        VBox highestScoreBox = createAudioSlider("Highest Score", "highestscore.wav", sliders, 1);
        VBox gameOverBox = createAudioSlider("Game Over", "gameover.wav", sliders, 2);

        // MASTER CONTROL TOGGLE
        HBox masterControlBox = new HBox(20);
        masterControlBox.setAlignment(Pos.CENTER_LEFT);
        masterControlBox.setPadding(new Insets(20, 0, 0, 0));
        masterControlBox.setStyle("-fx-border-color: #0f3460; -fx-border-width: 2 0 0 0;");

        Text masterLabel = new Text("Master Control");
        masterLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-fill: white;");

        Text masterDesc = new Text("(Mutes all sound effects, keeps background music)");
        masterDesc.setStyle("-fx-font-size: 12px; -fx-fill: #888888;");

        // Create toggle switch
        ToggleButton masterToggle = new ToggleButton("OFF");
        masterToggle.setStyle("""
            -fx-background-color: #555555;
            -fx-text-fill: white;
            -fx-font-size: 14px;
            -fx-padding: 8 20;
            -fx-background-radius: 20;
            -fx-cursor: hand;
            """);

        masterToggle.selectedProperty().addListener((obs, oldVal, newVal) -> {
            musicDirectory.playClickSound();
            MusicDirectory musicDir = MusicDirectory.getInstance();

            if (newVal) {
                // Master Control ON - Set all sound effect sliders to 0%
                masterToggle.setText("ON");
                masterToggle.setStyle("""
            -fx-background-color: #4CAF50;
            -fx-text-fill: white;
            -fx-font-size: 14px;
            -fx-padding: 8 20;
            -fx-background-radius: 20;
            -fx-cursor: hand;
            """);

                musicDir.setMasterControl(true);

                // Set all sound effect sliders to 0% (background music stays untouched)
                for (Slider slider : sliders) {
                    if (slider != null) {
                        slider.setValue(0);
                    }
                }

            } else {
                // Master Control OFF - Set all sound effect sliders to 50%
                masterToggle.setText("OFF");
                masterToggle.setStyle("""
            -fx-background-color: #555555;
            -fx-text-fill: white;
            -fx-font-size: 14px;
            -fx-padding: 8 20;
            -fx-background-radius: 20;
            -fx-cursor: hand;
            """);

                musicDir.setMasterControl(false);

                // Set all sound effect sliders to 50%
                for (Slider slider : sliders) {
                    if (slider != null) {
                        slider.setValue(50);
                    }
                }
            }
        });

        VBox masterTextBox = new VBox(5);
        masterTextBox.getChildren().addAll(masterLabel, masterDesc);

        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);

        masterControlBox.getChildren().addAll(masterTextBox, spacer2, masterToggle);

        content.getChildren().addAll(bgMusicBox, upgradeLevelBox, highestScoreBox, gameOverBox, masterControlBox);

        popupContainer.getChildren().addAll(topBar, content);

        overlay.getChildren().add(popupContainer);
        rootPane.getChildren().add(overlay);
    }

    // Overloaded version for background music (no slider storage needed)
    private VBox createAudioSlider(String labelText, String audioFileName, Slider[] sliderArray) {
        return createAudioSlider(labelText, audioFileName, sliderArray, -1);
    }

    private VBox createAudioSlider(String labelText, String audioFileName, Slider[] sliderArray, int index) {
        VBox box = new VBox(10);

        Text label = new Text(labelText);
        label.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-fill: white;");

        Slider slider = new Slider(0, 100, 50);
        slider.setShowTickLabels(false);
        slider.setShowTickMarks(false);
        slider.setPrefWidth(450);
        slider.setStyle("""
    -fx-control-inner-background: #16213e;
    """);

        if (sliderArray != null && index >= 0 && index < sliderArray.length) {
            sliderArray[index] = slider;
        }

        Text volumeValue = new Text("50%");
        volumeValue.setStyle("-fx-font-size: 14px; -fx-fill: #FFD93D;");

        slider.valueProperty().addListener((obs, oldVal, newVal) -> {
            volumeValue.setText(String.format("%.0f%%", newVal.doubleValue()));

            MusicDirectory musicDir = MusicDirectory.getInstance();

            switch (audioFileName) {
                case "backgroundmusic.wav":
                    musicDir.setBackgroundMusicVolume(newVal.doubleValue());
                    break;
                case "upgradelevel.wav":
                    musicDir.setUpgradeLevelVolume(newVal.doubleValue());
                    break;
                case "highestscore.wav":
                    musicDir.setHighestScoreVolume(newVal.doubleValue());
                    break;
                case "gameover.wav":
                    musicDir.setGameOverVolume(newVal.doubleValue());
                    break;
            }
        });

        HBox sliderBox = new HBox(15);
        sliderBox.setAlignment(Pos.CENTER_LEFT);
        sliderBox.getChildren().addAll(slider, volumeValue);

        box.getChildren().addAll(label, sliderBox);
        return box;
    }

    /**
     * RESTART GAME - Confirmation popup overlay
     */
    @FXML
    private void restartGame() {
        musicDirectory.playClickSound();
        System.out.println("[HomePage] Restart requested...");

        // Create overlay background
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.7);");

        // Create popup container
        VBox popupContainer = new VBox(0);
        popupContainer.setMaxWidth(500);
        popupContainer.setMaxHeight(300);
        popupContainer.setStyle("-fx-background-color: #1a1a2e; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 20, 0, 0, 0);");

        // TOP BAR
        HBox topBar = new HBox();
        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.setPadding(new Insets(15, 20, 15, 20));
        topBar.setStyle("-fx-background-color: #16213e; -fx-border-color: #0f3460; -fx-border-width: 0 0 2 0; -fx-background-radius: 10 10 0 0;");

        Text titleText = new Text("⚠️ RESTART GAME");
        titleText.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-fill: #FFC107;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeButton = new Button("✖");
        closeButton.setStyle("""
            -fx-background-color: #e94560;
            -fx-text-fill: white;
            -fx-font-size: 18px;
            -fx-font-weight: bold;
            -fx-padding: 8 15;
            -fx-cursor: hand;
            -fx-background-radius: 5;
            """);
        closeButton.setOnAction(e -> {
            musicDirectory.playClickSound(); // ← ADD THIS LINE
            rootPane.getChildren().remove(overlay);
        });

        topBar.getChildren().addAll(titleText, spacer, closeButton);

        // CONTENT
        VBox content = new VBox(30);
        content.setPadding(new Insets(40, 40, 40, 40));
        content.setAlignment(Pos.CENTER);

        Text warningText = new Text("Are you sure you want to reset?");
        warningText.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-fill: white;");

        Text detailText = new Text("This will reset the highest score and\nall the progress from level 1");
        detailText.setStyle("-fx-font-size: 16px; -fx-fill: #CCCCCC; -fx-text-alignment: center;");
        detailText.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button yesButton = new Button("YES");
        yesButton.setStyle("""
            -fx-background-color: #4CAF50;
            -fx-text-fill: white;
            -fx-font-size: 16px;
            -fx-font-weight: bold;
            -fx-padding: 12 40;
            -fx-cursor: hand;
            -fx-background-radius: 8;
            """);
        yesButton.setOnAction(e -> {
            musicDirectory.playClickSound();
            rootPane.getChildren().remove(overlay);
            // TODO: Reset all scores and progress
            System.out.println("Game restarted!");
            startGame();
        });

        Button noButton = new Button("NO");
        noButton.setStyle("""
            -fx-background-color: #e94560;
            -fx-text-fill: white;
            -fx-font-size: 16px;
            -fx-font-weight: bold;
            -fx-padding: 12 40;
            -fx-cursor: hand;
            -fx-background-radius: 8;
            """);
        noButton.setOnAction(e -> {
            musicDirectory.playClickSound();
            rootPane.getChildren().remove(overlay);
        });

        buttonBox.getChildren().addAll(yesButton, noButton);

        content.getChildren().addAll(warningText, detailText, buttonBox);
        popupContainer.getChildren().addAll(topBar, content);

        overlay.getChildren().add(popupContainer);
        rootPane.getChildren().add(overlay);
    }

    /**
     * QUIT GAME - Confirmation popup overlay
     */
    @FXML
    private void quitGame() {
        musicDirectory.playClickSound();
        System.out.println("[HomePage] Quit requested...");

        // Create overlay background
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.7);");

        // Create popup container
        VBox popupContainer = new VBox(0);
        popupContainer.setMaxWidth(450);
        popupContainer.setMaxHeight(250);
        popupContainer.setStyle("-fx-background-color: #1a1a2e; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 20, 0, 0, 0);");

        // TOP BAR
        HBox topBar = new HBox();
        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.setPadding(new Insets(15, 20, 15, 20));
        topBar.setStyle("-fx-background-color: #16213e; -fx-border-color: #0f3460; -fx-border-width: 0 0 2 0; -fx-background-radius: 10 10 0 0;");

        Text titleText = new Text("❌ QUIT GAME");
        titleText.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-fill: #e94560;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button closeButton = new Button("✖");
        closeButton.setStyle("""
        -fx-background-color: #e94560;
        -fx-text-fill: white;
        -fx-font-size: 18px;
        -fx-font-weight: bold;
        -fx-padding: 8 15;
        -fx-cursor: hand;
        -fx-background-radius: 5;
        """);
        closeButton.setOnAction(e -> {
            musicDirectory.playClickSound();
            rootPane.getChildren().remove(overlay);
        });

        topBar.getChildren().addAll(titleText, spacer, closeButton);

        // CONTENT
        VBox content = new VBox(30);
        content.setPadding(new Insets(40, 40, 40, 40));
        content.setAlignment(Pos.CENTER);

        Text questionText = new Text("Do you want to quit?");
        questionText.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-fill: white;");

        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);

        Button quitButton = new Button("QUIT");
        quitButton.setStyle("""
        -fx-background-color: #e94560;
        -fx-text-fill: white;
        -fx-font-size: 16px;
        -fx-font-weight: bold;
        -fx-padding: 12 40;
        -fx-cursor: hand;
        -fx-background-radius: 8;
        """);
        quitButton.setOnAction(e -> {
            musicDirectory.playClickSound();
            Platform.exit();
            System.exit(0);
        });

        Button stayButton = new Button("STAY");
        stayButton.setStyle("""
        -fx-background-color: #4CAF50;
        -fx-text-fill: white;
        -fx-font-size: 16px;
        -fx-font-weight: bold;
        -fx-padding: 12 40;
        -fx-cursor: hand;
        -fx-background-radius: 8;
        """);
        stayButton.setOnAction(e -> {
            musicDirectory.playClickSound();
            rootPane.getChildren().remove(overlay);
        });

        buttonBox.getChildren().addAll(quitButton, stayButton);

        content.getChildren().addAll(questionText, buttonBox);
        popupContainer.getChildren().addAll(topBar, content);

        overlay.getChildren().add(popupContainer);
        rootPane.getChildren().add(overlay);
    }

    /**
     * Helper method to show alerts
     */
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}