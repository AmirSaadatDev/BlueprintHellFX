package com.blueprinthell.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import com.blueprinthell.game.PacketManager;

public class Shop extends VBox {

    private HUD          hudRef;
    private PacketManager packetManager;
    private Runnable      onExit;

    private final Button btnOverclock;
    private final Button btnShield;
    private final Button btnFlush;
    private final Button btnExit;

    public Shop() {
        setAlignment(Pos.CENTER);
        setSpacing(22);
        setPrefSize(1280, 720);
        setVisible(false);
        setMouseTransparent(true);
        setStyle(
            "-fx-background-color: rgba(8,10,20,0.88); " +
            "-fx-padding: 50; " +
            "-fx-border-color: #44C28A; " +
            "-fx-border-width: 2; " +
            "-fx-border-radius: 18; " +
            "-fx-background-radius: 18;");

        DropShadow glow = new DropShadow(30, Color.web("#44C28A"));
        setEffect(glow);

        Label title = new Label("⚙  SHOP");
        title.setTextFill(Color.web("#44C28A"));
        title.setFont(Font.font("Consolas", 34));

        Label sub = new Label("Spend coins to activate power-ups");
        sub.setTextFill(Color.web("#555977"));
        sub.setFont(Font.font("Consolas", 14));

        btnOverclock = createBtn("⚡  Overclock  ·  3 coins  —  disable impact for 10 s",  "#409CFF", "#66c8ff");
        btnShield    = createBtn("🛡  Shield      ·  4 coins  —  disable collisions for 5 s","#8B5CF6", "#a78bfa");
        btnFlush     = createBtn("🔄  Flush       ·  5 coins  —  clear all noise packets",   "#F59E0B", "#fcd34d");
        btnExit      = createBtn("✕  Close shop",                                            "#374151", "#6B7280");

        getChildren().addAll(title, sub, btnOverclock, btnShield, btnFlush, btnExit);

        btnExit.setOnAction(e -> { if (onExit != null) onExit.run(); });
    }

    public void init() {
        btnOverclock.setOnAction(e -> {
            if (!check(3)) return;
            packetManager.setImpactDisabled(true);
            hudRef.activatePowerup("Overclock", 10_000);
            delay(10_000, () -> packetManager.setImpactDisabled(false));
        });
        btnShield.setOnAction(e -> {
            if (!check(4)) return;
            packetManager.setCollisionDisabled(true);
            hudRef.activatePowerup("Shield", 5_000);
            delay(5_000, () -> packetManager.setCollisionDisabled(false));
        });
        btnFlush.setOnAction(e -> {
            if (!check(5)) return;
            packetManager.clear();
            hudRef.activatePowerup("Flush", 0);
            hudRef.showMessage("🔄 Noise cleared!", Color.web("#fcd34d"));
        });
    }

    private boolean check(int cost) {
        if (hudRef == null || packetManager == null) return false;
        if (hudRef.spendCoins(cost)) return true;
        hudRef.showMessage("✕  Not enough coins", Color.web("#ff6666"));
        return false;
    }

    private void delay(long ms, Runnable task) {
        new Thread(() -> {
            try { Thread.sleep(ms); } catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
            javafx.application.Platform.runLater(task);
        }).start();
    }

    public void linkHUD(HUD hud)                  { this.hudRef = hud; }
    public void setPacketManager(PacketManager pm) { this.packetManager = pm; }
    public void setOnExit(Runnable cb)             { this.onExit = cb; }

    private Button createBtn(String text, String base, String hover) {
        Button btn = new Button(text);
        btn.setFont(Font.font("Consolas", 16));
        btn.setTextFill(Color.WHITE);
        btn.setPrefWidth(520);
        String s1 = "-fx-background-color:" + base  + ";-fx-background-radius:10;-fx-padding:12 20;-fx-cursor:hand;";
        String s2 = "-fx-background-color:" + hover + ";-fx-background-radius:10;-fx-padding:12 20;-fx-cursor:hand;";
        btn.setStyle(s1);
        btn.setOnMouseEntered(ev -> btn.setStyle(s2));
        btn.setOnMouseExited (ev -> btn.setStyle(s1));
        DropShadow sh = new DropShadow(8, Color.BLACK); btn.setEffect(sh);
        return btn;
    }
}