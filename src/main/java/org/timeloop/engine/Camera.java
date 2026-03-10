package org.timeloop.engine;

import org.joml.Matrix4f;
import org.joml.Vector3f;

public class Camera {
    private final Matrix4f projectionMatrix;
    private final Matrix4f viewMatrix;
    private final Vector3f position;

    public Camera() {
        projectionMatrix = new Matrix4f();
        viewMatrix = new Matrix4f();
        position = new Vector3f(0, 0, 0);
    }

    public void setOrthographicProjection(float left, float right, float bottom, float top, float zNear, float zFar) {
        projectionMatrix.identity().ortho(left, right, bottom, top, zNear, zFar);
    }

    public void updateViewMatrix() {
        // Isometric angle setup
        // Rotate along X-axis around 30 degrees down, and Y-axis 45 degrees
        viewMatrix.identity()
                .rotateX((float) Math.toRadians(35.264f)) // Typical isometric angle
                .rotateY((float) Math.toRadians(45.0f))
                .translate(-position.x, -position.y, -position.z);
    }

    public Matrix4f getProjectionMatrix() {
        return projectionMatrix;
    }

    public Matrix4f getViewMatrix() {
        return viewMatrix;
    }

    public Vector3f getPosition() {
        return position;
    }

    public void setPosition(float x, float y, float z) {
        position.set(x, y, z);
    }
}
