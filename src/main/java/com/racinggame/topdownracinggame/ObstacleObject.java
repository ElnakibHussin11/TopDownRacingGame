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

    @Override
    public void applyEffect(Vehicle v) {
        v.slowDown(0.05); 
    }
}