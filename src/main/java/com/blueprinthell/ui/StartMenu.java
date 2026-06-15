package com.blueprinthell.ui;

import com.blueprinthell.audio.SoundManager;
import com.blueprinthell.game.GameScreen;
import com.blueprinthell.game.PacketManager;
import com.blueprinthell.level.Level;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.util.Duration;

public class StartMenu {
    private final StackPane root = new StackPane();
    private final Stage stage;
    private final SoundManager soundManager;


    public StartMenu(Stage stage) {
        this.stage = stage;
        this.soundManager = SoundManager.getInstance();

        VBox v = new VBox(25);
        v.setAlignment(Pos.CENTER);
        v.setPadding(new Insets(50));
        v.setStyle("-fx-background-color: rgba(20,20,30,0.95); " +
                "-fx-background-radius: 25; " +
                "-fx-border-color: #66c8ff; " +
                "-fx-border-width: 3; " +
                "-fx-border-radius: 25;");

        DropShadow glow = new DropShadow();
        glow.setColor(Color.web("#66c8ff"));
        glow.setRadius(25);
        v.setEffect(glow);

        // Title
        Label title = new Label("🚀 Blueprint Hell");
        title.setTextFill(Color.web("#66c8ff"));
        title.setFont(Font.font("Consolas", 48));
        title.setEffect(new DropShadow(8, Color.BLACK));

        // Buttons
        Button start = createButton("Start", "#409CFF", "#66c8ff");
        Button levels = createButton("Levels", "#44C28A", "#66ff99");
        Button settings = createButton("Settings", "#F39C12", "#F1C40F");
        Button exit = createButton("Exit", "#FF4C4C", "#FF7C7C");

        start.setOnAction(e -> openGameScreen());
        levels.setOnAction(e -> openLevelSelect());
        settings.setOnAction(e -> openSettings());
        exit.setOnAction(e -> stage.close());

        v.getChildren().addAll(title, start, levels, settings, exit);
        root.getChildren().add(v);
    }

    private Button createButton(String text, String baseColor, String hoverColor) {
        Button btn = new Button(text);
        btn.setFont(Font.font("Consolas", 22));
        btn.setTextFill(Color.WHITE);
        btn.setStyle("-fx-background-color: " + baseColor + "; -fx-background-radius: 15; -fx-padding: 15 40 15 40;");

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.BLACK);
        shadow.setRadius(8);
        btn.setEffect(shadow);

        // Hover effect
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: " + hoverColor + "; -fx-background-radius: 15; -fx-padding: 15 40 15 40;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: " + baseColor + "; -fx-background-radius: 15; -fx-padding: 15 40 15 40;"));

        // Pulse animation
        ScaleTransition st = new ScaleTransition(Duration.millis(800), btn);
        st.setFromX(1);
        st.setFromY(1);
        st.setToX(1.05);
        st.setToY(1.05);
        st.setCycleCount(ScaleTransition.INDEFINITE);
        st.setAutoReverse(true);
        st.play();

        return btn;
    }

    private void openGameScreen() {
        HUD hud = new HUD();
        PacketManager pm = new PacketManager(hud,soundManager);
        GameScreen gs = new GameScreen(stage, pm, hud, soundManager);
        stage.setScene(gs.getScene());
    }

    private void openLevelSelect() {
        LevelSelect levelSelect = new LevelSelect(stage);
        stage.setScene(new Scene(levelSelect.getRoot(), 1280, 720));
    }


    private void openSettings() {
        stage.setScene(new Scene(new Settings(stage,soundManager).getRoot(), 1280, 720));
    }


    public StackPane getRoot() { return root; }
}

