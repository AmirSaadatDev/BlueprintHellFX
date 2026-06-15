<div align="center">

# 🔷 Blueprint Hell FX

> A node-based puzzle game built with JavaFX — route the signal, complete the circuit.

![Java](https://img.shields.io/badge/Java-17+-orange?style=flat-square&logo=java)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue?style=flat-square)
![Maven](https://img.shields.io/badge/Maven-3.8+-red?style=flat-square&logo=apachemaven)
![Status](https://img.shields.io/badge/Status-In%20Development-yellow?style=flat-square)

</div>

---

## 🎮 About

**Blueprint Hell FX** is a logic puzzle game where you drag nodes onto a board,
wire them together, and route a signal from **START** to **END** — passing through
every required node. Hit **RUN** and watch the packet travel the circuit in real time.

---

## ✨ Features

- 🧩 Drag-and-drop node placement
- 🔌 Visual wire connections with bezier curves
- 🌊 Animated packet wave effect on wires
- ✅ Full path validation before execution
- ❌ Defeat screen with specific failure reason
- 🏆 Victory screen on successful circuit

---

## 🗂️ Project Structure

```
BlueprintHellFX/
├── src/main/java/com/blueprinthell/
│   ├── game/
│   │   ├── BoardView.java          # Main game canvas & logic
│   │   ├── NodeModel.java          # Node data model
│   │   ├── Port.java               # Input/Output ports
│   │   ├── Connection.java         # Wire between ports + packet animation
│   │   ├── Packet.java             # Signal packet
│   │   ├── PacketManager.java      # Packet lifecycle manager
│   │   ├── ConnectorModel.java     # Bezier curve model
│   │   └── DraggableNodeView.java  # Draggable node UI component
│   ├── ui/
│   │   ├── GameScreen.java         # Main game screen
│   │   ├── StartMenu.java          # Main menu
│   │   └── HUD.java                # Heads-up display
│   ├── level/
│   │   ├── Level.java
│   │   └── LevelManager.java
│   ├── audio/
│   │   └── SoundManager.java
│   └── util/
│       └── Vector2D.java
└── pom.xml
```

---

## ⚙️ Requirements

| Tool   | Version      |
|--------|-------------|
| Java   | 17 or higher |
| JavaFX | 21           |
| Maven  | 3.8+         |

---

## 🚀 How to Run

```bash
# 1. Clone the repository
git clone https://github.com/YOUR_USERNAME/BlueprintHellFX.git
cd BlueprintHellFX

# 2. Build
mvn clean package

# 3. Run
java --module-path /path/to/javafx/lib \
     --add-modules javafx.controls,javafx.fxml \
     -jar target/BlueprintHellFX-1.0-SNAPSHOT.jar
```

> **IntelliJ:** Open project → Run `Main.java` directly (JavaFX SDK must be configured)

---

## 🕹️ How to Play

1. Drag all **node cards** from the left panel onto the board
2. Connect each node's **output port** → next node's **input port**
3. Make sure a complete path exists: `START → [all nodes] → END`
4. Press **▶ RUN** — if the circuit is valid, the packet travels and you **win!**

### ❌ You lose if:
- START or END node is missing from the board
- Not all required nodes are placed
- Any port on a relay node is left unconnected
- No valid path exists from START to END
- A relay node is bypassed (not part of the main path)

---

## 🛣️ Roadmap

- [ ] Multiple levels with increasing complexity
- [ ] Node types (filters, splitters, amplifiers)
- [ ] Sound effects & music
- [ ] Save/load progress
- [ ] Level editor

---

## 📄 Note

This project is for educational purposes only and is still under active development. It is not yet complete or production-ready.