package com.racinggame.topdownracinggame;

import java.util.List;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Scene 1: vehicle selection screen. */
public class Menu {

    // Names shown in the dropdowns. VehicleFactory turns a name into a real Vehicle.
    private static final List<String> VEHICLE_NAMES = List.of("Sports Car", "Truck", "Bike");

    private static final String P1_COLOR = "#e74c3c"; // matches the red vehicle in the race
    private static final String P2_COLOR = "#3498db"; // matches the blue vehicle in the race

    private static final String BUTTON_STYLE =
            "-fx-background-color: linear-gradient(to bottom, #2ecc71, #27ae60);"
            + "-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;"
            + "-fx-background-radius: 30; -fx-padding: 12 50 12 50; -fx-cursor: hand;";
    private static final String BUTTON_HOVER_STYLE =
            "-fx-background-color: linear-gradient(to bottom, #3ee082, #2ecc71);"
            + "-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;"
            + "-fx-background-radius: 30; -fx-padding: 12 50 12 50; -fx-cursor: hand;";

    private final Consumer<RaceSettings> onStartRace;

    public Menu(Consumer<RaceSettings> onStartRace) {
        this.onStartRace = onStartRace;
    }

    public Scene createScene() {
        Label title = new Label("TOP-DOWN RACING");
        title.setStyle("-fx-font-size: 40px; -fx-font-weight: bold; -fx-text-fill: white;"
                + "-fx-effect: dropshadow(gaussian, black, 8, 0.5, 0, 2);");

        Label subtitle = new Label("Choose your vehicles and get ready to race");
        subtitle.setStyle("-fx-font-size: 15px; -fx-text-fill: #aab4c3;");

        ComboBox<String> p1Choice = new ComboBox<>();
        ComboBox<String> p2Choice = new ComboBox<>();
        VBox p1Panel = createPlayerPanel("PLAYER 1", "W  A  S  D", P1_COLOR, p1Choice);
        VBox p2Panel = createPlayerPanel("PLAYER 2", "Arrow keys", P2_COLOR, p2Choice);
        HBox players = new HBox(40, p1Panel, p2Panel);
        players.setAlignment(Pos.CENTER);

        ComboBox<Integer> lapsChoice = new ComboBox<>();
        lapsChoice.getItems().addAll(1, 3, 5);
        lapsChoice.setValue(3);
        lapsChoice.setStyle("-fx-font-size: 14px;");
        Label lapsLabel = new Label("Number of laps:");
        lapsLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: white;");
        HBox lapsRow = new HBox(12, lapsLabel, lapsChoice);
        lapsRow.setAlignment(Pos.CENTER);

        Button startButton = new Button("START RACE");
        startButton.setStyle(BUTTON_STYLE);
        startButton.setCursor(Cursor.HAND);
        startButton.setOnMouseEntered(e -> startButton.setStyle(BUTTON_HOVER_STYLE));
        startButton.setOnMouseExited(e -> startButton.setStyle(BUTTON_STYLE));
        startButton.setOnAction(e -> onStartRace.accept(
                new RaceSettings(p1Choice.getValue(), p2Choice.getValue(), lapsChoice.getValue())));

        VBox root = new VBox(22, title, subtitle, players, lapsRow, startButton);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #151922, #2b3447);");
        return new Scene(root, 860, 580);
    }

    /** Real stats, read from the Vehicle class itself so the menu always matches the game. */
    private static String describe(String vehicleName) {
        Vehicle v = VehicleFactory.create(vehicleName);
        return String.format("Top speed:  %.0f%nAcceleration:  %.0f%nHandling:  %.0f%n%nSpecial: %s",
                v.getMaxSpeed(), v.getAcceleration(), v.getHandling(), v.getSpecialEffect());
    }

    /** One card: player name, controls, dropdown, and the selected vehicle's real stats. */
    private VBox createPlayerPanel(String heading, String controls, String accent,
                                   ComboBox<String> choice) {
        Label headingLabel = new Label(heading);
        headingLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + accent + ";");

        Label controlsLabel = new Label("Controls: " + controls);
        controlsLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #aab4c3;");

        choice.getItems().addAll(VEHICLE_NAMES);
        choice.setPrefWidth(220);
        choice.setStyle("-fx-font-size: 14px;");

        Label stats = new Label();
        stats.setMinHeight(130);
        stats.setPrefWidth(250);
        stats.setWrapText(true);
        stats.setStyle("-fx-font-size: 14px; -fx-text-fill: #e8edf3;");

        choice.valueProperty().addListener((obs, oldValue, newValue) ->
                stats.setText(describe(newValue)));
        choice.setValue(choice.getItems().get(0)); // triggers the listener -> shows stats

        VBox panel = new VBox(10, headingLabel, controlsLabel, choice, stats);
        panel.setAlignment(Pos.TOP_CENTER);
        panel.setPadding(new Insets(20));
        panel.setPrefWidth(300);
        panel.setStyle("-fx-background-color: rgba(255,255,255,0.07);"
                + "-fx-background-radius: 16; -fx-border-radius: 16;"
                + "-fx-border-color: " + accent + "; -fx-border-width: 2;");
        return panel;
    }
}
