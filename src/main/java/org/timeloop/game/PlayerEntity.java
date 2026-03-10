package org.timeloop.game;

import org.joml.Vector3f;

public class PlayerEntity {
    private final Vector3f position;
    private float movementSpeed;

    public PlayerEntity() {
        this.position = new Vector3f(0f, 0f, 0f);
        this.movementSpeed = 5.0f; // units per second
    }

    public void updatePosition(float dx, float dy, float dz, float interval) {
        position.x += dx * movementSpeed * interval;
        position.y += dy * movementSpeed * interval;
        position.z += dz * movementSpeed * interval;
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
