package org.timeloop.game;

import org.joml.Vector3f;

public class TerminalEntity {
    private final Vector3f position;
    private final Collider collider;
    private final float width = 1.0f;
    private final float depth = 1.0f;

    public TerminalEntity(float x, float y, float z) {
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
}
