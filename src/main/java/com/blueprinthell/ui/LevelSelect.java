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

public class LevelSelect {
    private final StackPane root = new StackPane();
    private final Stage stage;

    public LevelSelect(Stage stage) {
        this.stage = stage;

        VBox vbox = new VBox(25);
        vbox.setAlignment(Pos.CENTER);
        vbox.setPadding(new Insets(40));
        vbox.setStyle("-fx-background-color: rgba(20,20,30,0.95); " +
                "-fx-background-radius: 25; " +
                "-fx-border-color: #66c8ff; " +
                "-fx-border-width: 3; " +
                "-fx-border-radius: 25;");

        DropShadow glow = new DropShadow();
        glow.setColor(Color.web("#66c8ff"));
        glow.setRadius(25);
        vbox.setEffect(glow);

        Label title = new Label("🎯 Select Level");
        title.setTextFill(Color.web("#66c8ff"));
        title.setFont(Font.font("Consolas", 38));
        title.setEffect(new DropShadow(8, Color.BLACK));

        // Buttons for 1–5 levels
        VBox levelButtons = new VBox(15);
        levelButtons.setAlignment(Pos.CENTER);
        for (int i = 1; i <= 5; i++) {
            Button levelBtn = createButton("Level " + i, "#409CFF", "#66c8ff");
            int finalI = i;
            levelBtn.setOnAction(e -> startLevel(finalI));
            levelButtons.getChildren().add(levelBtn);
        }

        Button back = createButton("← Back", "#FF4C4C", "#FF7C7C");
        back.setOnAction(e -> {
            StartMenu menu = new StartMenu(stage);
            stage.setScene(new Scene(menu.getRoot(), 1280, 720));
        });

        vbox.getChildren().addAll(title, levelButtons, back);
        root.getChildren().add(vbox);
    }

    private Button createButton(String text, String baseColor, String hoverColor) {
        Button btn = new Button(text);
        btn.setFont(Font.font("Consolas", 22));
        btn.setTextFill(Color.WHITE);
        btn.setStyle("-fx-background-color: " + baseColor + "; -fx-background-radius: 15; -fx-padding: 12 40 12 40;");
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.BLACK);
        shadow.setRadius(8);
        btn.setEffect(shadow);

        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: " + hoverColor + "; -fx-background-radius: 15; -fx-padding: 12 40 12 40;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: " + baseColor + "; -fx-background-radius: 15; -fx-padding: 12 40 12 40;"));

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

    private void startLevel(int levelNumber) {
        SoundManager sound = SoundManager.getInstance();
        HUD hud = new HUD();
        PacketManager pm = new PacketManager(hud, sound);
        GameScreen gs = new GameScreen(stage, pm, hud, sound);
        stage.setScene(gs.getScene());
    }

    public StackPane getRoot() {
        return root;
    }
}