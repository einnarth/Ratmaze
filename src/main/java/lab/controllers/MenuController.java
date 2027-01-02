package lab.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.ResourceBundle;
import lab.App;


public class MenuController {

    private App app;

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private Button exitButton;

    @FXML
    private VBox menuContainer;

    @FXML
    private Button settingsButton;

    @FXML
    private Button startButton;

    @FXML
    private Label titleLabel;

    @FXML
    private Button highscoreButton;

    public void setApp(App app) {
        this.app = app;
    }

    @FXML
    void onExitClick(ActionEvent event) {
        System.exit(0);
    }

    @FXML
    void onSettingsClick(ActionEvent event) {
        app.showSettings();
    }

    @FXML
    private void onHighscoresClick() {
        app.showHighscores();
    }

    @FXML
    void onStartClick(ActionEvent event) {
        app.startGame();
    }

    @FXML
    void initialize() {
        assert exitButton != null : "fx:id=\"exitButton\" was not injected: check your FXML file 'menu.fxml'.";
        assert menuContainer != null : "fx:id=\"menuContainer\" was not injected: check your FXML file 'menu.fxml'.";
        assert settingsButton != null : "fx:id=\"settingsButton\" was not injected: check your FXML file 'menu.fxml'.";
        assert startButton != null : "fx:id=\"startButton\" was not injected: check your FXML file 'menu.fxml'.";
        assert titleLabel != null : "fx:id=\"titleLabel\" was not injected: check your FXML file 'menu.fxml'.";
    }
}
