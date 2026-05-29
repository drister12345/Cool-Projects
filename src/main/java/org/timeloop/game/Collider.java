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

    public boolean intersectsLineSegment(Vector3f start, Vector3f end) {
        float t0 = 0.0f;
        float t1 = 1.0f;

        float dx = end.x - start.x;
        float dz = end.z - start.z;

        float minX = getMinX();
        float maxX = getMaxX();
        float minZ = getMinZ();
        float maxZ = getMaxZ();

        // X-axis slab
        float p1 = -dx, q1 = start.x - minX;
        float p2 = dx, q2 = maxX - start.x;
        // Z-axis slab
        float p3 = -dz, q3 = start.z - minZ;
        float p4 = dz, q4 = maxZ - start.z;

        float[] pSeries = {p1, p2, p3, p4};
        float[] qSeries = {q1, q2, q3, q4};

        for (int i = 0; i < 4; i++) {
            float p = pSeries[i];
            float q = qSeries[i];

            if (p == 0) {
                if (q < 0) return false; // Line is parallel and outside
            } else {
                float r = q / p;
                if (p < 0) {
                    if (r > t1) return false;
                    if (r > t0) t0 = r;
                } else {
                    if (r < t0) return false;
                    if (r < t1) t1 = r;
                }
            }
        }
        return true;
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
