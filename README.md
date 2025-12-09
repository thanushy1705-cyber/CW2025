# README.md


## GitHub Repository
https://github.com/thanushy1705-cyber/CW2025.git

---
## Compilation Instructions:

Prerequisites and Environment Setup

This Tetris game is built using Java 25 with JavaFX 25 for the graphical user interface and javax.sound.sampled for audio management. The project is structured as a standard Maven-compatible Java application, though it can also be compiled and run directly through IntelliJ IDEA without build automation tools.
Required Software.

Java Development Kit (JDK):Version 11 or higher is mandatory. You can download it from Oracle's official website or use OpenJDK as an open-source alternative.

JavaFX SDK: Version 11 or higher must be installed separately as it is no longer bundled with the JDK from version 11 onwards. Download it from Gluon's JavaFX distribution page.

IntelliJ IDEA: Community Edition (free) or Ultimate Edition is recommended for seamless integration with JavaFX and simplified project configuration.

Detailed Compilation Steps Using IntelliJ IDEA:

**Step 1: Installing and Configuring JavaFX SDK**

After downloading the JavaFX SDK, extract the archive to a permanent location on your system. For example:

Windows: C:\Program Files\javafx-sdk-25
macOS/Linux: /usr/local/javafx-sdk-25

Take note of this path as you will need it for VM configuration.

**Step 2: Opening the Project in IntelliJ IDEA**

Launch IntelliJ IDEA. Select File → Open and navigate to your project directory. Open the project root folder (the folder containing src directory and any existing configuration files). IntelliJ will automatically detect the Java source structure.

**Step 3: Configuring Project SDK**

Navigate to File → Project Structure (or press Ctrl+Alt+Shift+S on Windows/Linux, Cmd+; on macOS). Under Project Settings → Project, ensure the Project SDK is set to Java 11 or higher. If no SDK is configured, click New → JDK and navigate to your JDK installation directory. Set Project language level to "11 - Local variable syntax for lambda parameters".

**Step 4: Adding JavaFX Libraries**

Still in Project Structure, navigate to Project Settings → Libraries. Click the + button and select Java. Navigate to the lib folder inside your JavaFX SDK installation (e.g., C:\Program Files\javafx-sdk-25\lib). Select all JAR files in the lib folder and click OK. When prompted to add the library to modules, select your main module. Click Apply and then OK.

**Step 5: Configuring Run Configuration with VM Options**

JavaFX requires specific module path configurations to run properly. Here's how to set them up:

Go to Run → Edit Configurations (or click the dropdown next to the Run button and select "Edit Configurations"). If no configuration exists, click + and select Application.
Set the following fields:

Name: "Tetris Main" (or any descriptive name)

Main class: Click the ... button and select com.comp2042.Main

VM options: This is critical. Add the following line, replacing /path/to/javafx-sdk/lib with your actual JavaFX SDK lib path:

     --enable-native-access=javafx.graphics--module-path/Users/thanushyabbita/.m2/repository/org/openjfx/javafx-controls/21.0.6:/Users/thanushyabbita/.m2/repository/org/openjfx/javafx-fxml/21.0.6:/Users/thanushyabbita/.m2/repository/org/openjfx/javafx-base/21.0.6:/Users/thanushyabbita/.m2/repository/org/openjfx/javafx-graphics/21.0.6-add-modulesjavafx.controls,javafx.fxml

Use classpath of module: 
Select your main module from the dropdown. Click Apply and OK.

**Step 6: Adding Resource Files**

Ensure that all resource files (FXML layouts, CSS stylesheets, images, audio files) are properly included:

In the Project view, verify that the resources folder contains:

FXML files: HomePage.fxml, gameLayout.fxml, SpeedDemonLayout.fxml, Level3Layout.fxml, Level4Layout.fxml, Level5Layout.fxml
CSS files: window_style.css, home_buttons.css
Image files: new_background.jpg, homepage_background.jpg
Audio files in sounds/ subfolder: backgroundmusic.wav, click.wav, gameover.wav, highestscore.wav, upgradelevel.wav
Font file: digital.ttf


If the resources folder is not marked as a resources root, right-click it and select Mark Directory as → Resources Root

**Step 7: Building and Running the Application**

Go to Build → Build Project (or press Ctrl+F9 on Windows/Linux, Cmd+F9 on macOS). Wait for the build process to complete. Check the Build output window for any compilation errors. If the build is successful, click Run → Run 'Tetris Main' (or press Shift+F10). The application should launch in fullscreen mode, displaying the home page with five menu buttons.

