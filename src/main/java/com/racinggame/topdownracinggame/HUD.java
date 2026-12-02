package com.racinggame.topdownracinggame;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Fills the HUD pane of GameUI and refreshes it when update() is called. */
public class HUD {

    private static class PlayerPanel {
        final Label vehicle = new Label();
        final Label lap = new Label();
        final Label speed = new Label();
        final ProgressBar speedBar = new ProgressBar(0);
        final VBox box = new VBox(2, vehicle, speed, speedBar);

        PlayerPanel(String color) {
            String style = "-fx-text-fill: " + color + "; -fx-font-size: 15px; -fx-font-weight: bold;";
            vehicle.setStyle(style);
            lap.setStyle(style);
            speed.setStyle(style);
            speedBar.setPrefWidth(140);
            speedBar.setPrefHeight(8);
            box.setAlignment(Pos.CENTER_LEFT);
        }
    }

    private final Vehicle[] vehicles;
    private final RaceManager raceManager;
    private final RaceTimer timer;
    private final PlayerPanel[] panels = {new PlayerPanel("#ff5555"), new PlayerPanel("#5555ff")};
    private final Label timerLabel = new Label("Time: 00:00.0");

    public HUD(HBox hudPane, Vehicle v1, Vehicle v2, RaceManager raceManager, RaceTimer timer) {
        this.vehicles = new Vehicle[]{v1, v2};
        this.raceManager = raceManager;
        this.timer = timer;

        timerLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        hudPane.getChildren().clear(); // safe on restart
        hudPane.getChildren().addAll(panels[0].box, timerLabel, panels[1].box);

        update();
    }

    public void update() {
        for (int i = 0; i < 2; i++) {
            Vehicle v = vehicles[i];
            PlayerPanel p = panels[i];

            int shownLap = Math.min(raceManager.getLap(i) + 1, raceManager.getTotalLaps());
            double speed = Math.abs(v.getSpeed());

            p.vehicle.setText("P" + (i + 1) + ": " + v.getName()
        + " - Lap " + shownLap + "/" + raceManager.getTotalLaps());
            p.speed.setText(String.format("Speed: %.0f", speed));
            p.speedBar.setProgress(Math.min(1.0, speed / v.getMaxSpeed()));
        }
        timerLabel.setText("Time: " + timer.format());
    }
}