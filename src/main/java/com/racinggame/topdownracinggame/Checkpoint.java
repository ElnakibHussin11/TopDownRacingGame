/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author LENOVO
 */
package com.racinggame.topdownracinggame;

/** Invisible rectangle used for checkpoints and the finish line. */
public class Checkpoint {

    private final double x, y, width, height;

    public Checkpoint(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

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

    public double getX()      { return x; }
    public double getY()      { return y; }
    public double getWidth()  { return width; }
    public double getHeight() { return height; }
}