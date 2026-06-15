package com.blueprinthell.game;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class DraggableNodeView extends Pane {
    private final NodeModel node;
    private final Canvas    canvas;

    public DraggableNodeView(NodeModel node) {
        this.node   = node;
        this.canvas = new Canvas(node.getWidth(), node.getHeight());
        setPrefSize(node.getWidth(), node.getHeight());
        setMinSize (node.getWidth(), node.getHeight());
        setMaxSize (node.getWidth(), node.getHeight());
        getChildren().add(canvas);
        render();
    }

    /**
     * Draws the node in LOCAL canvas coordinates (0,0)→(width,height).
     * Never reads layoutX/layoutY — those are for Pane positioning only.
     */
    public void render() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double w = node.getWidth();
        double h = node.getHeight();
        gc.clearRect(0, 0, w, h);

        // body
        gc.setFill(node.getColor());
        gc.fillRoundRect(2, 2, w - 4, h - 4, 10, 10);
        gc.setStroke(Color.web("#4b4f5d"));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(2, 2, w - 4, h - 4, 10, 10);

        // header strip
        gc.setFill(Color.web("#3b3f4799"));
        gc.fillRoundRect(8, 8, w - 16, 14, 4, 4);

        // label
        String name = node.getName().isEmpty() ? "Node" : node.getName();
        gc.setFill(Color.web("#cdd6f4"));
        gc.setFont(Font.font("Consolas", 13));
        gc.fillText(name, 10, h / 2 + 5);

        // port indicators
        gc.setFill(Color.web("#409CFF"));
        gc.fillOval(-5, h / 2 - 5, 10, 10);          // input (left)
        gc.setFill(Color.web("#44C28A"));
        gc.fillOval(w - 5, h / 2 - 5, 10, 10);       // output (right)
    }

    public NodeModel getNodeModel() { return node; }
}