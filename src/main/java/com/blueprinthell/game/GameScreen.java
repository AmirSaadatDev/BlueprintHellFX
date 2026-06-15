package com.blueprinthell.game;

import com.blueprinthell.audio.SoundManager;
import com.blueprinthell.level.Level;
import com.blueprinthell.level.LevelManager;
import com.blueprinthell.ui.HUD;
import com.blueprinthell.ui.Shop;
import com.blueprinthell.ui.StartMenu;
import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;
import javafx.stage.Stage;

public class GameScreen {

    private final Stage         stage;
    private final BoardView     boardView;
    private final HUD           hud;
    private final Shop          shop;
    private final SoundManager  soundManager;
    private final LevelManager  levelManager;
    private final PacketManager packetManager;

    /** full-screen transparent overlay used ONLY while a node is being dragged */
    private final Pane dragOverlay = new Pane();
    private final Pane leftPanel   = new Pane();
    private final Pane rightPanel  = new Pane();

    private boolean paused = false;
    private Scene   scene;

    // Constructor
    public GameScreen(Stage stage, PacketManager pm, HUD hud, SoundManager sound) {
        this.stage         = stage;
        this.packetManager = pm;
        this.hud           = hud;
        this.soundManager  = sound;
        this.boardView     = new BoardView(960, 720, packetManager);

        this.shop = new Shop();
        shop.linkHUD(hud);
        shop.setPacketManager(packetManager);
        shop.init();

        shop.setOnExit(() -> closeShop());

        boardView.setOnVictory(this::showVictoryOverlay);
        boardView.setOnDefeat(reason -> showDefeatOverlay(reason));

        this.levelManager = new LevelManager(boardView, packetManager);

        // Left panel
        leftPanel.setPrefWidth(320);
        leftPanel.setStyle(
            "-fx-background-color: #0b0d16;" +
            "-fx-border-color: #1e2236; -fx-border-width: 0 2 0 0;");

        Label panelTitle = new Label("🧩  Given Nodes");
        panelTitle.setStyle("-fx-text-fill: #66c8ff; -fx-font-size: 14; " +
                            "-fx-font-weight: bold; -fx-font-family: Consolas;");
        panelTitle.setLayoutX(16); panelTitle.setLayoutY(14);

        Label hint = new Label("Drag → board   S=Shop   ESC=Pause");
        hint.setStyle("-fx-text-fill: #333655; -fx-font-size: 11; -fx-font-family: Consolas;");
        hint.setLayoutX(10); hint.setLayoutY(696);
        leftPanel.getChildren().addAll(panelTitle, hint);

        // Right panel
        rightPanel.getChildren().addAll(boardView, hud, shop);

        // Shop toggle button (top-right, always visible)
        Button shopToggleBtn = new Button("🛒");
        shopToggleBtn.setStyle(
            "-fx-background-color: #1a1d2e; -fx-text-fill: #44C28A; " +
            "-fx-font-size: 18; -fx-background-radius: 50; " +
            "-fx-border-color: #44C28A; -fx-border-width: 1.5; -fx-border-radius: 50; " +
            "-fx-padding: 8 12; -fx-cursor: hand;");
        shopToggleBtn.setLayoutX(960 - 60);
        shopToggleBtn.setLayoutY(12);
        shopToggleBtn.setOnAction(e -> toggleShop());
        shopToggleBtn.setOnMouseEntered(e -> shopToggleBtn.setStyle(
            "-fx-background-color: #44C28A; -fx-text-fill: white; " +
            "-fx-font-size: 18; -fx-background-radius: 50; " +
            "-fx-border-color: #44C28A; -fx-border-width: 1.5; -fx-border-radius: 50; " +
            "-fx-padding: 8 12; -fx-cursor: hand;"));
        shopToggleBtn.setOnMouseExited(e -> shopToggleBtn.setStyle(
            "-fx-background-color: #1a1d2e; -fx-text-fill: #44C28A; " +
            "-fx-font-size: 18; -fx-background-radius: 50; " +
            "-fx-border-color: #44C28A; -fx-border-width: 1.5; -fx-border-radius: 50; " +
            "-fx-padding: 8 12; -fx-cursor: hand;"));
        rightPanel.getChildren().add(shopToggleBtn);

        dragOverlay.setPrefSize(1280, 720);
        dragOverlay.setMouseTransparent(true);  // only active during drag

        HBox root = new HBox();
        root.getChildren().addAll(leftPanel, rightPanel);

        StackPane sceneRoot = new StackPane();
        sceneRoot.getChildren().addAll(root, dragOverlay);

        scene = new Scene(sceneRoot, 1280, 720);
        try { scene.getStylesheets().add(
                getClass().getResource("/styles.css").toExternalForm()); }
        catch (Exception ignored) {}

        hud.setMouseTransparent(true);

        setupInput(scene);

        stage.setTitle("Blueprint Hell — Level 1");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.centerOnScreen();

        soundManager.playBackgroundMusic("/background.mp3");
        loadLevelIntoUI(1);

        new AnimationTimer() {
            public void handle(long now) {
                if (!paused) {
                    packetManager.updateForward();
                    hud.updateHUDFromPackets(packetManager);
                }
            }
        }.start();

        stage.show();
    }

