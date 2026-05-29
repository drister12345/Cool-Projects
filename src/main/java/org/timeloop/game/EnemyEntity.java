package org.timeloop.game;

import org.joml.Vector3f;
import java.util.List;

public class EnemyEntity {
    private Vector3f investigationTarget = null;
    private Vector3f position;
    private Collider collider;
    private float width = 1.2f;
    private float depth = 1.2f;
    private float height = 1.0f;
    private float speed = 2.0f; // Slightly slower than typical player speeds (approx 5.0)
    public boolean isEnraged = false;

    private float visionRange = 8.0f;
    private float fovThreshold = 0.707f;
    private Vector3f forwardVector = new Vector3f(1, 0, 0);

    private List<Vector3f> waypoints;
    private int currentWaypointIndex = 0;
    private Vector3f lastFramePosition = new Vector3f();
    private float stuckTimer = 0f;

    public EnemyEntity(float startX, float startY, float startZ, List<Vector3f> patrolRoute) {
        position = new Vector3f(startX, startY, startZ);
        collider = new Collider(new Vector3f(startX, startY, startZ), width, depth);
        waypoints = patrolRoute;

        if (waypoints == null || waypoints.isEmpty()) {
            waypoints = new java.util.ArrayList<>();
            waypoints.add(new Vector3f(startX, startY, startZ));
            waypoints.add(new Vector3f(startX + 2.0f, startY, startZ));
        }

        float closestDist = Float.MAX_VALUE;
        for (int i = 0; i < waypoints.size(); i++) {
            float d = position.distance(waypoints.get(i));
            if (d < closestDist) {
                closestDist = d;
                currentWaypointIndex = i;
            }
        }
        lastFramePosition.set(position);
    }

    public boolean update(float interval, List<Collider> obstacles, Vector3f playerPos) {
        if (waypoints == null || waypoints.isEmpty()) {
            return false;
        }

        Vector3f target;
        if (investigationTarget != null) {
            target = investigationTarget;

            // If we reach the investigation target, clear it and resume normal patrol
            if (Math.abs(position.x - target.x) < 0.1f && Math.abs(position.z - target.z) < 0.1f) {
                investigationTarget = null;
                target = waypoints.get(currentWaypointIndex);
            }
        } else {
            target = waypoints.get(currentWaypointIndex);

            // Normal waypoint cycling
            if (Math.abs(position.x - target.x) < 0.1f && Math.abs(position.z - target.z) < 0.1f) {
                currentWaypointIndex = (currentWaypointIndex + 1) % waypoints.size();
                target = waypoints.get(currentWaypointIndex);
            }
        }

        Vector3f direction = new Vector3f();
        target.sub(position, direction);
        if (direction.lengthSquared() > 0.001f) {
            direction.normalize();
            forwardVector.set(direction);
        } else {
            direction.set(0, 0, 0);
        }

        float currentSpeed = isEnraged ? speed * 1.75f : speed;
        float dx = direction.x * currentSpeed * interval;
        float dz = direction.z * currentSpeed * interval;

        if (dx != 0) {
            position.x += dx;
            collider.setPosition(position.x, position.y, position.z);
            Collider hitObstacle = getCollision(obstacles);
            if (hitObstacle != null) {
                if (dx > 0) {
                    position.x = hitObstacle.getMinX() - (width / 2f) - 0.001f;
                } else {
                    position.x = hitObstacle.getMaxX() + (width / 2f) + 0.001f;
                }
                collider.setPosition(position.x, position.y, position.z);
            }
        }

        if (dz != 0) {
            position.z += dz;
            collider.setPosition(position.x, position.y, position.z);
            Collider hitObstacle = getCollision(obstacles);
            if (hitObstacle != null) {
                if (dz > 0) {
                    position.z = hitObstacle.getMinZ() - (depth / 2f) - 0.001f;
                } else {
                    position.z = hitObstacle.getMaxZ() + (depth / 2f) + 0.001f;
                }
                collider.setPosition(position.x, position.y, position.z);
            }
        }

        // Raycast Vision Cone Logic
        Vector3f toPlayer = new Vector3f();
        playerPos.sub(position, toPlayer);
        float distanceToPlayer = toPlayer.length();
        float currentVisionRange = isEnraged ? visionRange * 1.5f : visionRange;

        boolean spotted = false;
        if (distanceToPlayer < currentVisionRange) {
            toPlayer.normalize();
            float dotProduct = forwardVector.dot(toPlayer);

            if (dotProduct > fovThreshold) {
                // Player is in field of view, cast ray against all solid obstacles
                boolean isBlocked = false;
                if (obstacles != null) {
                    for (Collider obstacle : obstacles) {
                        if (obstacle.intersectsLineSegment(position, playerPos)) {
                            isBlocked = true;
                            break;
                        }
                    }
                }

                if (!isBlocked) {
                    spotted = true; // Spotted!
                }
            }
        }

        float distMoved = position.distance(lastFramePosition);
        if (investigationTarget != null && distMoved < 0.02f) {
            stuckTimer += interval;
        } else {
            stuckTimer = 0f;
        }

        if (stuckTimer > 1.5f) {
            investigationTarget = null;
            stuckTimer = 0f;
            System.out.println("AI stuck on geometry! Reverting to high-speed patrol route.");
        }

        lastFramePosition.set(position);

        return spotted;
    }

    private Collider getCollision(List<Collider> obstacles) {
        if (obstacles != null) {
            for (Collider obstacle : obstacles) {
                if (this.collider.intersects(obstacle)) {
                    return obstacle;
                }
            }
        }
        return null;
    }

    public Vector3f getPosition() {
        return position;
    }

    public void setPosition(float x, float y, float z) {
        this.position.set(x, y, z);
        collider.setPosition(x, y, z);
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

    public float getHeight() {
        return height;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public float getSpeed() {
        return speed;
    }

    public void investigate(Vector3f target) {
        this.isEnraged = true;
        this.investigationTarget = new Vector3f(target.x, position.y, target.z);
        System.out.println("Saboteur AI shifting to investigate coordinates: " + target);
    }
}
