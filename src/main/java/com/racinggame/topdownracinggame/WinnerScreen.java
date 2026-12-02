package com.racinggame.topdownracinggame;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Winner overlay: shows winner name + total time, with Restart and Back to Menu. */
public class WinnerScreen {

    private WinnerScreen() { }

    public static void show(StackPane root, String winnerName, String totalTime,
                            Runnable onRestart, Runnable onBackToMenu) {

        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        box.setMaxSize(420, 260);
        box.setStyle("-fx-background-color: rgba(0,0,0,0.85);"
                + "-fx-padding: 30px; -fx-background-radius: 15px;");

        Label winner = new Label("Winner: " + winnerName);
        winner.setStyle("-fx-text-fill: #ffd43b; -fx-font-size: 22px; -fx-font-weight: bold;");

        Label time = new Label("Total Time: " + totalTime);
        time.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");

        Button restart = new Button("Restart");
        restart.setStyle("-fx-font-size: 14px; -fx-padding: 8px 20px;"
                + "-fx-background-color: #2b8a3e; -fx-text-fill: white;");
        restart.setOnAction(e -> {
            root.getChildren().remove(box);
            onRestart.run();
        });

        Button menu = new Button("Back to Menu");
        menu.setStyle("-fx-font-size: 14px; -fx-padding: 8px 20px;"
                + "-fx-background-color: #c92a2a; -fx-text-fill: white;");
        menu.setOnAction(e -> onBackToMenu.run());

        HBox buttons = new HBox(15, restart, menu);
        buttons.setAlignment(Pos.CENTER);

        box.getChildren().addAll(winner, time, buttons);
        root.getChildren().add(box);
    }
}