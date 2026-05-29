package org.timeloop.game;

import org.joml.Vector3f;

public class SecurityPanelEntity {
    private final Vector3f position;
    private final Collider collider;
    private final float width = 1.0f;
    private final float depth = 1.0f;
    private boolean overridden = false;
    private boolean active = true;

    public SecurityPanelEntity(float x, float y, float z) {
        this.position = new Vector3f(x, y, z);
        this.collider = new Collider(this.position, width, depth);
    }

    public Vector3f getPosition() {
        return position;
    }

    public Collider getCollider() {
        return collider;
    }

    public float getWidth() {
        return width;
    }

    public float getDepth() {
        return depth;
    }

    public boolean isOverridden() {
        return overridden;
    }

    public void setOverridden(boolean overridden) {
        this.overridden = overridden;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