---

## Introduction

This is a comprehensive Tetris game implementation featuring 5 progressive levels, each introducing unique gameplay mechanics. Built using JavaFX, the game offers a modern take on the classic puzzle game with features like ghost pieces, piece preview, hold/swap functionality, and dynamic difficulty scaling.

---

## Implemented and Working Properly

### 1. Multi-Level Progression System
The game features 5 distinct levels that unlock sequentially based on score achievements:

Level 1 (Normal Mode): Unlocks Level 2 at 5,000 points 

Level 2 (Speed Demon): Unlocks Level 3 at 7,000 points

Level 3 (Invisible Mode): Unlocks Level 4 at 9,000 points

Level 4 (Bomb Mode): Unlocks Level 5 at 15,000 points (within 5-minute time limit)

Level 5 (Reverse Tetris): Endless mode with pre-filled board

#### Implementation:
Each level has dedicated board classes (SimpleBoard, SpeedDemonBoard, InvisibleBoard, BombBoard, ReverseBoard) that extend the Board interface. Level progression is tracked via checkLevelUp() methods that monitor score thresholds and set unlock flags (level2Unlocked, level3Unlocked, etc.). When unlocked, a fullscreen button appears, pauses gameplay, plays an upgrade sound (musicDirectory.playUpgradeLevel()), and transitions to the next level using FullScreenHelper.loadSceneFullScreen().

### 2. Ghost Piece Visualization
A semi-transparent "ghost" brick shows where the active piece will land, helping players plan placement strategies.

#### Implementation: 
The computeGhostY() method in each board class simulates downward movement without collision. In GUI controllers (e.g., GuiController, Level2GuiController), refreshGhostFromViewData() creates translucent rectangles (Color.rgb(150, 150, 150, 0.85)) at the ghost position. Ghost rendering updates on every brick movement/rotation and can be toggled with the 'G' key via ghostEnabled boolean flag.

### 3. 3-Piece Preview System
Players see the next 3 upcoming pieces displayed in preview panels on the right side of the screen.

#### Implementation: 
RandomBrickGenerator maintains a Queue<Brick> named upcomingBricks with a constant PREVIEW_COUNT = 3. The getUpcomingViewDataList() method in board classes returns a list of ViewData objects for the next 3 pieces. GUI controllers render these using updatePreviewGrid(), which creates scaled-down GridPanes with half-size bricks (BRICK_SIZE / PREVIEW_SCALE) and pastel color fills.

### 4. Hold/Swap Mechanic (Level 1)
Players can hold the current piece and swap it with a previously held piece, limited to 5 swaps per game.

#### Implementation: 
SimpleBoard maintains a heldBrick reference and canHold flag (reset to true on each spawn). The tryHoldCurrent() method swaps currentBrick with heldBrick, resets rotation to 0, sets spawn position (3, 1), and increments swapCount (max 5). Activated via 'C' key in GuiController, which calls controller.tryHold() and displays remaining swaps via showMessage().

### 5. Shapeshift Power (Level 1)
Players can transform the active piece into any tetromino type (I, J, L, O, S, T, Z) up to 5 times per game.

#### Implementation: 
Pressing 'X' opens a popup overlay (showShapePickerPopup()) with 7 buttons for each piece type. Selection calls shapeshiftTo(String type) in SimpleBoard, which creates a new brick instance, attempts placement at current offset with wall-kicks (Point[] kicks), and reverts if blocked. Uses reflection to restore old rotation state on failure. Success consumes one spawn (useSpawn()) and updates the GUI.

### 6. Hard Drop (All Levels)
Instantly drops the active piece to its landing position, awarding 2 points per cell dropped.
   
#### Implementation: 
Pressing SHIFT triggers hardDrop() in controllers, which calls the board's hardDrop() method. This loops moveBrickDown() until collision, counts cellsDropped, merges the brick, clears rows, and adds cellsDropped * 2 to the score. The GUI refreshes background, previews, and displays score notification via showScoreNotification().

### 7. Dynamic Speed Scaling (Level 2)
Speed increases every 10 lines cleared, dropping from 300ms base to a minimum of 50ms per piece fall.

