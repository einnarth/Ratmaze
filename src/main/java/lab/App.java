package lab;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import lab.audio.SoundManager;
import lab.controllers.GameController;
import lab.controllers.GameOverController;
import lab.controllers.HighscoreController;
import lab.controllers.MenuController;
import lab.controllers.SettingsController;

import java.net.URL;
import java.util.HashSet;
import java.util.Set;

/**
 * Class <b>App</b> - extends class Application and it is an entry point of the program
 *
 */
public class App extends Application {

    public static final double MENU_WIDTH = 800.0;
    public static final double MENU_HEIGHT = 400.0;

    public static final double GAME_WIDTH = 1024.0;
    public static final double GAME_HEIGHT = 620.0;

    public static void main(String[] args) {
        launch(args);
    }

    private final Set<KeyCode> activeKeys = new HashSet<>();
    private final SoundManager soundManager = new SoundManager();
    private Stage mainStage;
    private GameController gameController;

    public Set<KeyCode> getActiveKeys() {
        return activeKeys;
    }

    public SoundManager getSoundManager() {
        return soundManager;
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            mainStage = primaryStage;
            mainStage.setResizable(false);
            soundManager.init();
            showMenu();
            mainStage.show();
            mainStage.setOnCloseRequest(this::exitProgram);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Nastavenie scény
    private void applyScene(Parent root, double width, double height, String title, boolean enableGameKeys) {
        Scene scene = new Scene(root, width, height);
        applyStylesheet(scene);

        if (enableGameKeys) {
            scene.setOnKeyPressed(event -> activeKeys.add(event.getCode()));
            scene.setOnKeyReleased(event -> activeKeys.remove(event.getCode()));
        }

        mainStage.setScene(scene);
        mainStage.sizeToScene();
        mainStage.centerOnScreen();
        mainStage.setTitle(title);
    }

    public void showMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("menu.fxml"));
            Parent root = loader.load();
            MenuController controller = loader.getController();
            controller.setApp(this);
            applyScene(root, MENU_WIDTH, MENU_HEIGHT, "Ratmaze - Menu", false);
            soundManager.playMusic();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void startGame() {
        try {
            activeKeys.clear();
            FXMLLoader loader = new FXMLLoader(App.class.getResource("game.fxml"));
            Parent root = loader.load();
            applyScene(root, GAME_WIDTH, GAME_HEIGHT, "Ratmaze", true);
            gameController = loader.getController();
            gameController.setApp(this);
            soundManager.playMusic();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showGameOver(int score) {
        stopGame();
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("gameOver.fxml"));
            Parent root = loader.load();

            GameOverController controller = loader.getController();
            controller.setApp(this);
            controller.setFinalScore(score);

            applyScene(root, MENU_WIDTH, MENU_HEIGHT, "Ratmaze - Game Over", false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showHighscores() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("highscores.fxml"));
            Parent root = loader.load();
            HighscoreController controller = loader.getController();
            controller.setApp(this);
            applyScene(root, MENU_WIDTH, MENU_HEIGHT, "Ratmaze - High Scores", false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showSettings() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("settings.fxml"));
            Parent root = loader.load();
            SettingsController controller = loader.getController();
            controller.setApp(this);
            applyScene(root, MENU_WIDTH, MENU_HEIGHT, "Ratmaze - Settings", false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void applyStylesheet(Scene scene) {
        URL cssUrl = App.class.getResource("/lab/application.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    @Override
    public void stop() throws Exception {
        stopGame();
        super.stop();
    }

    private void stopGame() {
        if (gameController != null) {
            gameController.stopGameLoop();
            gameController = null;
        }
    }

    private void exitProgram(WindowEvent evt) {
        stopGame();
        System.exit(0);
    }
}
