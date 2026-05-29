package org.timeloop.game;

import java.util.List;
import java.util.ArrayList;
import org.joml.Vector3f;

public class GameState {
    // Entities, interactions, puzzles state that get resetted.
    private boolean isDoorLocked;
    private boolean isPowerOn;
    private String saboteurPosition;
    private final List<WallEntity> walls = new ArrayList<>();
    private final List<TerminalEntity> terminals = new ArrayList<>();
    private final List<SecurityPanelEntity> securityPanels = new ArrayList<>();
    private final List<EnemyEntity> enemies = new ArrayList<>();
    private Vector3f playerStartPosition = new Vector3f(0, 0, 0);

    public GameState() {
        // Initialize room state
        reset();
    }

    public void reset() {
        // Reset the room and entities back to their initial state
        this.isDoorLocked = true;
        this.isPowerOn = true;
        this.saboteurPosition = "EngineRoom";

        LevelLoader.loadLevel("level1.txt", this);
    }

    public boolean isDoorLocked() {
        return isDoorLocked;
    }

    public void setDoorLocked(boolean doorLocked) {
        this.isDoorLocked = doorLocked;
    }

    public boolean isPowerOn() {
        return isPowerOn;
    }

    public void setPowerOn(boolean powerOn) {
        this.isPowerOn = powerOn;
    }

    public String getSaboteurPosition() {
        return saboteurPosition;
    }

    public void setSaboteurPosition(String saboteurPosition) {
        this.saboteurPosition = saboteurPosition;
    }

    public List<WallEntity> getWalls() {
        return walls;
    }

    public List<TerminalEntity> getTerminals() {
        return terminals;
    }

    public List<SecurityPanelEntity> getSecurityPanels() {
        return securityPanels;
    }

    public List<EnemyEntity> getEnemies() {
        return enemies;
    }

    public Vector3f getPlayerStartPosition() {
        return playerStartPosition;
    }
}
