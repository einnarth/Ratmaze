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
    private Label timeLabel;

    @FXML
    private Canvas canvas;

    private App app;
    private DrawingThread timer;
    private Level level;

    // Spustenie hernej obrazovky
    public void setApp(App app) {
        this.app = app;
        if (canvas != null) {
            double canvasW = App.GAME_WIDTH;
            double canvasH = Math.max(200.0, App.GAME_HEIGHT - TOP_BAR_HEIGHT);

            canvas.setWidth(canvasW);
            canvas.setHeight(canvasH);

            level = new Level(canvasW, canvasH, app, this);
            level.setScoreListener(this::updateScore);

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

    public void updateScore(int score) {
        if (scoreLabel != null) {
            Platform.runLater(() ->
                scoreLabel.setText("Score: " + score)
            );
        }
    }

    public void updateLives(int lives, int maxLives) {
        if (livesLabel != null) {
            int safeLives = Math.max(0, lives);
            int safeMax = Math.max(1, maxLives);
            Platform.runLater(() ->
                livesLabel.setText("Lives: " + safeLives + " out of " + safeMax)
            );
        }
    }

    public void updateTime(int seconds) {
        timeLabel.setText(String.format("Time: %02d:%02d", seconds / 60, seconds % 60));
    }

    @FXML
    void onExitClick() {
        stopGameLoop();
        app.getActiveKeys().clear();
        int finalScore = (level != null) ? level.getScore() : 0;
        app.showGameOver(finalScore);
    }

    public void stopGameLoop() {
        if (timer != null) {
            timer.stop();
        }
    }
}
