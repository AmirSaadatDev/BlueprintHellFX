package com.blueprinthell.game;

import com.blueprinthell.util.Vector2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

public class Connection {
    private final Port  from;
    private final Port  to;
    private final Color color;
    private final List<Double> packetPositions = new ArrayList<>();
    private double packetT = -1;

    public void spawnPacket() { packetT = 0.0; }

    public Connection(Port from, Port to, Color color) {
        this.from  = from;
        this.to    = to;
        this.color = color == null ? Color.web("#6fd1ff") : color;
    }

    public Port getFrom() { return from; }
    public Port getTo()   { return to;   }

    /** Called each frame by PacketManager to update where packets are */
    public void clearPacketPositions()          { packetPositions.clear(); }
    public void addPacketPosition(double t)     { packetPositions.add(t);  }
    public void updatePacket(double speed) {
        if (packetT < 0 || packetT >= 1.0) return;
        packetT += speed;
        if (packetT > 1.0) packetT = 1.0;
    }

    // ── Bezier helpers ────────────────────────────────────────────
    private double[] controlPoints() {
        Vector2D s = from.getGlobalPosition();
        Vector2D e = to.getGlobalPosition();
        double dx = Math.abs(e.getX() - s.getX());
        double c1x = s.getX() + Math.max(40, dx * 0.35);
        double c2x = e.getX() - Math.max(40, dx * 0.35);
        return new double[]{ s.getX(), s.getY(), c1x, s.getY(),
                             c2x, e.getY(), e.getX(), e.getY() };
    }

    private double[] pointAt(double t, double[] cp) {
        double u   = 1 - t,  uu  = u*u,  uuu = uu*u;
        double tt  = t*t,    ttt = tt*t;
        double x = uuu*cp[0] + 3*uu*t*cp[2] + 3*u*tt*cp[4] + ttt*cp[6];
        double y = uuu*cp[1] + 3*uu*t*cp[3] + 3*u*tt*cp[5] + ttt*cp[7];
        return new double[]{x, y};
    }

    /** Gaussian bump: wide soft hill, max = peakWidth, base = baseWidth */
    private double bulgeWidth(double segT, double baseWidth, double peakWidth, double sigma) {
        double w = baseWidth;
        for (double pt : packetPositions) {
            double dist = segT - pt;
            double bump = (peakWidth - baseWidth) * Math.exp(-(dist * dist) / (2 * sigma * sigma));
            w = Math.max(w, baseWidth + bump);
        }
        return w;
    }

    public void prepareForRender() {
        clearPacketPositions();
        if (packetT >= 0 && packetT <= 1.0) addPacketPosition(packetT);
    }

    public void render(GraphicsContext gc) {
        double[] cp       = controlPoints();
        int      segments = 60;          // smoothness
        double   base     = 3.5;         // normal wire width
        double   peak     = 13.0;        // max bulge width
        double sigma = 0.025;       // how wide the bump spreads (lower = tighter)

        double[] prev = pointAt(0, cp);

        for (int i = 1; i <= segments; i++) {
            double t    = (double) i / segments;
            double tMid = (t + (double)(i-1)/segments) / 2.0;
            double[] cur = pointAt(t, cp);

            double lw = bulgeWidth(tMid, base, peak, sigma);

            // Outer glow for the bulge part
            if (lw > base + 0.5) {
                gc.setStroke(color.deriveColor(0, 1, 1, 0.18));
                gc.setLineWidth(lw + 7);
                gc.beginPath();
                gc.moveTo(prev[0], prev[1]);
                gc.lineTo(cur[0],  cur[1]);
                gc.stroke();
            }

            // Main wire segment
            gc.setStroke(lw > base + 0.5
                ? color.brighter().interpolate(Color.WHITE, 0.25)
                : color);
            gc.setLineWidth(lw);
            gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
            gc.beginPath();
            gc.moveTo(prev[0], prev[1]);
            gc.lineTo(cur[0],  cur[1]);
            gc.stroke();

            prev = cur;
        }
    }
}