#### Implementation: 
Level2GuiController tracks currentSpeed (starts at BASE_SPEED = 300ms) and lastSpeedCheckLines. After each line clear, checkSpeedIncrease(totalLinesCleared) calculates speed reduction (BASE_SPEED - (linesIntoNextTier * SPEED_DECREASE_PER_10_LINES)), stops the old timeline, creates a new one with updated speed, and displays "SPEED UP! ⚡" message.

### 8. Invisible Mode (Level 3)
Locked bricks become 20% opaque, forcing players to rely on memory for placement.

### Implementation: 
Level3GuiController has two color methods: getFillColor() for active falling pieces (100% opacity) and getInvisibleFillColor() for locked bricks (20% opacity: Color.rgb(R, G, B, 0.2)). The refreshGameBackground() method uses getInvisibleFillColor() when rendering the board matrix, while refreshBrick() uses full opacity for the active piece.

### 9. Bomb Mechanic (Level 4)
Special bomb blocks (color 8, rendered red) explode in a 3×3 area when a line containing them is cleared, awarding +500 bonus points per bomb.

#### Implementation: 
BombBrickGenerator wraps standard bricks with BombBrick, which randomly replaces one block per rotation with BOMB_COLOR = 8. In BombBoard.clearRows(), before standard clearing, the method scans for bombs in full rows, stores their positions, then calls explodeBombAt(col, row) which clears a 3×3 area centered on each bomb. Bomb bonuses are added to the score and displayed via special notification.

### 10. 5-Minute Timer (Level 4)
Players must reach 15,000 points within 5 minutes or face game over.
    
#### Implementation: 
Level4GuiController initializes remainingSeconds = 300 and creates a timerTimeline that decrements every second. updateTimerDisplay() formats time as "M:SS" and changes color (white → orange at 60s → red at 30s). When remainingSeconds <= 0, timeUp() stops timelines, displays "⏰ TIME'S UP!" and triggers game over. Timer pauses when isPause = true.

### 11. Reverse Tetris / Endless Mode (Level 5)
Board starts 55% filled with random blocks. Players must clear the entire board to progress. Each complete clear increases fill percentage (capped at 85%) and speeds up gameplay.
    
#### Implementation: 
ReverseBoard fills the board in its constructor via fillBoardRandomly(), which leaves top 15 rows clear for spawning (TOP_CLEAR_ROWS = 15) and randomly places colored blocks in bottom rows based on fillPercentage. isBoardClear() checks if totalBlocksRemaining == 0. Upon clearing, onBoardCleared() increments boardsCleared, awards bonus points (1000 base + 500 if under 2 minutes), increases fillPercentage by 0.02 (max 0.85), refills board, and speeds up the game. Level5GuiController displays boards cleared, blocks remaining, and current speed stats.

### 12. High Score Tracking (Level 5)
Persistent high score display across game sessions with celebration sound effect when broken.
    
#### Implementation: 
Score class maintains highScore and highScoreBroken flag. On add(int i), checks if score crosses highScore threshold for first time and sets flag. Level5GuiController updates highScoreLabel via updateHighScore() and plays musicDirectory.playHighestScore() when broken. High score persists until app restart.

### 13. Comprehensive Audio System
Background music, sound effects (upgrade level, highest score, game over, click), and adjustable volume controls.
    
#### Implementation: 
Singleton MusicDirectory class manages audio using javax.sound.sampled API. playBackgroundResource() loops background music continuously, storing clip reference to prevent duplicate playback. Sound effects (playUpgradeLevel(), playGameOver(), etc.) create one-shot clips that auto-close via LineListener. Volume setters (setBackgroundMusicVolume(), etc.) convert 0-100 percentage to decibels and adjust FloatControl.Type.MASTER_GAIN. Master control toggle mutes all sound effects except background music.

### 14. Pause/Resume Functionality
'P' key toggles pause state, dimming game panels and stopping piece movement while preserving game state.

#### Implementation: 
All GUI controllers maintain isPause BooleanProperty. togglePause() checks current state and calls pause() (stops timeline, sets opacity to 0.5-0.6, clears ghost, displays "Paused" notification) or resume() (restarts timeline, restores opacity, redraws ghost, displays "Resumed" notification). Input handlers check isPause == false before processing movement keys.

### 15. Elegant Game Over & Return Flow
Smooth countdown transitions with "Play Again" or "Main Menu" options after game over.
    
