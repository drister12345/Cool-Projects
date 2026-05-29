package org.timeloop.game;

public class LoopManager {
    public static final float LOOP_DURATION_SECONDS = 600f; // 10 minutes

    private float timer;
    private GameState gameState;
    private PlayerKnowledge playerKnowledge;
    private GameStatus currentStatus = GameStatus.PLAYING;

    public boolean isSecurityDisabled = false;
    public String uiMessage = "";
    public float uiMessageTimer = 0f;

    public LoopManager(GameState gameState, PlayerKnowledge playerKnowledge) {
        this.gameState = gameState;
        this.playerKnowledge = playerKnowledge;
        this.timer = LOOP_DURATION_SECONDS;
    }

    public boolean update(float interval, boolean forceReset) {
        if (currentStatus == GameStatus.PLAYING) {
            timer -= interval;
            if (timer <= 0) {
                timer = 0;
                triggerTimeLoop(); // sets Game_Over
            }
        }

        if (uiMessageTimer > 0) {
            uiMessageTimer -= interval;
            if (uiMessageTimer <= 0) {
                uiMessage = "";
            }
        }

        if (forceReset) {
            resetRoom();
            return true;
        }
        return false;
    }

    public void triggerTimeLoop() {
        System.out.println("Time loop triggers! GAME OVER state reached.");
        currentStatus = GameStatus.GAME_OVER;
        SoundEngine.playSound("alarm.wav");
        uiMessage = "";
        // The actual reset happens when they press R (forceReset)
    }

    public void triggerVictory() {
        System.out.println("Loop broken! VICTORY state reached.");
        currentStatus = GameStatus.VICTORY;
        SoundEngine.playSound("success.wav");
        uiMessage = "";
    }

    public void resetRoom() {
        timer = LOOP_DURATION_SECONDS;
        gameState.reset();
        playerKnowledge.incrementLoop();
        currentStatus = GameStatus.PLAYING;
        isSecurityDisabled = false;
        uiMessage = "";
        uiMessageTimer = 0f;
    }

    public float getRemainingTime() {
        return timer;
    }

    public GameStatus getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(GameStatus status) {
        this.currentStatus = status;
    }
}
