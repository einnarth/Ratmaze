package lab.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import lab.App;
import lab.score.Score;
import lab.score.ScoreException;
import lab.score.ScoreRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GameOverController {

    private App app;

    @FXML
    private Label finalScoreLabel;

    @FXML
    private TextField nickNameField;

    @FXML
    private Label statusLabel;

    private int currentScore = 0;

    public void setApp(App app) {
        this.app = app;
    }

    public void setFinalScore(int score) {
        this.currentScore = Math.max(0, score);
        if (finalScoreLabel != null) {
            finalScoreLabel.setText("Final Score: " + this.currentScore);
        }
    }

    // Ukladanie výsledku
    @FXML
    private void onSaveClick() {
        String nick = nickNameField.getText();
        if (nick == null || nick.isBlank()) {
            statusLabel.setText("Please enter a nick name.");
            return;
        }

        String cleanNick = nick.trim().replace(",", " ");
        List<Score> allScores = new ArrayList<>();

        if (Files.exists(Path.of("high-score.csv"))) {
            try {
                allScores.addAll(new ScoreRepository().load());
            } catch (ScoreException e) {
                statusLabel.setText("Load error (line " + e.getLine() + "): " + e.getMessage());
                return;
            }
        }

        allScores.add(new Score(cleanNick, currentScore));
        allScores.sort(Comparator.comparingInt(Score::getScore).reversed());

        try {
            new ScoreRepository().save(allScores);
            nickNameField.clear();
            statusLabel.setText("Saved score for " + cleanNick + "!");
        } catch (ScoreException e) {
            statusLabel.setText("Save error: " + e.getMessage());
        }
    }

    @FXML
    private void onMenuClick() {
        app.showMenu();
    }
}
