package com.blueprinthell.game;

import com.blueprinthell.util.Vector2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.CubicCurve;

public class ConnectorModel {
    private final NodeModel  from, to;
    private final CubicCurve curve;

    public ConnectorModel(NodeModel from, NodeModel to) {
        this.from  = from;
        this.to    = to;
        this.curve = new CubicCurve();
        updateCurve();
    }

    public NodeModel  getFrom()  { return from; }
    public NodeModel  getTo()    { return to; }
    public CubicCurve getView()  { return curve; }

    public void updateCurve() {
        double sx = from.getCenterX(), sy = from.getCenterY();
        double ex = to.getCenterX(),   ey = to.getCenterY();
        double dx = Math.abs(ex - sx);
        curve.setStartX(sx);  curve.setStartY(sy);
        curve.setEndX(ex);    curve.setEndY(ey);
        curve.setControlX1(sx + dx * 0.45); curve.setControlY1(sy);
        curve.setControlX2(ex - dx * 0.45); curve.setControlY2(ey);
    }

    public Vector2D pointAt(double t) {
        double x0 = curve.getStartX(),    y0 = curve.getStartY();
        double x1 = curve.getControlX1(), y1 = curve.getControlY1();
        double x2 = curve.getControlX2(), y2 = curve.getControlY2();
        double x3 = curve.getEndX(),      y3 = curve.getEndY();
        double u = 1 - t, uu = u*u, uuu = uu*u, tt = t*t, ttt = tt*t;
        double x = uuu*x0 + 3*uu*t*x1 + 3*u*tt*x2 + ttt*x3;
        double y = uuu*y0 + 3*uu*t*y1 + 3*u*tt*y2 + ttt*y3;
        return new Vector2D(x, y);
    }

    public void render(GraphicsContext gc) {
        updateCurve();
        gc.setStroke(Color.web("#6fd1ff"));
        gc.setLineWidth(3);
        gc.beginPath();
        gc.moveTo(curve.getStartX(), curve.getStartY());
        gc.bezierCurveTo(
            curve.getControlX1(), curve.getControlY1(),
            curve.getControlX2(), curve.getControlY2(),
            curve.getEndX(),      curve.getEndY());
        gc.stroke();
    }
}