package com.blueprinthell.game;

import com.blueprinthell.util.Vector2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.text.Font;
import java.util.ArrayList;
import java.util.List;

public class NodeModel {
    private final Vector2D position;
    private Color color;
    private final double width = 120, height = 60;
    private final String name;

    private final List<Port> inputs  = new ArrayList<>();
    private final List<Port> outputs = new ArrayList<>();

    public NodeModel(String name, double x, double y) {
        this(name, x, y, Color.web("#2c2f3a"));
    }

    public NodeModel(String name, double x, double y, Color color) {
        this.position = new Vector2D(x, y);
        this.name     = name;
        this.color    = color;
        setupPorts();
    }

    private void setupPorts() {
        double hw = width / 2.0;
        if (name.equalsIgnoreCase("start")) {
            outputs.add(new Port(this, Port.PortType.OUTPUT, hw, 0));
        } else if (name.equalsIgnoreCase("end")) {
            inputs.add(new Port(this, Port.PortType.INPUT, -hw, 0));
        } else {
            inputs.add(new Port(this, Port.PortType.INPUT, -hw, 0));
            outputs.add(new Port(this, Port.PortType.OUTPUT, hw, 0));
        }
    }

    public Vector2D getPosition()  { return position; }
    public double getCenterX()     { return position.getX(); }
    public double getCenterY()     { return position.getY(); }
    public double getX()           { return position.getX() - width  / 2.0; }
    public double getY()           { return position.getY() - height / 2.0; }
    public double getWidth()       { return width; }
    public double getHeight()      { return height; }
    public String getName()        { return name; }
    public Paint  getColor()       { return color; }
    public List<Port> getInputs()  { return inputs; }
    public List<Port> getOutputs() { return outputs; }
    public void update() {}

    public void render(GraphicsContext gc) {
        double dx = getX(), dy = getY();
        boolean isStart = name.equalsIgnoreCase("start");
        boolean isEnd   = name.equalsIgnoreCase("end");

        // Outer glow for Start / End
        if (isStart || isEnd) {
            gc.setFill(isStart ? Color.web("#44C28A33") : Color.web("#FF555533"));
            gc.fillRoundRect(dx - 7, dy - 7, width + 14, height + 14, 20, 20);
        }

        // Body
        Color body = isStart ? Color.web("#1a3a2a")
                : isEnd   ? Color.web("#3a1a1a")
                : color;
        gc.setFill(body);
        gc.fillRoundRect(dx, dy, width, height, 12, 12);

        // Border
        Color border = isStart ? Color.web("#44C28A")
                : isEnd   ? Color.web("#FF6666")
                : Color.web("#4b5568");
        gc.setStroke(border);
        gc.setLineWidth(2);
        gc.strokeRoundRect(dx, dy, width, height, 12, 12);

        // Header bar
        gc.setFill(isStart ? Color.web("#44C28A22")
                : isEnd   ? Color.web("#FF666622")
                : Color.web("#ffffff0d"));
        gc.fillRoundRect(dx + 2, dy + 2, width - 4, 18, 8, 8);

        // Label
        gc.setFill(Color.web("#e2e8f0"));
        gc.setFont(Font.font("Consolas", 13));
        double tw = name.length() * 7.5;
        gc.fillText(name, dx + (width - tw) / 2, dy + height / 2 + 5);

        for (Port p : inputs)  p.render(gc);
        for (Port p : outputs) p.render(gc);
    }
}