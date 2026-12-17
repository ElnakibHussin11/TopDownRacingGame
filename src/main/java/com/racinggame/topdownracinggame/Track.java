package com.racinggame.topdownracinggame;

import java.util.ArrayList;
import java.util.List;

public class Track {

    public static final double WIDTH = 1400;
    public static final double HEIGHT = 600;

    public static final double OUTER_LEFT = 0;
    public static final double OUTER_RIGHT = WIDTH;
    public static final double OUTER_TOP = 0;
    public static final double OUTER_BOTTOM = HEIGHT;

    // Horizontal island boundaries
    public static final double INNER_LEFT = 225;
    public static final double INNER_RIGHT = 1175;
    public static final double INNER_TOP = 225;
    public static final double INNER_BOTTOM = 375;

    // Island collision shape
    private static final double ISLAND_START_X = 300;
    private static final double ISLAND_END_X = 1100;
    private static final double ISLAND_CENTER_Y = 300;
    private static final double ISLAND_RADIUS = 69;

    // Outer track collision shape
    private static final double OUTER_START_X = 300;
    private static final double OUTER_END_X = 1100;
    private static final double OUTER_CENTER_Y = 300;
    private static final double OUTER_SAFE_RADIUS = 284;

    // Touching a wall never slows a vehicle below roughly this speed,
    // so the player can still steer away from it.
    private static final double WALL_MIN_SPEED = 60;

    private final List<Checkpoint> checkpoints = new ArrayList<>();
    private final List<TrackObject> trackObjects = new ArrayList<>();

    private final Checkpoint finishLine;

    public Track() {

        // Checkpoints in driving order, each covering the full road width
        checkpoints.add(new Checkpoint(700, 0, 20, 231));    // top
        checkpoints.add(new Checkpoint(1100, 290, 300, 20)); // right
        checkpoints.add(new Checkpoint(700, 369, 20, 231));  // bottom
        checkpoints.add(new Checkpoint(0, 290, 300, 20));    // left

        // Finish line across the top straight, ahead of the start positions
        finishLine = new Checkpoint(400, 15, 30, 210);

        // Boosts
        trackObjects.add(new BoostObject(900, 50));
        trackObjects.add(new BoostObject(400, 500));

        // Obstacles
        trackObjects.add(new ObstacleObject(650, 180));
        trackObjects.add(new ObstacleObject(850, 420));

        // Oil spill
        trackObjects.add(new OilSpillObject(1220, 300));
    }

    public List<Checkpoint> getCheckpoints() {
        return checkpoints;
    }

    public Checkpoint getFinishLine() {
        return finishLine;
    }

    public List<TrackObject> getTrackObjects() {
        return trackObjects;
    }

    public double[] getStartPosition(int player) {

        // {x, y, angle}: both behind the finish line, facing right
        if (player == 0) {
            return new double[]{340, 70, 90};
        } else {
            return new double[]{340, 150, 90};
        }
    }

    public void applyTo(Vehicle v) {

        for (TrackObject obj : trackObjects) {

            if (obj.intersects(v)) {

                obj.applyEffect(v);

                if (obj.isSolid()) {
                    pushOut(v, obj);
                }
            }
        }

        clampInsideTrack(v);
    }

    private void pushOut(Vehicle v, TrackObject obj) {

        double vx = v.getX();
        double vy = v.getY();

        if (vx < obj.getX()) {
            vx = obj.getX() - v.getWidth() / 2.0 - 1;
        } else if (vx > obj.getX() + obj.getWidth()) {
            vx = obj.getX() + obj.getWidth()
                    + v.getWidth() / 2.0 + 1;
        }

        if (vy < obj.getY()) {
            vy = obj.getY() - v.getLength() / 2.0 - 1;
        } else if (vy > obj.getY() + obj.getHeight()) {
            vy = obj.getY() + obj.getHeight()
                    + v.getLength() / 2.0 + 1;
        }

        v.setPosition(vx, vy, v.getAngle());
    }

    private void clampInsideTrack(Vehicle v) {

        double halfW = v.getWidth() / 2.0;
        double halfL = v.getLength() / 2.0;

        // Approximate clearance for the vehicle body
        double vehicleRadius = Math.max(halfW, halfL);

        double x = v.getX();
        double y = v.getY();

        // Keep the vehicle inside the game area
        if (x - halfW < OUTER_LEFT) {
            x = OUTER_LEFT + halfW;
        }

        if (x + halfW > OUTER_RIGHT) {
            x = OUTER_RIGHT - halfW;
        }

        if (y - halfL < OUTER_TOP) {
            y = OUTER_TOP + halfL;
        }

        if (y + halfL > OUTER_BOTTOM) {
            y = OUTER_BOTTOM - halfL;
        }

        // =====================================
        // OUTER RED CURB COLLISION
        // =====================================

        double outerNearestX = Math.max(
                OUTER_START_X,
                Math.min(x, OUTER_END_X)
        );

        double outerDx = x - outerNearestX;
        double outerDy = y - OUTER_CENTER_Y;

        double outerDistance = Math.sqrt(
                outerDx * outerDx + outerDy * outerDy
        );

        // Keep the vehicle inside the inner edge of the outer curb
        double maxDistance = OUTER_SAFE_RADIUS - vehicleRadius;

        if (outerDistance > maxDistance
                && outerDistance > 0.000001) {

            double scale = maxDistance / outerDistance;

            x = outerNearestX + outerDx * scale;
            y = OUTER_CENTER_Y + outerDy * scale;
        }

        // =====================================
        // INNER ISLAND COLLISION
        // =====================================

        double islandNearestX = Math.max(
                ISLAND_START_X,
                Math.min(x, ISLAND_END_X)
        );

        double islandDx = x - islandNearestX;
        double islandDy = y - ISLAND_CENTER_Y;

        double islandDistance = Math.sqrt(
                islandDx * islandDx + islandDy * islandDy
        );

        // Keep the vehicle outside the island and its curb
        double minDistance = ISLAND_RADIUS + 14 + vehicleRadius;

        if (islandDistance < minDistance) {

            if (islandDistance < 0.000001) {
                islandDx = 0;
                islandDy = -1;
                islandDistance = 1;
            }

            double scale = minDistance / islandDistance;

            x = islandNearestX + islandDx * scale;
            y = ISLAND_CENTER_Y + islandDy * scale;
        }

        // Apply corrected position
        if (v.getX() != x || v.getY() != y) {

            v.setPosition(x, y, v.getAngle());

            if (Math.abs(v.getSpeed()) > WALL_MIN_SPEED) {
                v.slowDown(0.05);
            }
        }
    }
}