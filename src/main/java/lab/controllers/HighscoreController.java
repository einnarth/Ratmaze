package lab.controllers;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import lab.App;
import lab.score.Score;
import lab.score.ScoreException;
import lab.score.ScoreRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HighscoreController {

    private App app;

    @FXML
    private Label statusLabel;

    @FXML
    private TableView<Score> scoreTable;

    @FXML
    private TableColumn<Score, String> columnNickName;

    @FXML
    private TableColumn<Score, Integer> columnScore;

    private final ObservableList<Score> scores = FXCollections.observableArrayList();

    public void setApp(App app) {
        this.app = app;
    }

    // Nastavenie tabuľky výsledkov
    @FXML
    public void initialize() {
        columnNickName.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNickName()));
        columnScore.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getScore()).asObject());
        columnScore.setSortType(TableColumn.SortType.DESCENDING);

        scoreTable.setItems(scores);
        scoreTable.getSortOrder().add(columnScore);

        loadScores();
    }

    private void loadScores() {
        scores.clear();
        if (!Files.exists(Path.of("high-score.csv"))) {
            statusLabel.setText("No scores saved yet.");
            return;
        }
        try {
            List<Score> loaded = new ScoreRepository().load();
            loaded.sort(Comparator.comparingInt(Score::getScore).reversed());
            scores.addAll(loaded);
            scoreTable.sort();
        } catch (ScoreException e) {
            statusLabel.setText("Load error (line " + e.getLine() + "): " + e.getMessage());
        }
    }

    // Vymazanie vybraného výsledku
    @FXML
    private void onDeleteSelectedClick() {
        Score selected = scoreTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select a row to delete.");
            return;
        }

        scores.remove(selected);
        try {
            new ScoreRepository().save(new ArrayList<>(scores));
            statusLabel.setText("Deleted " + selected.getNickName() + " (" + selected.getScore() + ").");
        } catch (ScoreException e) {
            statusLabel.setText("Save error: " + e.getMessage());
        }
    }

    @FXML
    private void onMenuClick() {
        app.showMenu();
    }
}