    private void loadLevelIntoUI(int id) {
        leftPanel.getChildren().removeIf(n -> n instanceof DraggableNodeView);
        dragOverlay.getChildren().clear();

        levelManager.loadLevel(id);
        Level current = levelManager.getCurrentLevel();
        if (current == null) return;

        stage.setTitle("Blueprint Hell — Level " + id);

        // Tell BoardView how many relays are required this level
        boardView.setRequiredRelayCount(current.getGivenNodes().size());

        double startY = 55, gap = 95;
        for (int i = 0; i < current.getGivenNodes().size(); i++) {
            NodeModel n = current.getGivenNodes().get(i);
            spawnDraggableNode(n, 20, startY + i * gap);
        }
    }

    /**
     * Creates a draggable node card.
     * On press  → moves to dragOverlay (scene-root Pane) so it stays
     *             visible even when cursor crosses into the board area.
     * On drop   → if inside boardView, adds to board; else snaps back.
     */
    private void spawnDraggableNode(NodeModel node, double initX, double initY) {
        DraggableNodeView drag = new DraggableNodeView(node);
        drag.setLayoutX(initX);
        drag.setLayoutY(initY);
        leftPanel.getChildren().add(drag);

        final double[] lastScene = {0, 0};

        drag.setOnMousePressed(e -> {
            lastScene[0] = e.getSceneX();
            lastScene[1] = e.getSceneY();

            // Convert top-left of DraggableNodeView to scene coordinates
            javafx.geometry.Point2D pt = drag.localToScene(0, 0);
            leftPanel.getChildren().remove(drag);
            // dragOverlay is at scene (0,0) — layout coords = scene coords
            drag.setLayoutX(pt.getX());
            drag.setLayoutY(pt.getY());
            dragOverlay.setMouseTransparent(false);
            dragOverlay.getChildren().add(drag);
            drag.toFront();
            e.consume();
        });

        drag.setOnMouseDragged(e -> {
            double dx = e.getSceneX() - lastScene[0];
            double dy = e.getSceneY() - lastScene[1];
            drag.setLayoutX(drag.getLayoutX() + dx);
            drag.setLayoutY(drag.getLayoutY() + dy);
            lastScene[0] = e.getSceneX();
            lastScene[1] = e.getSceneY();
            // render() draws in local coords → always correct regardless of layoutX/Y
            drag.render();
            e.consume();
        });

        drag.setOnMouseReleased(e -> {
            dragOverlay.getChildren().remove(drag);
            dragOverlay.setMouseTransparent(true);

            // Board origin in scene coordinates
            javafx.geometry.Point2D boardOrigin = boardView.localToScene(0, 0);
            double nx = drag.getLayoutX() - boardOrigin.getX();
            double ny = drag.getLayoutY() - boardOrigin.getY();

            boolean insideBoard = nx >= 0 && nx <= boardView.getCanvasWidth()  - node.getWidth()
                    && ny >= 0 && ny <= boardView.getCanvasHeight() - node.getHeight();

            if (insideBoard) {
                // Set node's world position and add to board
                node.getPosition().setX(nx + node.getWidth()  / 2.0);
                node.getPosition().setY(ny + node.getHeight() / 2.0);
                boardView.addNode(node);
                // node is now on board — don't re-add drag view to leftPanel
            } else {
                // Snap back to original position in leftPanel
                drag.setLayoutX(initX);
                drag.setLayoutY(initY);
                drag.render();
                leftPanel.getChildren().add(drag);
            }
            e.consume();
        });
    }

