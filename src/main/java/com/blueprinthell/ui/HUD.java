package com.blueprinthell.ui;

import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import com.blueprinthell.game.Packet;
import com.blueprinthell.game.PacketManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HUD extends StackPane {

    private Label infoLabel;
    private Label statsLabel;
    private double coins = 0;
    private double packetLoss = 0;
    private double progress = 0;
    private double wireLength = 100;
    private Map<String, Long> activePowerups = new HashMap<>();

    public HUD() {
        setPrefSize(1280, 720);
        setAlignment(Pos.TOP_CENTER);
        setStyle("-fx-background-color: transparent;");

        DropShadow hudShadow = new DropShadow();
        hudShadow.setColor(Color.rgb(0, 100, 255, 0.3));
        hudShadow.setRadius(15);
        hudShadow.setSpread(0.1);
        setEffect(hudShadow);

        infoLabel = new Label("");
        infoLabel.setTextFill(Color.web("#66ffcc"));
        infoLabel.setFont(Font.font("Consolas", 22));
        infoLabel.setVisible(false);
        infoLabel.setAlignment(Pos.TOP_RIGHT);

        Glow messageGlow = new Glow();
        messageGlow.setLevel(0.8);
        infoLabel.setEffect(messageGlow);

        statsLabel = new Label();
        statsLabel.setTextFill(Color.web("#e6f7ff"));
        statsLabel.setFont(Font.font("Consolas", 18));
        statsLabel.setTranslateX(-20);
        statsLabel.setTranslateY(20);
        statsLabel.setStyle(
                "-fx-background-color: rgba(15, 30, 60, 0.85); " +
                        "-fx-background-radius: 15; " +
                        "-fx-padding: 12 20 12 20; " +
                        "-fx-border-color: #409CFF; " +
                        "-fx-border-width: 2; " +
                        "-fx-border-radius: 15;"
        );

        DropShadow statsShadow = new DropShadow();
        statsShadow.setColor(Color.rgb(64, 156, 255, 0.5));
        statsShadow.setRadius(10);
        statsShadow.setOffsetY(3);
        statsLabel.setEffect(statsShadow);

        getChildren().addAll(statsLabel, infoLabel);
        updateHUD();
    }

    public void updateHUD() {
        String statsText = String.format(
                "💰 Coins: %.0f    📦 Loss: %.0f%%    ⏳ Progress: %.1f%%    🔌 Wire: %.0f%%",
                coins, packetLoss, progress, wireLength
        );

        statsLabel.setText(statsText);
    }

    public void addCoins(double amount) {
        coins += amount;
        if (amount > 0) {
            showTempMessage("+" + (int)amount + " Coins!", Color.GOLD, 1500);
        }
        updateHUD();
    }

    public void activatePowerup(String name, long durationMillis) {
        activePowerups.put(name, System.currentTimeMillis() + durationMillis);
        showMessage("✨ " + name + " Activated!", Color.web("#66ffcc"));
    }

    public void updatePowerups() {
        long now = System.currentTimeMillis();
        activePowerups.entrySet().removeIf(e -> e.getValue() < now);
    }

    public boolean spendCoins(double cost) {
        if (coins >= cost) {
            coins -= cost;
            showTempMessage("-" + (int)cost + " Coins", Color.web("#ff6666"), 1200);
            updateHUD();
            return true;
        }
        return false;
    }

    public void setPacketLoss(double value) {
        packetLoss = value;
        updateHUD();
    }

    public void setProgress(double value) {
        progress = value;
        updateHUD();
    }

    public void setWireLength(double value) {
        wireLength = value;
        updateHUD();
    }

    public void showMessage(String message) {
        showMessage(message, Color.web("#66ffcc"));
    }

    public void showMessage(String message, Color color) {
        infoLabel.setText(message);
        infoLabel.setTextFill(color);
        infoLabel.setVisible(true);
        infoLabel.setTranslateY(80);
        infoLabel.setTranslateX(-20);

        FadeTransition ft = new FadeTransition(Duration.seconds(3), infoLabel);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);
        ft.setOnFinished(e -> infoLabel.setVisible(false));
        ft.play();
    }

    private void showTempMessage(String message, Color color, int duration) {
        Label tempLabel = new Label(message);
        tempLabel.setTextFill(color);
        tempLabel.setFont(Font.font("Consolas", 16));
        tempLabel.setStyle(
                "-fx-background-color: rgba(0, 0, 0, 0.7); " +
                        "-fx-background-radius: 10; " +
                        "-fx-padding: 5 10 5 10;"
        );

        tempLabel.setTranslateX(-20);
        tempLabel.setTranslateY(100);

        getChildren().add(tempLabel);

        FadeTransition ft = new FadeTransition(Duration.millis(duration), tempLabel);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);
        ft.setOnFinished(e -> getChildren().remove(tempLabel));
        ft.play();
    }

    public void hideMessage() {
        infoLabel.setVisible(false);
    }

    public double getCoins() {
        return coins;
    }

    public StackPane getRoot() {
        return this;
    }

    public void setProgressFromPackets(List<Packet> packets) {
        if (packets != null && !packets.isEmpty()) {
            double sumT = 0;
            for (Packet p : packets) sumT += p.getT();
            progress = (sumT / packets.size()) * 100;
            updateHUD();
        }
    }

    public void updateHUDFromPackets(PacketManager pm) {
        if (pm != null) {
            progress = pm.getProgress();
            packetLoss = pm.getPacketLoss();
            updateHUD();
        }
    }
}