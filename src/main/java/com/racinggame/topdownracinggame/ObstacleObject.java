/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author LENOVO
 */
package com.racinggame.topdownracinggame;

public class ObstacleObject extends TrackObject {
    
    public ObstacleObject(double x, double y) {
        super(x, y, 28, 28);
    }

    /** Obstacles are solid: vehicles are pushed out of them. */
    @Override
    public boolean isSolid() { return true; }

    @Override
    public void applyEffect(Vehicle v) {
        v.onCollision();
    }
}