package lab.controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import lab.App;
import lab.DrawingThread;
import lab.level.Level;

public class GameController {

    private static final double TOP_BAR_HEIGHT = 44.0;

    @FXML
    private Label livesLabel;

    @FXML
    private Label scoreLabel;

    @FXML
    private Canvas canvas;

    private static GameController instance;
    private DrawingThread timer;
    private Level level;

    public GameController() {
        instance = this;
    }

    @FXML
    public void initialize() {
        if (canvas != null) {
            double canvasW = App.GAME_WIDTH;
            double canvasH = Math.max(200.0, App.GAME_HEIGHT - TOP_BAR_HEIGHT);

            canvas.setWidth(canvasW);
            canvas.setHeight(canvasH);

            level = new Level(canvasW, canvasH);
            level.setScoreListener(GameController::updateScore);

            updateScore(level.getScore());
            updateLives(level.getLives(), level.getMaxLives());

            Platform.runLater(() -> {
                if (canvas.getScene() != null) {
                    canvas.getScene().getRoot().requestFocus();
                }
            });

            timer = new DrawingThread(canvas, level);
            timer.start();
        }
    }

    public static void updateScore(int score) {
        if (instance != null && instance.scoreLabel != null) {
            Platform.runLater(() ->
                instance.scoreLabel.setText("Score: " + score)
            );
        }
    }

    public static void updateLives(int lives, int maxLives) {
        if (instance != null && instance.livesLabel != null) {
            int safeLives = Math.max(0, lives);
            int safeMax = Math.max(1, maxLives);
            Platform.runLater(() ->
                instance.livesLabel.setText("Lives: " + safeLives + " out of " + safeMax)
            );
        }
    }

    @FXML
    void onExitClick() {
        stopGameLoop();
        App.activeKeys.clear();
        int finalScore = (level != null) ? level.getScore() : 0;
        App.showGameOver(finalScore);
    }

    public static GameController getInstance() {
        return instance;
    }

    public void stopGameLoop() {
        if (timer != null) {
            timer.stop();
        }
    }
}
