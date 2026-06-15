package com.blueprinthell.game;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import com.blueprinthell.ui.HUD;
import com.blueprinthell.audio.SoundManager;

public class PacketManager {
    private final List<Packet>         packets         = new ArrayList<>();
    private final List<ConnectorModel> connectorModels = new ArrayList<>();
    private final HUD         hud;
    private final SoundManager sound;
    private final double TIME_STEP = 0.008;
    private int     totalPackets = 0;
    private int     lostPackets  = 0;
    private boolean impactDisabled    = false;
    private boolean collisionDisabled = false;

    public PacketManager(HUD hud, SoundManager sound) {
        this.hud   = hud;
        this.sound = sound;
    }

    public void addConnector(ConnectorModel cm) { connectorModels.add(cm); }
    public void addPacket(Packet p)             { packets.add(p); }

    /** Spawn one packet per registered connector — called when RUN pressed */
    public void spawnAllPackets() {
        totalPackets = 0;
        for (ConnectorModel cm : connectorModels) {
            packets.add(new Packet(cm, Color.LIGHTGREEN));
            totalPackets++;
        }
    }

    public void update(List<Connection> connections) {
        for (Connection c : connections) c.clearPacketPositions();

        Iterator<Packet> it = packets.iterator();
        while (it.hasNext()) {
            Packet p = it.next();
            if (!p.isActive()) { it.remove(); continue; }
            p.update(0.008);

            for (Connection c : connections) {
                if (p.getConnector() != null
                        && p.getConnector().getFrom() == c.getFrom().getParent()
                        && p.getConnector().getTo()   == c.getTo().getParent()) {
                    c.addPacketPosition(p.getT());
                    break;
                }
            }
        }
    }

    public void updateForward() {
        Iterator<Packet> it = packets.iterator();
        while (it.hasNext()) {
            Packet p = it.next();
            p.update(TIME_STEP);
            if (!p.isActive()) {
                if (p.getT() < 1.0) lostPackets++;
                it.remove();
            }
        }
    }

    public void updateBackward() {
        for (Packet p : packets) p.rewind(TIME_STEP);
    }

    public void render(GraphicsContext gc) {
        for (Packet p : packets) p.render(gc);
    }

    public void clear() {
        packets.clear();
        connectorModels.clear();
        totalPackets = 0;
        lostPackets  = 0;
    }

    public double getProgress() {
        if (totalPackets == 0) return 0;
        double sumT = packets.stream().mapToDouble(Packet::getT).sum();
        return ((sumT + (totalPackets - packets.size() - lostPackets)) / (double) totalPackets) * 100;
    }

    public double getPacketLoss() {
        if (totalPackets == 0) return 0;
        return ((double) lostPackets / totalPackets) * 100;
    }

    public void setImpactDisabled(boolean v)    { impactDisabled = v; }
    public void setCollisionDisabled(boolean v) { collisionDisabled = v; }
}