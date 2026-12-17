package com.racinggame.topdownracinggame;

import javafx.animation.AnimationTimer;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/**
 * Race scene. Race rules, HUD, timer and winner popup now live in
 * RaceManager, HUD, RaceTimer and WinnerScreen.
 */
public class GameUI {

    private final RaceSettings settings;

    private final Pane trackPane = new Pane();
    private final HBox hudPane = new HBox(30);
    private final Label countdownLabel = new Label();

    private boolean raceActive = false;

    private Runnable onRestart = () -> {};
    private Runnable onBackToMenu = () -> {};

    private Vehicle vehicle1;
    private Vehicle vehicle2;
    private VehicleController controller;
    private VehicleView view1;
    private VehicleView view2;

    private Track track;
    private TrackView trackView;

    // ---- race system ----
    private RaceTimer raceTimer;
    private RaceManager raceManager;
    private HUD hud;

    private final int targetLaps;

    private StackPane rootContainer;
    private AnimationTimer gameLoop;
    private Timeline countdownTimeline;
    private Scene scene;

    public GameUI(RaceSettings settings) {
        this.settings = settings;
        this.targetLaps = settings.getLaps();
    }

    // =========================================
    // CREATE SCENE
    // =========================================

    public Scene createScene() {

        hudPane.setPrefHeight(90);
        hudPane.setStyle(
                "-fx-background-color: #222222;"
                + "-fx-alignment: center;"
                + "-fx-padding: 0 20;"
                + "-fx-spacing: 60;"
        );

        countdownLabel.setStyle(
                "-fx-font-size: 96px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: white;"
                + "-fx-effect: dropshadow(gaussian, black, 10, 0.8, 0, 0);"
        );
        countdownLabel.setMouseTransparent(true);

        StackPane center = new StackPane(trackPane, countdownLabel);
        BorderPane borderRoot = new BorderPane();
        borderRoot.setTop(hudPane);
        borderRoot.setCenter(center);

        rootContainer = new StackPane(borderRoot);
        scene = new Scene(rootContainer, 1400, 690);

        buildRace(scene);
        startCountdown();

        return scene;
    }

    // =========================================
    // BUILD RACE
    // =========================================

    private void buildRace(Scene scene) {

        trackPane.getChildren().clear();
        raceActive = false;

        trackPane.setPrefSize(Track.WIDTH, Track.HEIGHT);
        trackPane.setMinSize(Track.WIDTH, Track.HEIGHT);

        track = new Track();
        trackView = new TrackView(track);
        trackPane.getChildren().add(trackView.getNode());

        vehicle1 = VehicleFactory.create(settings.getPlayer1Vehicle());
        vehicle2 = VehicleFactory.create(settings.getPlayer2Vehicle());

        double[] p1Start = track.getStartPosition(0);
        double[] p2Start = track.getStartPosition(1);

        vehicle1.setPosition(p1Start[0], p1Start[1], p1Start[2]);
        vehicle2.setPosition(p2Start[0], p2Start[1], p2Start[2]);

        view1 = new VehicleView(vehicle1, Color.RED);
        view2 = new VehicleView(vehicle2, Color.BLUE);

        trackPane.getChildren().addAll(view1.getNode(), view2.getNode());

        controller = new VehicleController(view1, view2, this::isRaceActive);
        controller.attachTo(scene);
        controller.start();

        // ---- race system ----
        raceTimer = new RaceTimer();
        raceManager = new RaceManager(track, vehicle1, vehicle2, targetLaps, this::onRaceFinished);
        hud = new HUD(hudPane, vehicle1, vehicle2, raceManager, raceTimer);

        if (gameLoop != null) gameLoop.stop();

        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                tick();
            }
        };
        gameLoop.start();
    }

    // =========================================
    // GAME LOOP
    // =========================================

    private void tick() {
        if (!raceActive) return;

        raceManager.update();
        hud.update();
    }

    private void onRaceFinished(int winnerIndex) {
        raceActive = false;
        raceTimer.stop();
        if (gameLoop != null) gameLoop.stop();
        hud.update();

        Vehicle winner = (winnerIndex == 0) ? vehicle1 : vehicle2;
        String name = "Player " + (winnerIndex + 1) + " (" + winner.getName() + ")";

        WinnerScreen.show(rootContainer, name, raceTimer.format(),
                () -> onRestart.run(),
                () -> onBackToMenu.run());
    }

    // =========================================
    // COUNTDOWN
    // =========================================

    private void startCountdown() {

        raceActive = false;

        if (countdownTimeline != null) countdownTimeline.stop();

        countdownTimeline = new Timeline(
                new KeyFrame(Duration.seconds(0), e -> countdownLabel.setText("3")),
                new KeyFrame(Duration.seconds(1), e -> countdownLabel.setText("2")),
                new KeyFrame(Duration.seconds(2), e -> countdownLabel.setText("1")),
                // Cars can move the moment "GO!" appears.
                new KeyFrame(Duration.seconds(3), e -> {
                    countdownLabel.setText("GO!");
                    raceActive = true;
                    raceTimer.start();
                }),
                new KeyFrame(Duration.seconds(4), e -> countdownLabel.setText(""))
        );

        countdownTimeline.play();
    }

    // =========================================
    // GETTERS + CALLBACKS
    // =========================================

    public boolean isRaceActive() { return raceActive; }

    public Pane getTrackPane() { return trackPane; }
    public HBox getHudPane() { return hudPane; }
    public RaceSettings getSettings() { return settings; }
    public Vehicle getVehicle1() { return vehicle1; }
    public Vehicle getVehicle2() { return vehicle2; }

    public void setOnRestart(Runnable onRestart) { this.onRestart = onRestart; }
    public void setOnBackToMenu(Runnable onBackToMenu) { this.onBackToMenu = onBackToMenu; }

    public void stop() {
        raceActive = false;
        if (gameLoop != null) gameLoop.stop();
        if (countdownTimeline != null) countdownTimeline.stop();
        if (controller != null) controller.stop();
    }
}