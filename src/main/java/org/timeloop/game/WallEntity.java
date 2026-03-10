package org.timeloop.game;

import org.joml.Vector3f;

public class WallEntity {
    private final Vector3f position;
    private final float width;
    private final float depth;
    private final Collider collider;

    public WallEntity(float x, float y, float z, float width, float depth) {
        this.position = new Vector3f(x, y, z);
        this.width = width;
        this.depth = depth;
        // The collider's position is shared with the entity's position
        this.collider = new Collider(this.position, width, depth);
    }

    public Vector3f getPosition() {
        return position;
    }

    public float getWidth() {
        return width;
    }

    public float getDepth() {
        return depth;
    }

    public Collider getCollider() {
        return collider;
    }
}
