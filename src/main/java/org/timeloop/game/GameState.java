package org.timeloop.game;

public class GameState {
    // Entities, interactions, puzzles state that get resetted.
    private boolean isDoorLocked;
    private boolean isPowerOn;
    private String saboteurPosition;
    private final java.util.List<WallEntity> walls = new java.util.ArrayList<>();
    private TerminalEntity terminal;
    private SecurityPanelEntity securityPanel;

    public GameState() {
        // Initialize room state
        reset();
    }

    public void reset() {
        // Reset the room and entities back to their initial state
        this.isDoorLocked = true;
        this.isPowerOn = true;
        this.saboteurPosition = "EngineRoom";

        // Terminal in top right corner
        this.terminal = new TerminalEntity(-8f, 0f, -8f);

        // Security Panel in bottom right corner (opposite of terminal)
        this.securityPanel = new SecurityPanelEntity(8f, 0f, 8f);

        // Setup room boundaries (e.g. 20x20 room centered at 0,0,0)
        this.walls.clear();
        float roomSize = 20f;
        float wallThickness = 2f;
        // North wall (Z = -10)
        this.walls.add(new WallEntity(0, 0, -roomSize / 2, roomSize, wallThickness));
        // South wall (Z = 10)
        this.walls.add(new WallEntity(0, 0, roomSize / 2, roomSize, wallThickness));
        // West wall (X = -10)
        this.walls.add(new WallEntity(-roomSize / 2, 0, 0, wallThickness, roomSize));
        // East wall (X = 10)
        this.walls.add(new WallEntity(roomSize / 2, 0, 0, wallThickness, roomSize));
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

    public java.util.List<WallEntity> getWalls() {
        return walls;
    }

    public TerminalEntity getTerminal() {
        return terminal;
    }

    public SecurityPanelEntity getSecurityPanel() {
        return securityPanel;
    }
}
