package com.blueprinthell.game;

import com.blueprinthell.util.Vector2D;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

import java.util.*;
import java.util.function.Consumer;

public class BoardView extends Pane {

    private final Canvas          canvas;
    private final GraphicsContext gc;
    private final List<NodeModel>  nodes       = new ArrayList<>();
    private final List<Connection> connections = new ArrayList<>();
    private final PacketManager    packetManager;

    private Port     startPort = null;
    private Vector2D tempEnd   = null;
    private boolean  draggingConnection = false;
    private boolean  running            = true;
    private boolean  gameRunning        = false;
    private Button   runButton;

    private Runnable         onVictory;
    private Consumer<String> onDefeat;   // receives reason string
    private int              requiredRelayCount = 0;

    // ── Constructor ────────────────────────────────────────────────
    public BoardView(double width, double height, PacketManager pm) {
        this.packetManager = pm;
        this.canvas = new Canvas(width, height);
        this.gc     = canvas.getGraphicsContext2D();
        getChildren().add(canvas);
        setupMouseHandlers();
        createRunButton();
        startLoop();
    }

    public void setOnVictory(Runnable cb)          { this.onVictory = cb; }
    public void setOnDefeat(Consumer<String> cb)   { this.onDefeat  = cb; }
    public void setRequiredRelayCount(int count)   { this.requiredRelayCount = count; }

    // ── Mouse ──────────────────────────────────────────────────────
    private void setupMouseHandlers() {
        canvas.setOnMousePressed(this::handleMousePressed);
        canvas.setOnMouseDragged(this::handleMouseDragged);
        canvas.setOnMouseReleased(this::handleMouseReleased);
    }

    private void handleMousePressed(MouseEvent e) {
        for (NodeModel node : nodes) {
            for (Port port : node.getOutputs()) {
                if (port.contains(e.getX(), e.getY())) {
                    startPort          = port;
                    tempEnd            = new Vector2D(e.getX(), e.getY());
                    draggingConnection = true;
                    return;
                }
            }
        }
    }

    private void handleMouseDragged(MouseEvent e) {
        if (draggingConnection && startPort != null) {
            tempEnd = new Vector2D(e.getX(), e.getY());
            render();
        }
    }

    private void handleMouseReleased(MouseEvent e) {
        if (!draggingConnection || startPort == null) return;
        for (NodeModel node : nodes) {
            for (Port port : node.getInputs()) {
                if (port.contains(e.getX(), e.getY()) && !port.isConnected()) {
                    connections.add(new Connection(startPort, port, Color.web("#6fd1ff")));
                    startPort.setConnected(true);
                    port.setConnected(true);
                    draggingConnection = false;
                    startPort          = null;
                    render();
                    return;
                }
            }
        }
        draggingConnection = false;
        startPort          = null;
        render();
    }

    // ── RUN button ────────────────────────────────────────────────
    private void createRunButton() {
        runButton = new Button("▶  RUN");
        runButton.setStyle(
            "-fx-background-color: #22c55e; -fx-text-fill: white; " +
            "-fx-font-size: 16px; -fx-font-weight: bold; -fx-font-family: Consolas; " +
            "-fx-padding: 10 28; -fx-background-radius: 10; " +
            "-fx-border-color: #16a34a; -fx-border-width: 2; -fx-border-radius: 10; " +
            "-fx-cursor: hand;");
        runButton.setLayoutX(canvas.getWidth() / 2.0 - 55);
        runButton.setLayoutY(canvas.getHeight() - 60);
        runButton.setOnAction(e -> startGame());
        getChildren().add(runButton);
    }


    private void startGame() {
        String reason = validateState();
        if (reason != null) {
            if (onDefeat != null) onDefeat.accept(reason);
            return;
        }
        gameRunning = true;
        for (Connection c : connections) c.spawnPacket();
        runButton.setVisible(false);
        packetManager.spawnAllPackets();

        // Path is valid → announce victory after packets animate
        javafx.animation.PauseTransition delay =
                new javafx.animation.PauseTransition(javafx.util.Duration.millis(1200));
        delay.setOnFinished(e -> { if (onVictory != null) onVictory.run(); });
        delay.play();
    }