#### Implementation: 
gameOver() stops timeline, shows GameOverPanel, then displays a choice popup after 2-second delay (show5SecondCountdown() → showPlayAgainOrHomePopup()). "Play Again" calls newGame() to reset board. "Main Menu" triggers startCountdownToHome() which displays animated 5-4-3-2-1 countdown with pulse effects, then showFancyReturningHomeMessage() (3-dot animation) before loading HomePage.fxml via FXMLLoader with fullscreen enforcement.

### 16. Quit Confirmation Popups
In-game quit buttons show confirmation dialogs to prevent accidental exits.
    
#### Implementation: 
Top-left "Quit" button calls showQuitPopup(), which pauses game and displays a modal overlay with "QUIT" (loads HomePage) and "STAY" (resumes game) buttons. Uses semi-transparent background (rgba(0,0,0,0.7)) and styled VBox containers for visual polish.

### 17. Scoring System with Multipliers
Single line: 100 points

Double: 300 points

Triple: 500 points

Tetris (4 lines): 800 points

Hard drop: 2 points per cell

Bomb explosion: +500 per bomb

#### Implementation: 
calculateScoreBonus(linesCleared) in board classes uses switch statement for base scores. Hard drop adds cellsDropped * 2. Bomb bonuses calculated separately in BombBoard.clearRows(). All bonuses applied via score.add() and displayed via floating NotificationPanel with fade/translate animations.

### 18. Responsive Key Controls
WASD/Arrow keys for movement/rotation, SHIFT for hard drop, C for swap, X for shapeshift, P for pause, G for ghost toggle, N for new game.
    
#### Implementation: 
Each GUI controller's initialize() sets setOnKeyPressed() event handler on gamePanel. Key presses check pause/game-over state before processing. Movement calls controller methods (onLeftEvent, onRightEvent, etc.) which update board and return ViewData for GUI refresh. Special keys (P, G, C, X) execute non-movement actions directly.

### 19. Modern UI with Glassmorphism Effects
Semi-transparent panels, gradient text, drop shadows, and smooth hover animations create a polished aesthetic.
    
