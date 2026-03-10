package org.timeloop.game;

public class LoopManager {
    public static final float LOOP_DURATION_SECONDS = 600f; // 10 minutes

    private float timer;
    private GameState gameState;
    private PlayerKnowledge playerKnowledge;

    public LoopManager(GameState gameState, PlayerKnowledge playerKnowledge) {
        this.gameState = gameState;
        this.playerKnowledge = playerKnowledge;
        this.timer = LOOP_DURATION_SECONDS;
    }

    public boolean update(float interval, boolean forceReset) {
        timer -= interval;
        if (timer <= 0 || forceReset) {
            triggerTimeLoop();
            return true;
        }
        return false;
    }

    public void triggerTimeLoop() {
        System.out.println("Time loop triggered! Resetting state...");
        resetRoom();
        playerKnowledge.incrementLoop();
        // Triggering any visual/audio loop feedback
    }

    public void resetRoom() {
        timer = LOOP_DURATION_SECONDS;
        gameState.reset();
    }

    public float getRemainingTime() {
        return timer;
    }
}
