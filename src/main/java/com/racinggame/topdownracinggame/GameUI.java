package com.racinggame.topdownracinggame;

import java.util.List;

import javafx.animation.AnimationTimer;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public class GameUI {

    private final RaceSettings settings;

    private final Pane trackPane = new Pane();
    private final HBox hudPane = new HBox(30);
    private final Label countdownLabel = new Label();

    private final Label p1InfoLabel = new Label();
    private final Label p1StatsLabel = new Label();
    private final Label p2InfoLabel = new Label();
    private final Label p2StatsLabel = new Label();
    private final Label timerLabel = new Label("Time: 0.0s");

    private boolean raceActive = false;

    private Runnable onRestart = () -> {};
    private Runnable onBackToMenu = () -> {};

    private Vehicle vehicle1;
    private Vehicle vehicle2;
    private VehicleView view1;
    private VehicleView view2;

    private Track track;
    private TrackView trackView;

    private int p1Laps = 0;
    private int p2Laps = 0;

    private int p1CheckpointIndex = 0;
    private int p2CheckpointIndex = 0;

    private boolean p1ReadyForFinish = false;
    private boolean p2ReadyForFinish = false;

    private boolean p1Crossed = false;
    private boolean p2Crossed = false;

    private double raceTimeSeconds = 0.0;
    private long lastTime = 0;

    private final int targetLaps;

    private StackPane rootContainer;
    private AnimationTimer gameLoop;
    private Timeline countdownTimeline;
    private Scene scene;

    // =========================================
    // CONSTRUCTOR
    // =========================================

    public GameUI(RaceSettings settings) {
        this.settings = settings;
        this.targetLaps = settings.getLaps();
    }

    // =========================================
    // CREATE SCENE
    // =========================================

    public Scene createScene() {

        // ---- HUD ----
        hudPane.setPrefHeight(90);
        hudPane.setStyle(
                "-fx-background-color: #222222;"
                + "-fx-alignment: center;"
                + "-fx-padding: 0 20;"
                + "-fx-spacing: 40;"
        );

        VBox p1Box = new VBox(2);
        p1Box.setAlignment(Pos.CENTER_LEFT);
        styleLabel(p1InfoLabel, "#ff5555");
        styleLabel(p1StatsLabel, "#ffaaaa");
        p1Box.getChildren().addAll(p1InfoLabel, p1StatsLabel);

        VBox p2Box = new VBox(2);
        p2Box.setAlignment(Pos.CENTER_LEFT);
        styleLabel(p2InfoLabel, "#5555ff");
        styleLabel(p2StatsLabel, "#aaaaff");
        p2Box.getChildren().addAll(p2InfoLabel, p2StatsLabel);

        timerLabel.setStyle(
                "-fx-text-fill: white;"
                + "-fx-font-size: 18px;"
                + "-fx-font-weight: bold;"
        );

        hudPane.getChildren().addAll(p1Box, p2Box, timerLabel);

        // ---- Countdown ----
        countdownLabel.setStyle(
                "-fx-font-size: 96px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: white;"
                + "-fx-effect: dropshadow(gaussian, black, 10, 0.8, 0, 0);"
        );
        countdownLabel.setMouseTransparent(true);

        // ---- Root ----
        StackPane center = new StackPane(trackPane, countdownLabel);
        BorderPane borderRoot = new BorderPane();
        borderRoot.setTop(hudPane);
        borderRoot.setCenter(center);

        rootContainer = new StackPane(borderRoot);
        scene = new Scene(rootContainer, 1400, 780);

        // ---- Build the race ----
        buildRace(scene);

        // ---- Start countdown (race starts after 4s) ----
        startCountdown();

        return scene;
    }

    // =========================================
    // BUILD RACE (called once + on restart)
    // =========================================

    private void buildRace(Scene scene) {

        trackPane.getChildren().clear();

        // Reset state
        p1Laps = 0;
        p2Laps = 0;
        p1CheckpointIndex = 0;
        p2CheckpointIndex = 0;
        p1ReadyForFinish = false;
        p2ReadyForFinish = false;
        p1Crossed = false;
        p2Crossed = false;
        raceTimeSeconds = 0.0;
        lastTime = 0;
        raceActive = false;

        // ---- Track + View ----
        trackPane.setPrefSize(Track.WIDTH, Track.HEIGHT);
        trackPane.setMinSize(Track.WIDTH, Track.HEIGHT);

        track = new Track();
        trackView = new TrackView(track);
        trackPane.getChildren().add(trackView.getNode());

        // ---- Vehicles ----
        vehicle1 = VehicleFactory.create(settings.getPlayer1Vehicle());
        vehicle2 = VehicleFactory.create(settings.getPlayer2Vehicle());

        double[] p1Start = track.getStartPosition(0);
        double[] p2Start = track.getStartPosition(1);

        vehicle1.setPosition(p1Start[0], p1Start[1], p1Start[2]);
        vehicle2.setPosition(p2Start[0], p2Start[1], p2Start[2]);

        // ---- Vehicle views (added AFTER track so they draw on top) ----
        view1 = new VehicleView(vehicle1, Color.RED);
        view2 = new VehicleView(vehicle2, Color.BLUE);

        trackPane.getChildren().addAll(view1.getNode(), view2.getNode());

        // ---- Controller ----
        VehicleController controller =
                new VehicleController(view1, view2, this::isRaceActive);
        controller.attachTo(scene);
        controller.start();

        // ---- HUD init ----
        updateHud();

        // ---- Game loop ----
        if (gameLoop != null) gameLoop.stop();

        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                tick(now);
            }
        };
        gameLoop.start();
    }

    // =========================================
    // GAME LOOP TICK
    // =========================================

    private void tick(long now) {

        if (!raceActive) {
            lastTime = now; // keep timer fresh
            return;
        }

        if (lastTime == 0) {
            lastTime = now;
        }

        double deltaTime = (now - lastTime) / 1_000_000_000.0;
        lastTime = now;
        raceTimeSeconds += deltaTime;

        checkCheckpointsAndFinish();
        updateHud();

        // Polymorphic track effects + wall clamping
        track.applyTo(vehicle1);
        track.applyTo(vehicle2);
    }

    // =========================================
    // CHECKPOINTS + FINISH LOGIC
    // =========================================

    private void checkCheckpointsAndFinish() {

        List<Checkpoint> checkpoints = track.getCheckpoints();
        Checkpoint finishLine = track.getFinishLine();

        // ---- P1 checkpoints ----
        if (p1CheckpointIndex < checkpoints.size()) {
            Checkpoint cp = checkpoints.get(p1CheckpointIndex);
            if (cp.intersects(vehicle1)) {
                p1CheckpointIndex++;
                if (p1CheckpointIndex >= checkpoints.size()) {
                    p1ReadyForFinish = true;
                }
            }
        }

        // ---- P2 checkpoints ----
        if (p2CheckpointIndex < checkpoints.size()) {
            Checkpoint cp = checkpoints.get(p2CheckpointIndex);
            if (cp.intersects(vehicle2)) {
                p2CheckpointIndex++;
                if (p2CheckpointIndex >= checkpoints.size()) {
                    p2ReadyForFinish = true;
                }
            }
        }

        // ---- P1 finish ----
        if (finishLine.intersects(vehicle1)) {
            if (!p1Crossed) {
                if (p1ReadyForFinish) {
                    p1Laps++;
                    p1CheckpointIndex = 0;
                    p1ReadyForFinish = false;
                    if (p1Laps >= targetLaps) {
                        endRace("Player 1 (" + settings.getPlayer1Vehicle() + ")");
                        return;
                    }
                }
                p1Crossed = true;
            }
        } else {
            p1Crossed = false;
        }

        // ---- P2 finish ----
        if (finishLine.intersects(vehicle2)) {
            if (!p2Crossed) {
                if (p2ReadyForFinish) {
                    p2Laps++;
                    p2CheckpointIndex = 0;
                    p2ReadyForFinish = false;
                    if (p2Laps >= targetLaps) {
                        endRace("Player 2 (" + settings.getPlayer2Vehicle() + ")");
                        return;
                    }
                }
                p2Crossed = true;
            }
        } else {
            p2Crossed = false;
        }
    }

    // =========================================
    // HUD
    // =========================================

    private void updateHud() {

        p1InfoLabel.setText(String.format(
                "P1 (%s) — Lap %d/%d",
                settings.getPlayer1Vehicle(), p1Laps, targetLaps));

        p1StatsLabel.setText(String.format(
                "Speed: %.0f   CP: %d/%d",
                vehicle1.getSpeed(),
                p1CheckpointIndex,
                track.getCheckpoints().size()));

        p2InfoLabel.setText(String.format(
                "P2 (%s) — Lap %d/%d",
                settings.getPlayer2Vehicle(), p2Laps, targetLaps));

        p2StatsLabel.setText(String.format(
                "Speed: %.0f   CP: %d/%d",
                vehicle2.getSpeed(),
                p2CheckpointIndex,
                track.getCheckpoints().size()));

        timerLabel.setText(String.format("Time: %.1fs", raceTimeSeconds));
    }

    private void styleLabel(Label l, String color) {
        l.setStyle(
                "-fx-text-fill: " + color + ";"
                + "-fx-font-size: 15px;"
                + "-fx-font-weight: bold;"
        );
    }

    // =========================================
    // END RACE + POPUP
    // =========================================

    private void endRace(String winnerName) {

        raceActive = false;

        if (gameLoop != null) gameLoop.stop();

        showGameOverPopup(winnerName);
    }

    private void showGameOverPopup(String winnerName) {

        VBox popupBox = new VBox(20);
        popupBox.setAlignment(Pos.CENTER);
        popupBox.setStyle(
                "-fx-background-color: rgba(0, 0, 0, 0.85);"
                + "-fx-padding: 30px;"
                + "-fx-background-radius: 15px;"
        );
        popupBox.setMaxSize(420, 260);

        Label winnerLabel = new Label("🏆 Winner: " + winnerName + " 🏆");
        winnerLabel.setStyle(
                "-fx-text-fill: #ffd43b;"
                + "-fx-font-size: 22px;"
                + "-fx-font-weight: bold;"
        );

        Label timeLabel = new Label(String.format(
                "Total Time: %.1f seconds", raceTimeSeconds));
        timeLabel.setStyle(
                "-fx-text-fill: white;"
                + "-fx-font-size: 16px;"
        );

        Button restartBtn = new Button("Restart Race");
        restartBtn.setStyle(
                "-fx-font-size: 14px;"
                + "-fx-padding: 8px 20px;"
                + "-fx-background-color: #2b8a3e;"
                + "-fx-text-fill: white;"
        );
        restartBtn.setOnAction(e -> {
            rootContainer.getChildren().remove(popupBox);
            restartRace();
        });

        Button menuBtn = new Button("Back to Menu");
        menuBtn.setStyle(
                "-fx-font-size: 14px;"
                + "-fx-padding: 8px 20px;"
                + "-fx-background-color: #c92a2a;"
                + "-fx-text-fill: white;"
        );
        menuBtn.setOnAction(e -> onBackToMenu.run());

        HBox buttons = new HBox(15, restartBtn, menuBtn);
        buttons.setAlignment(Pos.CENTER);

        popupBox.getChildren().addAll(winnerLabel, timeLabel, buttons);

        rootContainer.getChildren().add(popupBox);
    }

    // =========================================
    // RESTART
    // =========================================

    private void restartRace() {
        buildRace(scene);
        startCountdown();
    }

    // =========================================
    // COUNTDOWN
    // =========================================

    private void startCountdown() {

        raceActive = false;
        raceTimeSeconds = 0.0;
        lastTime = 0;

        if (countdownTimeline != null) countdownTimeline.stop();

        countdownTimeline = new Timeline(
                new KeyFrame(Duration.seconds(0), e -> countdownLabel.setText("3")),
                new KeyFrame(Duration.seconds(1), e -> countdownLabel.setText("2")),
                new KeyFrame(Duration.seconds(2), e -> countdownLabel.setText("1")),
                new KeyFrame(Duration.seconds(3), e -> countdownLabel.setText("GO!")),
                new KeyFrame(Duration.seconds(4), e -> {
                    countdownLabel.setText("");
                    raceActive = true;
                    lastTime = 0;
                })
        );

        countdownTimeline.play();
    }

    // =========================================
    // GETTERS + CALLBACKS
    // =========================================

    public boolean isRaceActive() {
        return raceActive;
    }

    public Pane getTrackPane() { return trackPane; }
    public HBox getHudPane() { return hudPane; }
    public RaceSettings getSettings() { return settings; }
    public Vehicle getVehicle1() { return vehicle1; }
    public Vehicle getVehicle2() { return vehicle2; }

    public void setOnRestart(Runnable onRestart) { this.onRestart = onRestart; }
    public void setOnBackToMenu(Runnable onBackToMenu) { this.onBackToMenu = onBackToMenu; }
    public void stop() {
        raceActive = false;
        if (gameLoop != null) {
            gameLoop.stop();
        }
        if (countdownTimeline != null) {
            countdownTimeline.stop();
        }
    }
}

