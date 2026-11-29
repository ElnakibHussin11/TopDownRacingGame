/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author LENOVO
 */
package com.racinggame.topdownracinggame;

/** Speed pad — temporary 1.5x speed for 2 s. */
public class BoostObject extends TrackObject {

    public BoostObject(double x, double y) {
        super(x, y, 40, 40);
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.applyBoost(1.5, 2.0);
    }
}