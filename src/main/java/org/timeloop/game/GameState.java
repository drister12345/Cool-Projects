package org.timeloop.game;

public class GameState {
    // Entities, interactions, puzzles state that get resetted.
    private boolean isDoorLocked;
    private boolean isPowerOn;
    private String saboteurPosition;

    public GameState() {
        // Initialize room state
        reset();
    }

    public void reset() {
        // Reset the room and entities back to their initial state
        this.isDoorLocked = true;
        this.isPowerOn = true;
        this.saboteurPosition = "EngineRoom";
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
}
