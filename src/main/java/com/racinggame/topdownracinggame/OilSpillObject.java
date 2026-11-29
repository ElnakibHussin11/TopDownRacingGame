///*
// * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
// * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
// */
//package com.racinggame.topdownracinggame;
//
///**
// *
// * @author LENOVO
// */
//package com.racinggame.topdownracinggame;

/** Oil spill — vehicle loses steering for 1 s and keeps sliding. */
package com.racinggame.topdownracinggame;

public class OilSpillObject extends TrackObject {
    public OilSpillObject(double x, double y) {
        super(x, y, 50, 30);
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.loseControl(1.0);
    }
}