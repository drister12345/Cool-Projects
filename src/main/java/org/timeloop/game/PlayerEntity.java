package org.timeloop.game;

import org.joml.Vector3f;
import java.util.List;

public class PlayerEntity {
    private final Vector3f position;
    private final Collider collider;
    private float movementSpeed;

    public PlayerEntity() {
        this.position = new Vector3f(0f, 0f, 0f);
        this.collider = new Collider(this.position, 1.0f, 1.0f); // 1x1 size
        this.movementSpeed = 5.0f; // units per second
    }

    public void updatePosition(float dx, float dy, float dz, float interval, GameState gameState) {
        // First we determine which directions are blocked based on current position and intended movement signs
        boolean blockedX = false;
        boolean blockedZ = false;

        // Peak ahead on X
        if (dx != 0) {
            float moveX = Math.signum(dx) * movementSpeed * interval; // Test full speed
            position.x += moveX;
            Collider hitCollider = getCollision(gameState);
            if (hitCollider != null) {
                blockedX = true;
                // Snap X using min/max bounds explicitly
                if (dx > 0) { // Moving Right
                    position.x = hitCollider.getMinX() - (collider.getWidth() / 2f) - 0.001f;
                } else { // Moving Left
                    position.x = hitCollider.getMaxX() + (collider.getWidth() / 2f) + 0.001f;
                }
            } else {
                position.x -= moveX; // Revert test
            }
        }

        // Peak ahead on Z
        if (dz != 0) {
            float moveZ = Math.signum(dz) * movementSpeed * interval; // Test full speed
            position.z += moveZ;
            Collider hitCollider = getCollision(gameState);
            if (hitCollider != null) {
                blockedZ = true;
                // Snap Z using min/max bounds explicitly
                if (dz > 0) { // Moving Down/Back
                    position.z = hitCollider.getMinZ() - (collider.getDepth() / 2f) - 0.001f;
                } else { // Moving Up/Forward
                    position.z = hitCollider.getMaxZ() + (collider.getDepth() / 2f) + 0.001f;
                }
            } else {
                position.z -= moveZ; // Revert test
            }
        }

        // If an axis was blocked, clear its input intention
        if (blockedX) dx = 0;
        if (blockedZ) dz = 0;

        // Normalize whatever movement intention remains
        if (dx != 0 || dz != 0) {
            float length = (float) Math.sqrt(dx * dx + dz * dz);
            dx /= length;
            dz /= length;
        }

        // Apply final valid unblocked movement
        if (!blockedX && dx != 0) {
            position.x += dx * movementSpeed * interval;
        }
        if (!blockedZ && dz != 0) {
            position.z += dz * movementSpeed * interval;
        }
    }

    private Collider getCollision(GameState gameState) {
        if (gameState.getWalls() != null) {
            for (WallEntity wall : gameState.getWalls()) {
                if (this.collider.intersects(wall.getCollider())) {
                    return wall.getCollider();
                }
            }
        }
        if (gameState.getTerminals() != null) {
            for (TerminalEntity terminal : gameState.getTerminals()) {
                if (this.collider.intersects(terminal.getCollider())) {
                    return terminal.getCollider();
                }
            }
        }
        if (gameState.getSecurityPanels() != null) {
            for (SecurityPanelEntity panel : gameState.getSecurityPanels()) {
                if (this.collider.intersects(panel.getCollider())) {
                    return panel.getCollider();
                }
            }
        }
        return null;
    }

    public Collider getCollider() {
        return collider;
    }

    public Vector3f getPosition() {
        return position;
    }

    public void setPosition(float x, float y, float z) {
        position.set(x, y, z);
    }

    public float getMovementSpeed() {
        return movementSpeed;
    }

    public void setMovementSpeed(float movementSpeed) {
        this.movementSpeed = movementSpeed;
    }
}
