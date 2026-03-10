package org.timeloop.game;

import org.joml.Vector3f;

/**
 * Represents an Axis-Aligned Bounding Box (AABB) for 2D/3D collision detection.
 * We primarily care about X and Z for the floor plane collision.
 */
public class Collider {
    private final Vector3f position;
    private float width;  // X-axis span
    private float depth;  // Z-axis span

    public Collider(Vector3f position, float width, float depth) {
        this.position = position;
        this.width = width;
        this.depth = depth;
    }

    public float getMinX() {
        return position.x - (width / 2.0f);
    }

    public float getMaxX() {
        return position.x + (width / 2.0f);
    }

    public float getMinZ() {
        return position.z - (depth / 2.0f);
    }

    public float getMaxZ() {
        return position.z + (depth / 2.0f);
    }

    public boolean intersects(Collider other) {
        // AABB center-based boundary checking
        boolean overlapX = this.getMinX() < other.getMaxX() && this.getMaxX() > other.getMinX();
        boolean overlapZ = this.getMinZ() < other.getMaxZ() && this.getMaxZ() > other.getMinZ();

        return overlapX && overlapZ;
    }

    public Vector3f getPosition() {
        return position;
    }

    public void setPosition(float x, float y, float z) {
        this.position.set(x, y, z);
    }

    public float getWidth() {
        return width;
    }

    public void setWidth(float width) {
        this.width = width;
    }

    public float getDepth() {
        return depth;
    }

    public void setDepth(float depth) {
        this.depth = depth;
    }
}
