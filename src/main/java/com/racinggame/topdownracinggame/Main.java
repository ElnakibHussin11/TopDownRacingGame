package com.racinggame.topdownracinggame;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Entry point. Owns the single Stage and switches between scenes.
 * Other members can call Main.showMenu() (Back to Menu)
 * and Main.startRace(settings) (Restart).
 */
public class Main extends Application {

    private static Stage primaryStage;
    private static GameUI currentGame;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        stage.setTitle("Top-Down Racing Game");
        stage.setResizable(false);
        showMenu();
        stage.show();
    }

    public static void showMenu() {
        stopCurrentGame();
        Menu menu = new Menu(Main::startRace);
        primaryStage.setScene(menu.createScene());
        primaryStage.centerOnScreen();
    }

    public static void startRace(RaceSettings settings) {
    stopCurrentGame();
    GameUI gameUI = new GameUI(settings);
    currentGame = gameUI;
    primaryStage.setScene(gameUI.createScene());
    primaryStage.centerOnScreen();
    
    gameUI.setOnRestart(() -> {
        startRace(settings); 
    });
    
    gameUI.setOnBackToMenu(() -> {
        showMenu(); 
    });
}

    /** Stops the old race's game loop so loops don't pile up after Restart / Back to Menu. */
    private static void stopCurrentGame() {
        if (currentGame != null) {
            currentGame.stop();
            currentGame = null;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
    
}
