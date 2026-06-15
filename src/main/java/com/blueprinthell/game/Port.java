package com.blueprinthell.game;

import com.blueprinthell.util.Vector2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.Objects;

public class Port {
    public enum PortType { INPUT, OUTPUT }

    private final NodeModel parent;
    private final PortType  type;
    private final double    offsetX, offsetY;
    private final double    radius = 12;
    private Color           fillColor;
    private static int      nextId = 0;
    private final int       id;
    private boolean         connected = false;

    public Port(NodeModel parent, PortType type, double offsetX, double offsetY) {
        this.id      = nextId++;
        this.parent  = parent;
        this.type    = type;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        fillColor = Math.random() < 0.5 ? Color.web("#409CFF") : Color.web("#44C28A");
    }

    public int       getId()              { return id; }
    public NodeModel getParent()          { return parent; }
    public boolean   isOutput()           { return type == PortType.OUTPUT; }
    public boolean   isInput()            { return type == PortType.INPUT; }
    public boolean   isConnected()        { return connected; }
    public void      setConnected(boolean v) { connected = v; }

    @Override public int hashCode()              { return Objects.hash(id); }
    @Override public boolean equals(Object obj)  {
        if (this == obj) return true;
        if (!(obj instanceof Port)) return false;
        return id == ((Port) obj).id;
    }

    public Vector2D getGlobalPosition() {
        double px = parent.getX(), py = parent.getY();
        double w  = parent.getWidth(), h = parent.getHeight();
        return new Vector2D(px + (isInput() ? 0 : w), py + h / 2.0);
    }

    public boolean contains(double mx, double my) {
        Vector2D p = getGlobalPosition();
        double dx = mx - p.getX(), dy = my - p.getY();
        return dx * dx + dy * dy <= radius * radius;
    }

    public void render(GraphicsContext gc) {
        Vector2D p    = getGlobalPosition();
        double   size = radius * 2;
        Color    base = connected ? Color.web("#FFD700")
                      : isInput() ? Color.web("#409CFF")
                      : Color.web("#44C28A");
        Color    glow = connected ? Color.web("#FFD70066")
                      : isInput() ? Color.web("#409CFF66")
                      : Color.web("#44C28A66");

        // glow ring
        gc.setFill(glow);
        gc.fillOval(p.getX() - radius - 4, p.getY() - radius - 4,
                    (radius + 4) * 2, (radius + 4) * 2);
        // fill
        gc.setFill(base);
        gc.fillOval(p.getX() - radius, p.getY() - radius, size, size);
        // border
        gc.setStroke(Color.web("#ffffff55"));
        gc.setLineWidth(1.5);
        gc.strokeOval(p.getX() - radius, p.getY() - radius, size, size);
    }
}