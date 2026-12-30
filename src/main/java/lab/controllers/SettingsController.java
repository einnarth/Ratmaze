package lab.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import lab.config.ConfigRepository;
import lab.config.GameConfig;

import java.io.IOException;
import java.net.URL;

public class SettingsController {

    @FXML
    private ComboBox<String> levelComboBox;

    @FXML
    private TextField ratSpeedField;

    @FXML
    private TextField catSpeedField;

    @FXML
    private TextField livesField;

    @FXML
    private Label statusLabel;

    @FXML
    void initialize() {
        levelComboBox.getItems().setAll(
            "levels/level1.txt",
            "levels/level2.txt",
            "levels/level3.txt"
        );

        GameConfig config = ConfigRepository.loadOrDefault();
        if (!levelComboBox.getItems().contains(config.getLevelFile())) {
            levelComboBox.getItems().add(config.getLevelFile());
        }
        levelComboBox.setValue(config.getLevelFile());
        ratSpeedField.setText(String.valueOf(config.getRatSpeed()));
        catSpeedField.setText(String.valueOf(config.getCatSpeed()));
        livesField.setText(String.valueOf(config.getLives()));
    }

    @FXML
    void onEasyClick(ActionEvent event) {
        ratSpeedField.setText("175.0");
        catSpeedField.setText("75.0");
        livesField.setText("5");
        statusLabel.setText("Preset: Easy");
    }

    @FXML
    void onNormalClick(ActionEvent event) {
        ratSpeedField.setText("160.0");
        catSpeedField.setText("95.0");
        livesField.setText("3");
        statusLabel.setText("Preset: Normal");
    }

    @FXML
    void onHardClick(ActionEvent event) {
        ratSpeedField.setText("165.0");
        catSpeedField.setText("125.0");
        livesField.setText("2");
        statusLabel.setText("Preset: Hard");
    }

    @FXML
    void onSaveClick(ActionEvent event) {
        try {
            String levelFile = levelComboBox.getValue();
            double ratSpeed = Double.parseDouble(ratSpeedField.getText().trim());
            double catSpeed = Double.parseDouble(catSpeedField.getText().trim());
            int lives = Integer.parseInt(livesField.getText().trim());

            if (levelFile == null || levelFile.isBlank() || ratSpeed <= 0 || catSpeed <= 0 || lives <= 0) {
                statusLabel.setText("Zadaj kladné hodnoty a vyber level.");
                return;
            }

            GameConfig updated = new GameConfig(levelFile, ratSpeed, catSpeed, lives);
            ConfigRepository.save(updated);
            statusLabel.setText("Saved to game.cfg");
        } catch (NumberFormatException e) {
            statusLabel.setText("Neplatné číslo v poli.");
        } catch (IOException e) {
            statusLabel.setText("Chyba pri ukladaní: " + e.getMessage());
        }
    }

    @FXML
    void onBackClick(ActionEvent event) {
        try {
            URL fxmlUrl = lab.App.class.getResource("menu.fxml");
            if (fxmlUrl == null) {
                System.err.println("Nenašiel sa /lab/menu.fxml!");
                statusLabel.setText("Nenašiel sa menu.fxml");
                return;
            }
            Parent menuRoot = FXMLLoader.load(fxmlUrl);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(menuRoot, 800, 400));
            stage.setTitle("Ratmaze - Menu");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Chyba pri návrate do menu: " + e.getMessage());
        }
    }
}