    private void showDefeatOverlay(String reason) {
        // جلوگیری از باز شدن چند overlay
        rightPanel.getChildren().removeIf(n -> "defeatOverlay".equals(n.getUserData()));

        StackPane overlay = new StackPane();
        overlay.setUserData("defeatOverlay");
        overlay.setPrefSize(960, 720);
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.82);");
        overlay.setOpacity(0);

        VBox card = new VBox(18);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(460);
        card.setStyle(
                "-fx-background-color: #100d14; -fx-background-radius: 20; " +
                        "-fx-border-color: #ef4444; -fx-border-width: 2; " +
                        "-fx-border-radius: 20; -fx-padding: 42 50;");

        DropShadow redGlow = new DropShadow(35, Color.web("#ef4444"));
        card.setEffect(redGlow);

        // Icon + title
        Label icon = new Label("✕");
        icon.setFont(Font.font("Consolas", 48));
        icon.setTextFill(Color.web("#ef4444"));

        Label title = new Label("FAILED");
        title.setFont(Font.font("Consolas", 30));
        title.setTextFill(Color.web("#ef4444"));

        // Reason box
        Label reasonLabel = new Label(reason);
        reasonLabel.setFont(Font.font("Consolas", 14));
        reasonLabel.setTextFill(Color.web("#f87171"));
        reasonLabel.setWrapText(true);
        reasonLabel.setMaxWidth(380);
        reasonLabel.setStyle(
                "-fx-background-color: #1f0a0a; -fx-padding: 12 16; " +
                        "-fx-background-radius: 8; -fx-border-color: #7f1d1d; " +
                        "-fx-border-width: 1; -fx-border-radius: 8;");
        reasonLabel.setAlignment(Pos.CENTER);
        reasonLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        // Buttons
        Button restartBtn = overlayBtn("↺  Restart Level", "#ef4444", "#f87171");
        Button menuBtn    = overlayBtn("⌂  Main Menu",     "#374151", "#6B7280");

        int lvlId = levelManager.getCurrentLevel().getId();

        restartBtn.setOnAction(e -> {
            rightPanel.getChildren().remove(overlay);
            boardView.clear();
            loadLevelIntoUI(lvlId);
            boardView.resume();
        });
        menuBtn.setOnAction(e -> {
            com.blueprinthell.ui.StartMenu menu = new com.blueprinthell.ui.StartMenu(stage);
            stage.setScene(new Scene(menu.getRoot(), 1280, 720));
        });

        card.getChildren().addAll(icon, title, reasonLabel, restartBtn, menuBtn);
        overlay.getChildren().add(card);
        rightPanel.getChildren().add(overlay);

        // Shake animation on card before fade-in
        javafx.animation.TranslateTransition shake =
                new javafx.animation.TranslateTransition(Duration.millis(60), card);
        shake.setFromX(-10); shake.setToX(10);
        shake.setCycleCount(5); shake.setAutoReverse(true);

