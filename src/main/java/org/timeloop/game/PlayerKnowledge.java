package org.timeloop.game;

public class PlayerKnowledge {
    // Persistent stats, items kept across loops or knowledge entries
    private boolean knowsPassword;
    private boolean knowsSafeCode;
    private boolean knowsSaboteurIdentity;
    private boolean knowsVentilationPath;
    private int loopsCompleted;

    public PlayerKnowledge() {
        this.knowsPassword = false;
        this.knowsSafeCode = false;
        this.knowsSaboteurIdentity = false;
        this.knowsVentilationPath = false;
        this.loopsCompleted = 0;
    }

    public void incrementLoop() {
        this.loopsCompleted++;
    }

    public boolean knowsPassword() {
        return knowsPassword;
    }

    public void setKnowsPassword(boolean knowsPassword) {
        this.knowsPassword = knowsPassword;
    }

    public boolean knowsSafeCode() {
        return knowsSafeCode;
    }

    public void setKnowsSafeCode(boolean knowsSafeCode) {
        this.knowsSafeCode = knowsSafeCode;
    }

    public boolean knowsSaboteurIdentity() {
        return knowsSaboteurIdentity;
    }

    public void setKnowsSaboteurIdentity(boolean knowsSaboteurIdentity) {
        this.knowsSaboteurIdentity = knowsSaboteurIdentity;
    }

    public boolean knowsVentilationPath() {
        return knowsVentilationPath;
    }

    public void setKnowsVentilationPath(boolean knowsVentilationPath) {
        this.knowsVentilationPath = knowsVentilationPath;
    }

    public int getLoopsCompleted() {
        return loopsCompleted;
    }
}
