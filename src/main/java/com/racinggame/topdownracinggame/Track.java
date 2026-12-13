package com.racinggame.topdownracinggame;

import java.util.ArrayList;
import java.util.List;

public class Track {

    public static final double WIDTH  = 1400; 
    public static final double HEIGHT = 600;

    public static final double OUTER_LEFT   = 0;
    public static final double OUTER_RIGHT  = WIDTH;
    public static final double OUTER_TOP    = 0;
    public static final double OUTER_BOTTOM = HEIGHT;

    public static final double INNER_LEFT   = 500;
    public static final double INNER_RIGHT  = 900;
    public static final double INNER_TOP    = 150;
    public static final double INNER_BOTTOM = 450;

    private final List<Checkpoint>  checkpoints  = new ArrayList<>();
    private final List<TrackObject> trackObjects = new ArrayList<>();
    private final Checkpoint        finishLine;

    public Track() {
        checkpoints.add(new Checkpoint( 700, 30, 20, 70));
        checkpoints.add(new Checkpoint( 900, 250, 500, 20));
        checkpoints.add(new Checkpoint( 700, 500, 20, 90));
        checkpoints.add(new Checkpoint( 250, 200, 90, 500));

        finishLine = new Checkpoint(200, 50, 40, 150);

        trackObjects.add(new BoostObject( 900, 50));
        trackObjects.add(new ObstacleObject( 700, 500));
        trackObjects.add(new OilSpillObject(1150, 300));
        trackObjects.add(new ObstacleObject( 250, 300));
        trackObjects.add(new BoostObject ( 400, 500));
    }

    public List<Checkpoint> getCheckpoints() { return checkpoints; }
    public Checkpoint getFinishLine() { return finishLine; }
    public List<TrackObject> getTrackObjects() { return trackObjects; }

    public double[] getStartPosition(int player) {
        if (player == 0) return new double[]{ 220, 100, 90 };
        else             return new double[]{ 220, 150, 90 }; 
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
        if (vx < obj.getX()) vx = obj.getX() - v.getWidth() / 2.0 - 1;
        else if (vx > obj.getX() + obj.getWidth()) vx = obj.getX() + obj.getWidth() + v.getWidth() / 2.0 + 1;
        if (vy < obj.getY()) vy = obj.getY() - v.getLength() / 2.0 - 1;
        else if (vy > obj.getY() + obj.getHeight()) vy = obj.getY() + obj.getHeight() + v.getLength() / 2.0 + 1;
        v.setPosition(vx, vy, v.getAngle());
    }

    private void clampInsideTrack(Vehicle v) {
        double halfW = v.getWidth() / 2.0;
        double halfL = v.getLength() / 2.0;

        double x = v.getX();
        double y = v.getY();

        if (x - halfW < OUTER_LEFT) x = OUTER_LEFT + halfW;
        if (x + halfW > OUTER_RIGHT) x = OUTER_RIGHT - halfW;
        if (y - halfL < OUTER_TOP) y = OUTER_TOP + halfL;
        if (y + halfL > OUTER_BOTTOM) y = OUTER_BOTTOM - halfL;

        double centerX = (INNER_LEFT + INNER_RIGHT) / 2.0;
        double centerY = (INNER_TOP + INNER_BOTTOM) / 2.0;
        double radius = (INNER_RIGHT - INNER_LEFT) / 2.0;
        
        double dx = x - centerX;
        double dy = y - centerY;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance < radius + halfW) {
            double angle = Math.atan2(dy, dx);
            x = centerX + Math.cos(angle) * (radius + halfW);
            y = centerY + Math.sin(angle) * (radius + halfW);
        }

        if (v.getX() != x || v.getY() != y) {
            v.setPosition(x, y, v.getAngle());
            v.slowDown(0.3); // walls and the island slow the vehicle down
        }
    }
}