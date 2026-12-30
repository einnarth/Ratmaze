package lab.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import lab.App;


public class MenuController {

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

    @FXML
    void onExitClick(ActionEvent event) {
        System.exit(0);
    }

    @FXML
    void onSettingsClick(ActionEvent event) {
        try {
            URL fxmlUrl = lab.App.class.getResource("settings.fxml");
            if (fxmlUrl == null) {
                System.err.println("Nenašiel sa súbor /lab/settings.fxml!");
                return;
            }
            Parent root = FXMLLoader.load(fxmlUrl);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 800, 400));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onHighscoresClick() {
        App.showHighscores();
    }


    @FXML
    void onStartClick(ActionEvent event) {
        lab.App.startGame();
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
