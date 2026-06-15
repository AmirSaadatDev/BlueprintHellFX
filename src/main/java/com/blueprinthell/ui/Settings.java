package com.blueprinthell.ui;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;
import com.blueprinthell.audio.SoundManager;


public class Settings {
    private final StackPane root = new StackPane();
    private final Stage stage;
    private final SoundManager soundManager;

    public Settings(Stage stage, SoundManager soundManager) {
        this.stage = stage;
        this.soundManager = SoundManager.getInstance();

        VBox v = new VBox(25);
        v.setAlignment(Pos.CENTER);
        v.setPadding(new Insets(40));
        v.setStyle("-fx-background-color: rgba(20,20,30,0.95); " +
                "-fx-background-radius: 25; " +
                "-fx-border-color: #66c8ff; " +
                "-fx-border-width: 3; " +
                "-fx-border-radius: 25;");

        DropShadow glow = new DropShadow();
        glow.setColor(Color.web("#66c8ff"));
        glow.setRadius(25);
        v.setEffect(glow);

        Label title = new Label("⚙️ Settings");
        title.setTextFill(Color.web("#66c8ff"));
        title.setFont(Font.font("Consolas", 38));
        DropShadow titleShadow = new DropShadow();
        titleShadow.setColor(Color.BLACK);
        titleShadow.setRadius(6);
        title.setEffect(titleShadow);

        Label volLabel = new Label("Volume");
        volLabel.setTextFill(Color.WHITE);
        volLabel.setFont(Font.font("Consolas", 20));

        Slider vol = new Slider(0, 1, soundManager.getVolume());
        vol.setShowTickLabels(true);
        vol.setShowTickMarks(true);
        vol.setMajorTickUnit(0.25);
        vol.setBlockIncrement(0.05);
        vol.setStyle("-fx-control-inner-background: #333333; " +
                "-fx-padding: 10; " +
                "-fx-background-radius: 12;");

        vol.valueProperty().addListener((obs, oldVal, newVal) -> {
            soundManager.setVolume(newVal.doubleValue());
        });

        vol.setOnMouseEntered(e -> vol.setStyle("-fx-control-inner-background: #409CFF; -fx-background-radius: 12; -fx-padding: 10;"));
        vol.setOnMouseExited(e -> vol.setStyle("-fx-control-inner-background: #333333; -fx-background-radius: 12; -fx-padding: 10;"));

        Button back = new Button("← Back");
        styleButton(back, "#409CFF", "#66c8ff");

        back.setOnAction(e -> {
            StartMenu menu = new StartMenu(stage);
            stage.setScene(new Scene(menu.getRoot(), 1280, 720));
        });

        v.getChildren().addAll(title, volLabel, vol, back);
        root.getChildren().add(v);

        FadeTransition ft = new FadeTransition(Duration.millis(600), v);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    private void styleButton(Button btn, String baseColor, String hoverColor) {
        btn.setFont(Font.font("Consolas", 18));
        btn.setTextFill(Color.WHITE);
        btn.setStyle("-fx-background-color: " + baseColor + "; -fx-background-radius: 15; -fx-padding: 12 30 12 30;");
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.BLACK);
        shadow.setRadius(8);
        btn.setEffect(shadow);

        InnerShadow innerGlow = new InnerShadow();
        innerGlow.setColor(Color.web("#66c8ff"));
        innerGlow.setRadius(10);

        // Hover effect
        btn.setOnMouseEntered(e -> {
            btn.setStyle("-fx-background-color: " + hoverColor + "; -fx-background-radius: 15; -fx-padding: 12 30 12 30;");
            btn.setEffect(innerGlow);
        });
        btn.setOnMouseExited(e -> {
            btn.setStyle("-fx-background-color: " + baseColor + "; -fx-background-radius: 15; -fx-padding: 12 30 12 30;");
            btn.setEffect(shadow);
        });

        ScaleTransition st = new ScaleTransition(Duration.millis(800), btn);
        st.setFromX(1);
        st.setFromY(1);
        st.setToX(1.05);
        st.setToY(1.05);
        st.setCycleCount(Animation.INDEFINITE);
        st.setAutoReverse(true);
        st.play();
    }

    public StackPane getRoot() {
        return root;
    }
}
