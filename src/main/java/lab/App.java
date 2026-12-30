package lab;

import javafx.animation.AnimationTimer;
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

import java.net.URL;
import java.util.HashSet;
import java.util.Set;

/**
 * Class <b>App</b> - extends class Application and it is an entry point of the program
 *
 * @author Java I
 */
public class App extends Application {

    public static final double MENU_WIDTH = 800.0;
    public static final double MENU_HEIGHT = 400.0;

    public static final double GAME_WIDTH = 1024.0;
    public static final double GAME_HEIGHT = 620.0;

    public static void main(String[] args) {
        launch(args);
    }

    public static Set<KeyCode> activeKeys = new HashSet<>();
    private static Stage mainStage;
    private static AnimationTimer timer;

    public static Stage getMainStage() {
        return mainStage;
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            mainStage = primaryStage;
            mainStage.setResizable(false);
            SoundManager.init();
            showMenu();
            SoundManager.playMusic();
            mainStage.show();
            mainStage.setOnCloseRequest(this::exitProgram);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void applyScene(Parent root, double width, double height, String title, boolean enableGameKeys) {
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

    public static void showMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("menu.fxml"));
            Parent root = loader.load();
            applyScene(root, MENU_WIDTH, MENU_HEIGHT, "Ratmaze - Menu", false);
            SoundManager.playMusic();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void startGame() {
        try {
            activeKeys.clear();
            FXMLLoader loader = new FXMLLoader(App.class.getResource("game.fxml"));
            Parent root = loader.load();
            applyScene(root, GAME_WIDTH, GAME_HEIGHT, "Ratmaze", true);
            SoundManager.playMusic();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void showGameOver(int score) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("gameOver.fxml"));
            Parent root = loader.load();

            GameOverController controller = loader.getController();
            if (controller != null) {
                controller.setFinalScore(score);
            }

            applyScene(root, MENU_WIDTH, MENU_HEIGHT, "Ratmaze - Game Over", false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void showHighscores() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("highScores.fxml"));
            Parent root = loader.load();
            applyScene(root, MENU_WIDTH, MENU_HEIGHT, "Ratmaze - High Scores", false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void applyStylesheet(Scene scene) {
        URL cssUrl = App.class.getResource("/lab/application.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    @Override
    public void stop() throws Exception {
        if (timer != null) {
            timer.stop();
        }
        GameController controller = GameController.getInstance();
        if (controller != null) {
            controller.stopGameLoop();
        }
        super.stop();
    }

    private void exitProgram(WindowEvent evt) {
        GameController controller = GameController.getInstance();
        if (controller != null) {
            controller.stopGameLoop();
        }
        System.exit(0);
    }
}
