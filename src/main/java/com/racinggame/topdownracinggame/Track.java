
package com.racinggame.topdownracinggame;

import java.util.ArrayList;
import java.util.List;

public class Track {

    public static final double WIDTH = 1400;
    public static final double HEIGHT = 600;

    // Outer oval boundary
    public static final double OUTER_LEFT = 0;
    public static final double OUTER_RIGHT = WIDTH;
    public static final double OUTER_TOP = 0;
    public static final double OUTER_BOTTOM = HEIGHT;

    // Inner grass island: capsule-shaped oval
    public static final double INNER_LEFT = 500;
    public static final double INNER_RIGHT = 900;
    public static final double INNER_TOP = 150;
    public static final double INNER_BOTTOM = 450;

    // Oval geometry
    public static final double OUTER_RADIUS = 300;
    public static final double OUTER_SEGMENT_START = 300;
    public static final double OUTER_SEGMENT_END = 1100;

    public static final double INNER_RADIUS = 150;
    public static final double INNER_SEGMENT_START = 650;
    public static final double INNER_SEGMENT_END = 750;

    private final List<Checkpoint> checkpoints = new ArrayList<>();
    private final List<TrackObject> trackObjects = new ArrayList<>();
    private final Checkpoint finishLine;

    public Track() {

        // Keep the original checkpoint positions
        checkpoints.add(new Checkpoint(700, 30, 20, 70));
        checkpoints.add(new Checkpoint(900, 250, 500, 20));
        checkpoints.add(new Checkpoint(700, 500, 20, 90));
        checkpoints.add(new Checkpoint(250, 200, 90, 500));

        finishLine = new Checkpoint(200, 50, 40, 150);

        // Keep the original game objects and positions
        trackObjects.add(new BoostObject(900, 50));
        trackObjects.add(new ObstacleObject(700, 500));
        trackObjects.add(new OilSpillObject(1150, 300));
        trackObjects.add(new ObstacleObject(250, 300));
        trackObjects.add(new BoostObject(400, 500));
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

        if (player == 0) {
            return new double[]{220, 100, 90};
        } else {
            return new double[]{220, 150, 90};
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

    // Find the closest point on a horizontal line segment
    private double closestX(double x, double start, double end) {
        return Math.max(start, Math.min(x, end));
    }

    // Distance from a point to a horizontal line segment
    private double ovalDistance(
            double x, double y,
            double start, double end,
            double centerY) {

        double nearestX = closestX(x, start, end);

        double dx = x - nearestX;
        double dy = y - centerY;

        return Math.sqrt(dx * dx + dy * dy);
    }

    private void clampInsideTrack(Vehicle v) {

        double x = v.getX();
        double y = v.getY();

        double halfW = v.getWidth() / 2.0;
        double halfL = v.getLength() / 2.0;

        double margin = Math.max(halfW, halfL);

        double centerY = HEIGHT / 2.0;

        // Keep vehicle inside the outer oval
        double outerDistance = ovalDistance(
                x, y,
                OUTER_SEGMENT_START,
                OUTER_SEGMENT_END,
                centerY
        );

        double maxDistance = OUTER_RADIUS - margin;

        if (outerDistance > maxDistance) {

            double nearestX = closestX(
                    x,
                    OUTER_SEGMENT_START,
                    OUTER_SEGMENT_END
            );

            double dx = x - nearestX;
            double dy = y - centerY;

            double angle = Math.atan2(dy, dx);

            x = nearestX + Math.cos(angle) * maxDistance;
            y = centerY + Math.sin(angle) * maxDistance;
        }

        // Keep vehicle outside the inner grass island
        double innerDistance = ovalDistance(
                x, y,
                INNER_SEGMENT_START,
                INNER_SEGMENT_END,
                centerY
        );

        double minDistance = INNER_RADIUS + margin;

        if (innerDistance < minDistance) {

            double nearestX = closestX(
                    x,
                    INNER_SEGMENT_START,
                    INNER_SEGMENT_END
            );

            double dx = x - nearestX;
            double dy = y - centerY;

            double angle = Math.atan2(dy, dx);

            // Handle the rare case where the car is exactly
            // on the center of the inner island
            if (dx == 0 && dy == 0) {
                angle = 0;
            }

            x = nearestX + Math.cos(angle) * minDistance;
            y = centerY + Math.sin(angle) * minDistance;
        }

        // Apply the corrected position
        if (v.getX() != x || v.getY() != y) {

            v.setPosition(x, y, v.getAngle());
            v.slowDown(0.3);
        }
    }
}