    /**
     * Returns null if everything is OK, or a human-readable failure reason.
     *
     * Rules:
     *  1. All required relay nodes must be on the board.
     *  2. Every relay node's ports must all be connected.
     *  3. Start output and End input must be connected.
     *  4. A path must exist Start → (all relays) → End via connections.
     */
    private String validateState() {
        NodeModel start = null, end = null;
        List<NodeModel> relays = new ArrayList<>();

        for (NodeModel n : nodes) {
            String nm = n.getName().toLowerCase();
            if      (nm.equals("start")) start = n;
            else if (nm.equals("end"))   end   = n;
            else                         relays.add(n);
        }

        if (start == null) return "START node is not on the board!";
        if (end   == null) return "END node is not on the board!";

        if (relays.size() < requiredRelayCount)
            return "Not all required nodes are placed!\n("
                    + relays.size() + " of " + requiredRelayCount + " placed)";

        for (NodeModel relay : relays) {
            for (Port p : relay.getInputs())
                if (!p.isConnected())
                    return "Node \"" + relay.getName() + "\" has an unconnected input!";
            for (Port p : relay.getOutputs())
                if (!p.isConnected())
                    return "Node \"" + relay.getName() + "\" has an unconnected output!";
        }

        boolean startOut = start.getOutputs().stream().anyMatch(Port::isConnected);
        boolean endIn    = end.getInputs().stream().anyMatch(Port::isConnected);
        if (!startOut) return "START output is not connected!";
        if (!endIn)    return "END input is not connected!";

        Set<NodeModel> visited = new HashSet<>();
        if (!dfs(start, end, visited))
            return "No valid path from START to END!";

        for (NodeModel relay : relays)
            if (!visited.contains(relay))
                return "Node \"" + relay.getName() + "\" is not part of the main path!";

        return null;
    }

    private boolean dfs(NodeModel cur, NodeModel target, Set<NodeModel> visited) {
        if (cur == target) return true;
        visited.add(cur);
        for (Connection conn : connections) {
            if (conn.getFrom().getParent() == cur) {
                NodeModel next = conn.getTo().getParent();
                if (!visited.contains(next) && dfs(next, target, visited)) return true;
            }
        }
        return false;
    }

    // ── Nodes / Connections ───────────────────────────────────────
    public void addNode(NodeModel node) { if (!nodes.contains(node)) nodes.add(node); }

    public void clear() {
        nodes.clear();
        connections.clear();
        packetManager.clear();
        gameRunning  = false;
        runButton.setVisible(true);
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
    }

    public void pause()  { running = false; }
    public void resume() { running = true;  }

    private void startLoop() {
        new AnimationTimer() {
            public void handle(long now) {
                if (running) { if (gameRunning)
                    for (Connection c : connections) c.updatePacket(0.012);
                    render();
                }
            }
        }.start();
    }

    public void render() {
        gc.setFill(Color.rgb(10, 12, 22));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // dot grid
        gc.setFill(Color.web("#1a1d2e"));
        for (int gx = 0; gx < canvas.getWidth(); gx += 32)
            for (int gy = 0; gy < canvas.getHeight(); gy += 32)
                gc.fillOval(gx - 1, gy - 1, 2, 2);

        if (gameRunning)
            for (Connection c : connections) c.prepareForRender();
        for (Connection c : connections) c.render(gc);

        if (draggingConnection && startPort != null && tempEnd != null) {
            Vector2D s  = startPort.getGlobalPosition();
            double   dx = Math.abs(tempEnd.getX() - s.getX());
            double  c1x = s.getX() + Math.max(40, dx * 0.4);
            double  c2x = tempEnd.getX() - Math.max(40, dx * 0.4);
            gc.setStroke(Color.web("#6fd1ff66"));
            gc.setLineWidth(2);
            gc.setLineDashes(8, 4);
            gc.beginPath();
            gc.moveTo(s.getX(), s.getY());
            gc.bezierCurveTo(c1x, s.getY(), c2x, tempEnd.getY(), tempEnd.getX(), tempEnd.getY());
            gc.stroke();
            gc.setLineDashes(0);
        }

        for (NodeModel n : nodes) n.render(gc);

        if (gameRunning) packetManager.render(gc);
    }

    public double getCanvasWidth()  { return canvas.getWidth(); }
    public double getCanvasHeight() { return canvas.getHeight(); }
}