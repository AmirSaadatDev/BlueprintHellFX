package com.blueprinthell.level;

import com.blueprinthell.game.BoardView;
import com.blueprinthell.game.NodeModel;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.List;

public class Level {
    private final int id;
    private final List<NodeModel> givenNodes = new ArrayList<>();

    private static final String[] NAMES  = {"Router", "Switch", "Firewall", "Buffer", "Gateway"};
    private static final Color[]  COLORS = {
            Color.web("#1e3a5f"), Color.web("#2d1b4e"), Color.web("#1a3030"),
            Color.web("#3a2010"), Color.web("#2a1a2e")
    };

    public Level(int id) { this.id = id; }
    public int getId()                     { return id; }
    public List<NodeModel> getGivenNodes() { return givenNodes; }

    public void load(BoardView board) {
        board.clear();
        givenNodes.clear();
        double cx = board.getCanvasWidth();
        double cy = board.getCanvasHeight();
        board.addNode(new NodeModel("Start", 160,      cy / 2));
        board.addNode(new NodeModel("End",   cx - 160, cy / 2));
        for (int i = 0; i < id; i++)
            givenNodes.add(new NodeModel(
                    NAMES[i % NAMES.length], 0, 0, COLORS[i % COLORS.length]));
    }
}