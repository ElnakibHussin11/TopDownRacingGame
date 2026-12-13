/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author LENOVO
 */
package com.racinggame.topdownracinggame;

/**
 * Base class for every interactable object placed on the track.
 * Pure logic — NO JavaFX here.
 */
public abstract class TrackObject {

    private final double x;
    private final double y;
    private final double width;
    private final double height;

    protected TrackObject(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public double getX()      { return x; }
    public double getY()      { return y; }
    public double getWidth()  { return width; }
    public double getHeight() { return height; }

    /** AABB test between this object and the vehicle body (centre + size). */
    public boolean intersects(Vehicle v) {
        double halfW = v.getWidth()  / 2.0;
        double halfL = v.getLength() / 2.0;
        double vMinX = v.getX() - halfW;
        double vMaxX = v.getX() + halfW;
        double vMinY = v.getY() - halfL;
        double vMaxY = v.getY() + halfL;

        return vMaxX > x && vMinX < x + width
            && vMaxY > y && vMinY < y + height;
    }

    /** Solid objects push vehicles out of them. Boosts and oil spills let vehicles pass. */
    public boolean isSolid() { return false; }

    /** Polymorphic hook called by Track.applyTo() once per vehicle per frame. */
    public abstract void applyEffect(Vehicle v);
}