        FadeTransition ft = new FadeTransition(Duration.millis(250), overlay);
        ft.setFromValue(0); ft.setToValue(1);
        ft.setOnFinished(ev -> shake.play());
        ft.play();
    }

    private void showVictoryOverlay() {
        StackPane overlay = new StackPane();
        overlay.setPrefSize(960, 720);
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.75);");
        overlay.setOpacity(0);

        VBox card = new VBox(18);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(420);
        card.setStyle(
            "-fx-background-color: #0d1120; -fx-background-radius: 20; " +
            "-fx-border-color: #44C28A; -fx-border-width: 2; " +
            "-fx-border-radius: 20; -fx-padding: 42 50;");
        card.setEffect(new DropShadow(30, Color.web("#44C28A")));

        int lvlId = levelManager.getCurrentLevel().getId();
        Level next = levelManager.getNextLevel();

        Label title = new Label(next != null ? "✓  Level " + lvlId + " Complete!" : "🏆  All Levels Done!");
        title.setFont(Font.font("Consolas", 28));
        title.setTextFill(Color.web("#44C28A"));

        Button nextBtn    = overlayBtn("▶  Next Level",  "#44C28A", "#66ff99");
        Button restartBtn = overlayBtn("↺  Restart",     "#409CFF", "#66c8ff");
        Button menuBtn    = overlayBtn("⌂  Main Menu",   "#374151", "#6B7280");

        nextBtn.setDisable(next == null);

        nextBtn.setOnAction(e -> {
            rightPanel.getChildren().remove(overlay);
            loadLevelIntoUI(next.getId());
        });
        restartBtn.setOnAction(e -> {
            rightPanel.getChildren().remove(overlay);
            loadLevelIntoUI(lvlId);
        });
        menuBtn.setOnAction(e -> {
            com.blueprinthell.ui.StartMenu menu = new com.blueprinthell.ui.StartMenu(stage);
            stage.setScene(new Scene(menu.getRoot(), 1280, 720));
        });

        card.getChildren().addAll(title, nextBtn, restartBtn, menuBtn);
        overlay.getChildren().add(card);
        rightPanel.getChildren().add(overlay);

        FadeTransition ft = new FadeTransition(Duration.millis(300), overlay);
        ft.setFromValue(0); ft.setToValue(1); ft.play();
    }

    private Button overlayBtn(String text, String base, String hover) {
        Button b = new Button(text);
        b.setFont(Font.font("Consolas", 16));
        b.setTextFill(Color.WHITE);
        b.setPrefWidth(270);
        String s1 = "-fx-background-color:" + base  + ";-fx-background-radius:10;-fx-padding:11 0;-fx-cursor:hand;";
        String s2 = "-fx-background-color:" + hover + ";-fx-background-radius:10;-fx-padding:11 0;-fx-cursor:hand;";
        b.setStyle(s1);
        b.setOnMouseEntered(e -> b.setStyle(s2));
        b.setOnMouseExited (e -> b.setStyle(s1));
        return b;
    }

    // ── Shop ───────────────────────────────────────────────────────
    private void openShop() {
        boardView.pause();
        shop.setVisible(true);
        shop.setMouseTransparent(false);
        paused = true;
        hud.showMessage("⚙  Shop  —  S or 🛒 to close");
    }

    private void closeShop() {
        boardView.resume();
        shop.setVisible(false);
        shop.setMouseTransparent(true);
        paused = false;
        hud.hideMessage();
    }

    private void toggleShop() {
        if (paused && shop.isVisible()) closeShop();
        else if (!paused)              openShop();
    }

    private void setupInput(Scene scene) {
        scene.setOnKeyPressed(e -> {
            if      (e.getCode() == KeyCode.S)      toggleShop();
            else if (e.getCode() == KeyCode.ESCAPE) {
                if (shop.isVisible()) closeShop();
                else togglePause();
            }
            else if (e.getCode() == KeyCode.RIGHT) levelManager.forwardTime();
            else if (e.getCode() == KeyCode.LEFT)  levelManager.backwardTime();
            else if (e.getCode() == KeyCode.R) {
                loadLevelIntoUI(levelManager.getCurrentLevel().getId());
            }
            else if (e.getCode() == KeyCode.N) {
                Level next = levelManager.getNextLevel();
                if (next != null) loadLevelIntoUI(next.getId());
                else hud.showMessage("🏆 All levels complete!");
            }
        });
    }

    private void togglePause() {
        paused = !paused;
        if (paused) { boardView.pause();  hud.showMessage("⏸ Paused — ESC to resume"); }
        else        { boardView.resume(); hud.hideMessage(); }
    }

    public Scene getScene() { return scene; }
}