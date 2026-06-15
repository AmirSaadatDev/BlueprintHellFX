package com.blueprinthell.game;

import com.blueprinthell.util.Vector2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Packet {
    private final ConnectorModel connector;
    private double x, y;
    private double t = 0.0;
    private final Color color;
    private boolean active = true;

    public Packet(ConnectorModel connector, Color color) {
        this.connector = connector;
        this.color     = color;
        Vector2D start = connector.pointAt(0);
        this.x = start.getX();
        this.y = start.getY();
    }

    public ConnectorModel getConnector() { return connector; }

    public void update(double deltaT) {
        if (!active) return;
        t += deltaT;
        if (t >= 1.0) { t = 1.0; active = false; }
        Vector2D pos = connector.pointAt(t);
        x = pos.getX();
        y = pos.getY();
    }

    public void rewind(double deltaT) {
        t -= deltaT;
        if (t < 0) t = 0;
        Vector2D pos = connector.pointAt(t);
        x = pos.getX();
        y = pos.getY();
        active = true;
    }

    public void render(GraphicsContext gc) {
        if (!active) return;

        // Outer glow
        gc.setGlobalAlpha(0.25);
        gc.setFill(color);
        gc.fillOval(x - 10, y - 10, 20, 20);
        gc.setGlobalAlpha(1.0);

        // Body
        gc.setFill(color);
        gc.fillOval(x - 5, y - 5, 10, 10);

        // Specular highlight
        gc.setFill(Color.web("#ffffff99"));
        gc.fillOval(x - 3, y - 5, 3, 3);
    }

    public boolean isActive() { return active; }
    public double  getT()     { return t; }
}