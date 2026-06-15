package com.blueprinthell.level;

import com.blueprinthell.game.BoardView;
import com.blueprinthell.game.PacketManager;
import java.util.ArrayList;
import java.util.List;

public class LevelManager {
    private final List<Level> levels = new ArrayList<>();
    private int currentIndex = 0;
    private final BoardView     board;
    private final PacketManager packetManager;

    public LevelManager(BoardView board, PacketManager pm) {
        this.board         = board;
        this.packetManager = pm;
        for (int i = 1; i <= 5; i++) levels.add(new Level(i));
    }

    public void loadLevel(int id) {
        for (Level lvl : levels) {
            if (lvl.getId() == id) {
                lvl.load(board);
                currentIndex = id - 1;
                return;
            }
        }
    }

    public void forwardTime()  { packetManager.updateForward(); }
    public void backwardTime() { packetManager.updateBackward(); }

    public Level getNextLevel()    { return currentIndex + 1 < levels.size() ? levels.get(currentIndex + 1) : null; }
    public Level getCurrentLevel() { return levels.get(currentIndex); }
}