#### Implementation: 
FXML files use inline styles with rgba() backgrounds (e.g., rgba(0,0,0,0.7)), gradient fills (linear-gradient(to bottom, #color1, #color2)), and dropshadow effects (-fx-effect: dropshadow(...)). CSS file (home_buttons.css) defines hover transitions with scale transforms (1.0 → 1.08) and glow effects. Preview panels have bordered containers with rounded corners.

---

## Implemented but Not Working Properly
### 1. Fullscreen Mode Inconsistency
#### Issue: 
Fullscreen mode occasionally breaks during scene transitions, requiring manual re-entry (F11 key or OS fullscreen controls). Some users report the game window reverting to windowed mode unpredictably.

#### Implementation Details: 
FullScreenHelper.loadSceneFullScreen() attempts to maintain fullscreen by checking if a scene already exists on the stage. If yes, it only replaces the root node (currentScene.setRoot(root)); if no, it creates a new scene. After updating, it uses Platform.runLater() to force fullscreen mode asynchronously:

Platform.runLater(() -> {

currentStage.setFullScreen(true);

currentStage.setFullScreenExitHint("");

});
   
#### Attempted Solutions:

Added applyFullScreen() method to set fullscreen after every scene load. Used Platform.runLater() to delay fullscreen enforcement until after scene rendering. Cleared fullscreen exit hint to prevent ESC key disruption. Tested scene root replacement vs. complete scene recreation.

Remaining Problems:

JavaFX's fullscreen API is timing-sensitive; setting fullscreen too early (before scene is fully rendered) can fail silently
Some OS window managers intercept fullscreen requests, especially during rapid scene switches.The helper class successfully maintains fullscreen in ~90% of transitions, but occasional failures still occur during Level 4→5 transition specifically (possibly due to timer cleanup timing).

Potential Causes:

Race conditions between scene graph updates and fullscreen requests. OS-level window manager interference. JavaFX bug with fullscreen state preservation across Scene.setRoot() calls.

### 2. Audio Stutter on Rapid Sound Effect Playback
#### Issue: 
When multiple sound effects trigger simultaneously (e.g., line clear + bomb explosion + high score break), audio clips can stutter or overlap incorrectly, causing distortion.
   
#### Implementation Details: 
MusicDirectory creates new Clip instances for each sound effect using AudioSystem.getClip(). Sound effects are stored in soundEffectClips map with unique keys (identifier + "_" + System.nanoTime()). Clips auto-close via LineListener when playback completes.
   
#### Attempted Solutions:

Added LineListener to dispose clips after playback (clip.close() in STOP event). Used unique map keys to prevent clip collision. Separated background music clip from sound effects.

#### Remaining Problems:

Java Sound API doesn't handle concurrent clip playback well; clips share audio buffer resources. When 3+ sound effects play within 100ms, audio hardware mixing can cause crackling. No built-in audio mixer in implementation to manage overlap.

#### Workaround: 
Master control toggle can mute sound effects entirely, reducing stutter frequency.

---

## Features Not Implemented

### 1. Online Multiplayer / Competitive Mode 
Multiplayer Tetris requires network infrastructure (server, matchmaking, real-time synchronization), which significantly increases complexity beyond the scope of a single-player game. 
Would need:

WebSocket/TCP server for peer communication. Game state synchronization protocol. Lag compensation algorithms. Anti-cheat measures.

#### Potential Impact: 
Would add massive "wow factor" with competitive 1v1 or battle royale modes where cleared lines send garbage to opponents.

### 2. Customizable Themes & Skins
Theme system requires asset management pipeline, configuration files, and dynamic style loading. Current implementation uses hardcoded colors in getFillColor() methods. Would need:

Theme JSON configuration files. Image sprite sheets for custom block designs. Background music variants per theme. UI framework for theme selection menu.

#### Potential Impact: 
High player engagement through personalization (neon theme, retro 8-bit theme, space theme, etc.).

### 3. Replay System / Game Recording
Recording requires storing input sequences (keypress timing + type) and implementing deterministic playback engine. Would need:

Input event serialization (timestamp, action type). Playback engine that recreates game state from input log. File I/O for saving/loading replays. UI controls for playback (pause, rewind, speed adjustment).

#### Potential Impact: 
Players could analyze strategies, share epic moments, and learn from mistakes.

### 4. Achievement System & Badges
Achievements require persistent storage (player profile database), badge artwork, and unlock condition tracking. Would need:

SQLite/JSON database for player progress. Achievement definition system (unlock conditions, rewards). Badge UI display on home page. Notification popup on achievement unlock.

#### Potential Impact: 
Increases replayability and provides clear goals beyond high scores ("Clear 100 lines", "Survive 10 minutes in Level 5", etc.).

### 5. Daily Challenges / Seeded Boards
Seeded random generation requires redesigning RandomBrickGenerator to accept seed values and creating challenge definition system. Would need:

Seed-based PRNG for reproducible brick sequences. Challenge metadata (goal, time limit, starting board state). Leaderboard for daily challenge scores. UI for challenge selection.

#### Potential Impact: 
Provides fresh content daily, encouraging return visits and community competition.

### 6. Tutorial Mode / Interactive Guide
Tutorial requires scripted scenario engine and step-by-step instruction system. Would need:

Overlay guidance UI (arrows, highlighting). Controlled scenario progression (spawn specific pieces). Popup tips and explanations. Separate tutorial level distinct from main progression.

### Potential Impact: 
Lowers barrier to entry for new players unfamiliar with Tetris mechanics.

---

## New Java Classes
### BombBrick.java
`src/main/java/com/comp2042/logic/bricks/BombBrick.java`

Wrapper class that adds bomb functionality to standard Tetris bricks. Randomly replaces one block per rotation with a bomb (color 8).

### BombBrickGenerator.java
`src/main/java/com/comp2042/logic/bricks/BombBrickGenerator.java`

Generator that wraps RandomBrickGenerator to produce BombBrick instances for Level 4.

### BombBoard.java
`src/main/java/com/comp2042/BombBoard.java`
   
Game board implementation for Level 4 with bomb explosion mechanics. Handles 3×3 area clearing when bombs are in cleared lines.


### BombController.java
`src/main/java/com/comp2042/BombController.java`

Controller for Level 4 gameplay, managing bomb-specific logic and 5-minute timer constraints.

### FullScreenHelper.java
`src/main/java/com/comp2042/FullScreenHelper.java`
   
Utility class for maintaining fullscreen mode across scene transitions. Loads FXML scenes while preserving fullscreen state.

### HomePageController.java
`src/main/java/com/comp2042/HomePageController.java`

Controller for main menu, handling navigation to game start, rules popup, audio settings, restart, and quit.

### InvisibleBoard.java
`src/main/java/com/comp2042/InvisibleBoard.java`
   
Board implementation for Level 3 where locked bricks have reduced opacity (20%). Standard Tetris rules apply.

### InvisibleController.java
`src/main/java/com/comp2042/InvisibleController.java`

Controller for Level 3, managing invisible mode gameplay and Level 4 unlock conditions.

### Level2GuiController.java
`src/main/java/com/comp2042/Level2GuiController.java`
   
GUI controller for Speed Demon mode (Level 2), handling dynamic speed scaling and Level 3 unlock button.

### Level3GuiController.java
`src/main/java/com/comp2042/Level3GuiController.java`

GUI controller for Invisible Mode, rendering locked bricks with 20% opacity and managing Level 4 transition.

### Level4GuiController.java
`src/main/java/com/comp2042/Level4GuiController.java`
    
GUI controller for Bomb Mode, displaying timer countdown, bomb notifications, and Level 5 unlock button.

### Level5GuiController.java
`src/main/java/com/comp2042/Level5GuiController.java`

GUI controller for Reverse Tetris, displaying boards cleared, blocks remaining, speed, and high score stats.

### MusicDirectory.java
`src/main/java/com/comp2042/MusicDirectory.java`

Singleton audio manager handling background music, sound effects, and volume controls. Implements master control toggle.

### ReverseBoard.java
`src/main/java/com/comp2042/ReverseBoard.java`

Board implementation for Level 5, starting 55% pre-filled with random blocks. Tracks board clears and increases difficulty.

### ReverseController.java
`src/main/java/com/comp2042/ReverseController.java`
    
Controller for Level 5 endless mode, handling board clear celebrations and refill logic.

### SpeedDemonBoard.java
`src/main/java/com/comp2042/SpeedDemonBoard.java`
    
Board implementation for Level 2 with standard Tetris rules. Tracks line clears for speed scaling in controller.

### SpeedDemonController.java
`src/main/java/com/comp2042/SpeedDemonController.java`
    
Controller for Level 2, implementing speed increase logic every 10 lines cleared.

### HomePage.fxml
`src/main/resources/HomePage.fxml`
    
Main menu layout with title, 5 navigation buttons (start, rules, settings, restart, quit), and background image.

### Level3Layout.fxml
`src/main/resources/Level3Layout.fxml`

Level 3 game layout with invisible mode label, preview panels, score display, and pause button.

### Level4Layout.fxml
`src/main/resources/Level4Layout.fxml`

Level 4 layout with timer display, bomb mode label, preview panels, score display, and quit button.

### Level5Layout.fxml
`src/main/resources/Level5Layout.fxml`

Level 5 layout with 3-column design: left stats (boards cleared, blocks remaining, speed), center game board, right info panel (previews, score, high score).

### SpeedDemonLayout.fxml
`src/main/resources/SpeedDemonLayout.fxml`

Level 2 layout identical to gameLayout but with Speed Demon title and different color scheme.

### home_buttons.css
`src/main/resources/home_buttons.css`

Stylesheet for home page buttons with hover effects (scale 1.08, glow border) and press animations (scale 0.95).

---

## Modified Java Classes
### GuiController.java
Changes Made:

1. Replaced plain Label scoreLabel with styled display using CSS classes
2. Added 3-piece preview system (preview1, preview2, preview3 GridPanes) replacing single next-brick display
3. Implemented showShapePickerPopup() for shapeshift overlay with 7 brick-type buttons
4. Added tryHold() method call on 'C' key press for hold/swap mechanic
5. Implemented hardDrop() on SHIFT key press, adding instant-drop functionality
6. Created showQuitPopup() with confirmation dialog replacing direct quit
7. Modified gameOver() to show "Play Again" / "Main Menu" choice instead of immediate redirect
8. Added computeGhostY() integration and ghost piece rendering via refreshGhostFromViewData()
9. Changed pause mechanism from simple toggle to visual dimming (setVisualPaused())
10. Implemented checkAndShowLevel2Button() to display upgrade button at 5000 points
11. Added spawnLabel to show remaining shapeshifts/swaps (5/5 → 4/5 → ... → 0/5)
12. Modified newGame() to reset spawn counter and refresh previews

Why Necessary:

Original code had no preview system, limiting strategic planning. No visual feedback for pause state (game looked same paused vs. playing). Lacked ghost piece for placement guidance (standard modern Tetris feature). Needed seamless level progression without exiting to menu. Original game over was abrupt; new flow provides player choice. Hold/swap and shapeshift are core differentiators for Level 1.

### SimpleBoard.java
Changes Made:

1. Added heldBrick field and tryHoldCurrent() method for hold/swap mechanic
2. Implemented swapCount tracking (max 5) with getRemainingSwaps() getter
3. Created shapeshiftTo(Brick newBrick) with wall-kick collision detection
4. Added upcomingBricks Queue and getUpcomingViewDataList() for 3-piece preview
5. Implemented computeGhostY() method for ghost piece calculation
6. Added hardDrop() method returning bonus score (2 points per cell)
7. Created level2Unlocked flag and checkLevelUp() for progression tracking
8. Modified createNewBrick() to enable hold (canHold = true) on each spawn
9. Enhanced newGame() to reset hold state, swap counter, and level flags

Why Necessary:

Original SimpleBoard was barebones; no hold mechanic (standard Tetris feature). Needed multi-piece preview for competitive-level strategy. Ghost piece calculation requires board-level logic (knows collision state). Level progression tracking belongs in board layer (model-view separation). Hard drop wasn't in original implementation but is expected in modern Tetris.

### Board.java (Interface)
Changes Made:

1. Added List<ViewData> getUpcomingViewDataList() method signature
2. Added int computeGhostY() method signature

Why Necessary:

Interface must define contracts for new features (preview, ghost). All board implementations (SimpleBoard, SpeedDemonBoard, etc.) need these methods. Ensures polymorphic behavior across different level board types.

### Score.java
Changes Made:

1. Added highScore field and getHighScore() getter
2. Implemented highScoreBroken flag to track when high score is exceeded
3. Modified add(int i) to check for high score break and set flag
4. Updated reset() to save high score before clearing current score

Why Necessary:

Original Score only tracked current game score. High score tracking is essential for Level 5's endless mode. Flag prevents sound effect from playing multiple times per game. Reset logic preserves high score across game sessions.

### Main.java
Changes Made:

1. Changed startup scene from gameLayout.fxml to HomePage.fxml
2. Added fullscreen enforcement: primaryStage.setFullScreen(true) and setFullScreenExitHint("")
3. Modified window size from 300×510 to 800×900

Why Necessary:

Original code started game immediately; needed home page for navigation. Larger window accommodates 3-piece preview and stats panels. Fullscreen mode provides immersive experience and hides OS distractions.

### MatrixOperations.java
Changes Made:

1. No functional changes to core methods (intersect, merge, checkRemoving)
2. Added comprehensive Javadoc comments for maintainability

Why Necessary:

Core collision and line-clearing logic was already correct. Comments improve code readability for future development.

### RandomBrickGenerator.java
Changes Made:

1. Modified constructor to pre-populate nextBricks with 2 initial bricks (was 1)
2. Updated to work with BombBrickGenerator and ReverseBoard implementations

Why Necessary:

3-piece preview requires queue to always have at least 3 elements. Level-specific generators extend this class; needed consistent interface.

### GameController.java
Changes Made:

1. Added shapeshiftTo(String type) method with collision checking
2. Implemented remainingSpawns tracking and useSpawn() decrement logic
3. Created tryHold() wrapper that enforces swap limit and updates GUI
4. Added hardDrop() method calling board's hard drop and refreshing UI
5. Modified onDownEvent() to display actual score bonus instead of ClearRow.getScoreBonus()
6. Implemented computeGhostY() and getBoardViewData() pass-through methods
7. Enhanced createNewGame() to reset spawn counter

Why Necessary:

Controller mediates between GUI and board; all new mechanics need controller methods. Spawn counting logic belongs in controller (presentation layer concern). Hard drop requires UI refresh after instant movement (not just board state change). Accurate score notifications require calculating delta (new - old score).

### ViewData.java
Changes Made:

1. Added Javadoc comments
2. No structural changes (class already had all necessary fields)

Why Necessary:

ViewData was already well-designed for passing brick state to GUI. Documentation improves maintainability.

### NotificationPanel.java
Changes Made:

1. Enhanced animation with ParallelTransition combining fade and translate. 
2. Modified duration from 1500ms to 2500ms for better readability.

Why Necessary:

Original animation was too fast; players missed score notifications. Longer animation with upward float effect is more noticeable.

---

## Unexpected Problems
### 1. JavaFX Scene Transition Memory Leaks
Problem: After 10+ level transitions, game performance degraded noticeably (frame drops from 60fps to ~40fps). Memory profiling revealed old scene graphs weren't being garbage collected.
   
Cause: FXML-loaded controllers retained references to previous scenes via event listeners. JavaFX doesn't automatically unbind listeners when scenes change.
   
Solution: Added explicit timeline cleanup: if (timeLine != null) { timeLine.stop(); timeLine = null; }. Removed event listeners before scene transitions. Used viewInitialized flag to prevent double-initialization in GUI controllers.

Outcome: Memory usage stabilized; no performance degradation over extended play sessions.

### 2. Concurrent Modification Exception in Sound Effect Cleanup
Problem: Occasionally crashed with ConcurrentModificationException in MusicDirectory when sound effects tried to remove themselves from soundEffectClips map during iteration.

Cause: LineListener called soundEffectClips.remove(key) while master control toggle was iterating over the map to stop all clips.

Solution: Synchronized the soundEffectClips.entrySet() loop in setMasterControl(). Changed cleanup logic to use Iterator.remove() instead of direct map modification. Added synchronized keyword to playSound() method.

Outcome: No more crashes; audio system stable even under stress testing (100+ sound effects triggered rapidly).

### 3. Brick Spawn Collision False Positives (Level 5)
Problem: In Reverse Tetris mode, game would occasionally trigger game over immediately after board clear, even though top rows were clear.
   
Cause: createNewBrick() was checking collision at default spawn point (3, 1) BEFORE accounting for the active brick's shape dimensions. I-brick (4-wide) would check collision at x=3, but actual cells occupied would be 3, 4, 5, 6 — causing false collision with pre-filled blocks at x=5, 6.
   
Solution: Modified ReverseBoard.fillBoardRandomly() to GUARANTEE top 15 rows are empty (TOP_CLEAR_ROWS = 15). Added spawn position adjustment in createNewBrick() — if center spawn (3,1) conflicts, tries offsets [-2, -1, +1, +2] horizontally. Changed spawn logic to calculate spawnCol = Math.max(0, width / 2 - 2) for centering.

Outcome: No more false game overs; all bricks spawn successfully even with high fill percentages (85%).

### 4. FXML Resource Loading Errors in JAR Build
Problem: Game worked perfectly in IntelliJ IDE but crashed on startup when exported as JAR (NullPointerException when loading FXML files).
   
Cause: Resource paths used absolute paths (/path/to/file.fxml) instead of class-relative paths. Works in IDE because files are in build directory, but fails in JAR because resources are in different location.
   
Solution: Changed all getClass().getResource("/file.fxml") to getClass().getResource("/file.fxml") (leading slash for root of classpath). Ensured all FXML files are in src/main/resources directory. Updated Image URLs in FXML to use @/image.jpg syntax.

Outcome: JAR builds successfully; game launches on any machine with Java 17+ installed.

### 5. Ghost Piece Z-Order Overlapping Issues
Problem: Ghost piece sometimes rendered on TOP of locked bricks instead of behind them, making board hard to read.
   
Cause: GridPane.add(ghost, col, row) adds children in order — ghosts added after background rectangles were rendered last (on top).
   
Solution: Changed ghost rendering to add rectangles first, then call ghost.toBack() to force behind existing children. Actually simplified to just ensure background is refreshed AFTER ghost is drawn, naturally stacking correctly.

Outcome: Ghost always renders behind locked bricks but in front of empty cells (correct visual hierarchy).

### 6. Timer Desync in Level 4 After Pause
Problem: After pausing Level 4, timer would jump forward by 1-2 seconds upon resume, effectively "stealing" time from player.
   
Cause: timerTimeline continued counting KeyFrame cycles even while paused; timeline wasn't actually stopped, just prevented from executing remainingSeconds-- via isPause check.
   
Solution: Modified timer to stop completely: if (timerTimeline != null) { timerTimeline.stop(); } in pause(). Resume restarts timeline: timerTimeline.play() in resume(). Removed isPause check from timer decrement logic (no longer needed).

Outcome: Timer pauses accurately; players get full 5 minutes of active gameplay.

---
#### Thanushyabbita Chandra

#### Student ID: 20611327

#### Course: COMP2042

#### Submission Date: 8/12/2025

#### Assignment: Tetris Game
